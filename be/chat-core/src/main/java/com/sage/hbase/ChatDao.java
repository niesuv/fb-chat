package com.sage.hbase;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.apache.hadoop.hbase.TableName;
import org.apache.hadoop.hbase.client.Connection;
import org.apache.hadoop.hbase.client.Put;
import org.apache.hadoop.hbase.client.Result;
import org.apache.hadoop.hbase.client.ResultScanner;
import org.apache.hadoop.hbase.client.Scan;
import org.apache.hadoop.hbase.client.Table;
import org.apache.hadoop.hbase.filter.PrefixFilter;
import org.apache.hadoop.hbase.util.Bytes;

import com.sage.dto.ChatResponse;
import com.sage.dto.CreateChatRequest;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ChatDao {
	private static final TableName TABLE = TableName.valueOf("chat_message");

	private static final byte[] CF = Bytes.toBytes("m");
	private static final byte[] TEXT = Bytes.toBytes("text");
	private static final byte[] SENDER = Bytes.toBytes("sender");
	private static final byte[] CHANNEL = Bytes.toBytes("channel");

	private final Connection connection;

	public ChatResponse send(CreateChatRequest request) throws IOException {
		Instant ts = request.timestamp() != null
			? request.timestamp()
			: Instant.now();

		long reverseTs = Long.MAX_VALUE - ts.toEpochMilli();

		int hash = Math.abs(request.channelId().hashCode() % 100);

		String rowKey = hash + "_" + request.channelId() + "_" + reverseTs;

		Put put = new Put(Bytes.toBytes(rowKey));

		put.addColumn(CF, TEXT, Bytes.toBytes(request.message()));
		put.addColumn(CF, SENDER, Bytes.toBytes(request.senderId()));
		put.addColumn(CF, CHANNEL, Bytes.toBytes(request.channelId()));

		try (Table table = connection.getTable(TABLE)) {
			table.put(put);
		}

		return ChatResponse.builder()
			.chatId(rowKey)
			.channelId(request.channelId())
			.message(request.message())
			.senderId(request.senderId())
			.timestamp(ts)
			.build();
	}

	public List<ChatResponse> getRecentMessages(Long channelId, int limit) throws IOException {

		String prefix = buildChannelPrefix(channelId);

		Scan scan = newScan();
		scan.setFilter(new PrefixFilter(Bytes.toBytes(prefix)));
		scan.setLimit(limit);

		List<ChatResponse> result = new ArrayList<>();

		try (Table table = connection.getTable(TABLE);
			 ResultScanner scanner = table.getScanner(scan)) {

			for (Result r : scanner) {
				result.add(map(r));
			}
		}

		return result;
	}

	public List<ChatResponse> getMessagesBefore(Long channelId, Instant timestamp, int limit) throws IOException {

		String startKey = buildRowKey(channelId, timestamp);

		Scan scan = newScan();
		scan.withStartRow(Bytes.toBytes(startKey));
		scan.setLimit(limit);

		List<ChatResponse> result = new ArrayList<>();

		try (Table table = connection.getTable(TABLE);
			 ResultScanner scanner = table.getScanner(scan)) {

			for (Result r : scanner) {
				result.add(map(r));
			}
		}

		return result;
	}

	private ChatResponse map(Result r) {

		String rowKey = Bytes.toString(r.getRow());

		Long channelId = Bytes.toLong(r.getValue(CF, CHANNEL));
		Long senderId = Bytes.toLong(r.getValue(CF, SENDER));
		String text = Bytes.toString(r.getValue(CF, TEXT));

		long reverseTs = extractReverseTimestamp(rowKey);
		Instant ts = Instant.ofEpochMilli(Long.MAX_VALUE - reverseTs);

		return ChatResponse.builder()
			.chatId(rowKey)
			.channelId(channelId)
			.message(text)
			.senderId(senderId)
			.timestamp(ts)
			.build();
	}

	private Scan newScan() {
		Scan scan = new Scan();
		scan.addFamily(CF);

		// performance tuning
		scan.setCaching(200);
		scan.setBatch(50);
		return scan;
	}

	private String buildRowKey(Long channelId, Instant ts) {
		long reverseTs = Long.MAX_VALUE - ts.toEpochMilli();
		int hash = Math.abs(channelId.hashCode() % 100);
		return hash + "_" + channelId + "_" + reverseTs;
	}

	private String buildChannelPrefix(Long channelId) {
		int hash = Math.abs(channelId.hashCode() % 100);
		return hash + "_" + channelId + "_";
	}

	private long extractReverseTimestamp(String rowKey) {
		String[] parts = rowKey.split("_");
		return Long.parseLong(parts[2]);
	}
}