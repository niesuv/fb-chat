package com.sage.dto;

import java.time.Instant;

import lombok.Builder;

@Builder
public record ChatResponse(
	String chatId,
	Long channelId,
	String message,
	Long senderId,
	Instant timestamp
) {
}