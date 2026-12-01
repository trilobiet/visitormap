package com.trilobiet.visitorstats.ingester.strategies.ip2loc;

import com.trilobiet.visitorstats.ingester.RowIngestionStrategy;
import com.trilobiet.visitorstats.ingester.RowIngestionStrategyFactory;

import redis.clients.jedis.RedisClient;

public class IPRowIngestionCountryStrategyFactory implements RowIngestionStrategyFactory {

		
	@Override
	public String getName() {
		
		return "ip2location_countries";
	}

	@Override
	public RowIngestionStrategy create(String name, RedisClient redisClient) {
		
		return new IPRowIngestionCountryStrategy(name);
	}

}
