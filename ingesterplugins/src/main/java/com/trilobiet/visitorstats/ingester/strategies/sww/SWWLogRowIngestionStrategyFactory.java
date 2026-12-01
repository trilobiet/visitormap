package com.trilobiet.visitorstats.ingester.strategies.sww;

import com.trilobiet.visitorstats.ingester.RowIngestionStrategy;
import com.trilobiet.visitorstats.ingester.RowIngestionStrategyFactory;

import redis.clients.jedis.RedisClient;

public class SWWLogRowIngestionStrategyFactory implements RowIngestionStrategyFactory {

	@Override
	public String getName() {
		return "sww";
	}

	@Override
	public RowIngestionStrategy create(String name, RedisClient redisClient) {

		return new SWWLogRowIngestionStrategy(name, redisClient);
	}

}
