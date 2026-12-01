package com.trilobiet.visitorstats.ingester;

import redis.clients.jedis.RedisClient;

public interface RowIngestionStrategyFactory {

    /**
     * Match the strategy by full name
     */
    default String getName() {
    	
    	return 	this.getClass().getName().replace("Factory", "");
    }

    /**
     * Instantiate the strategy with required constructor arguments.
     */
    RowIngestionStrategy create(String prefix, RedisClient redisClient);	
	
}
