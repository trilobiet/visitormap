package com.trilobiet.visitorstats.ingester;

import java.util.ServiceLoader;

import redis.clients.jedis.Pipeline;
import redis.clients.jedis.RedisClient;

public interface RowIngestionStrategy {
	
	void ingestRow(String[] row, Pipeline p);

	/**
	 * Override this method in your strategy implementation if the default CSVSettings do not apply
	 * 
	 * @return
	 */
	default	CSVIngestSettings getCSVIngestSettings() {
		return new CSVIngestSettings();
	}

	/**
	 * Static factory method looks up strategy by name (if found on class path)
	 * 
	 * @param name
	 * @return corresponding RowIngestionStrategy
	 */
	public static RowIngestionStrategy getFor(String name, RedisClient redisClient, String prefix) {
		
		ClassLoader pluginClassLoader = StrategyClassLoader.getInstance();		
		
		/* Scan for implementations of RowIngestionStrategy AND RowIngestionStrategyFactory.
		 * These can be dropped in ./plugins folder as a jar. 
		 * 
		 * We need the factory because the service loader can not pass constructor args,
		 * so we load the factory and let that create a strategy with args.
		 */
		ServiceLoader<RowIngestionStrategyFactory> strategyFactories =
			ServiceLoader.load(RowIngestionStrategyFactory.class, pluginClassLoader);		
		
		for (RowIngestionStrategyFactory strategyFactory: strategyFactories) {
			if (name.equals(strategyFactory.getName())) {
				return strategyFactory.create(prefix, redisClient);	
			}
		}
		
		throw new IllegalArgumentException(String.format("Strategy %s not found", name));
	}
	
	
}
