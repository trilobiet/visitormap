package com.trilobiet.visitorstats.ingester.strategies.forbiddenmusic;

import com.trilobiet.visitorstats.ingester.RowIngestionStrategy;
import com.trilobiet.visitorstats.ingester.RowIngestionStrategyFactory;

import redis.clients.jedis.RedisClient;

public class FRLogRowIngestionStrategyFactory implements RowIngestionStrategyFactory {

	@Override
	public String getName() {
		
		return "forbiddenmusicregained";
	}

	@Override
	public RowIngestionStrategy create(String prefix, RedisClient redisClient) {

		return new FRLogRowIngestionStrategy(prefix, redisClient);
	}

}
