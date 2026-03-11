package com.sage.relation.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity
public class ChannelUser {
	@Id
	private Long id;
	private Long channelId;
	private Long userId;
}
