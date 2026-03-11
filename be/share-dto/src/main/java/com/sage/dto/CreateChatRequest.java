package com.sage.dto;

import java.time.Instant;

import lombok.Builder;

@Builder
public record CreateChatRequest(
	Long channelId,
	Long senderId,
	String message,
	Instant timestamp
) {
}