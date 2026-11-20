package com.trilobiet.visitorstats.ingester;

import redis.clients.jedis.RedisClient;

public interface RowIngestionStrategyFactory {

    /**
     * Match the strategy without instantiating the heavy strategy class.
     */
    String getStrategyName();

    /**
     * Instantiate the strategy with required constructor arguments.
     */
    RowIngestionStrategy create(String name, RedisClient redisClient);	
	
}
