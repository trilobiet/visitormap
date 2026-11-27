package com.trilobiet.visitorstats.ingester;

import java.nio.file.Path;
import java.util.Arrays;

import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.CommandLineParser;
import org.apache.commons.cli.DefaultParser;
import org.apache.commons.cli.HelpFormatter;
import org.apache.commons.cli.Option;
import org.apache.commons.cli.OptionGroup;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.ParseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.trilobiet.visitorstats.ingester.ip2loc.IPRowIngestionCountryStrategy;
import com.trilobiet.visitorstats.ingester.ip2loc.IPRowIngestionStrategy;
import com.trilobiet.visitorstats.ingester.sww.SWWLogRowIngestionStrategy;

import redis.clients.jedis.ConnectionPoolConfig;
import redis.clients.jedis.RedisClient;

public class App {

	private static Logger logger = LoggerFactory.getLogger(App.class);

	public static void main(String[] args) throws Exception {

		/*
		 * Arguments:
		 * 
		 * prefix "sww" 
		 * cleanup true 
		 * strategyname 
		 * file/dir
		 *
		 * cmd from eclipse:
		 * mvn exec:java -Dexec.mainClass="com.trilobiet.visitorstats.ingester.App" -Dexec.args="-p sww -s mystrategy -f mypath" 
		 */
		
		Option optPrefix = Option.builder("p").longOpt("prefix").hasArg().type(String.class).build();
		Option optCleanUp = Option.builder("c").longOpt("cleanup").build();
		Option optStrategy = Option.builder("s").longOpt("strategy").hasArg().type(String.class).build();
		Option optFile = Option.builder("f").longOpt("file").hasArg().type(String.class).build();
		Option optDir = Option.builder("d").longOpt("dir").hasArg().type(String.class).build();
		
		OptionGroup optFileOrDir = new OptionGroup();
		optFileOrDir.addOption(optFile).addOption(optDir);

		optPrefix.setRequired(true);
		optStrategy.setRequired(true);
		optFileOrDir.setRequired(true);
		
		Options options = new Options()
		.addOption(optPrefix)
		.addOption(optCleanUp)
		.addOption(optStrategy)
		.addOptionGroup(optFileOrDir);
		
		// Parse args[]
		CommandLineParser parser = new DefaultParser();
        HelpFormatter formatter = new HelpFormatter();
        CommandLine cmd;
        
        try {
            cmd = parser.parse(options, args);
        } catch (ParseException e) {
            System.err.println("Error parsing arguments: " + e.getMessage());
            formatter.printHelp("MainApp", options);
            System.exit(1);
            return;
        }
        
		String prefix = cmd.getOptionValue(optPrefix);
		boolean cleanUp = cmd.hasOption(optCleanUp);
		String strategyName = cmd.getOptionValue(optStrategy);
        String pathName = cmd.getOptionValue(optFileOrDir.getSelected());
        
        run(prefix, cleanUp, strategyName, pathName);
        
        
	}
	
	public static void run(String prefix, boolean cleanUp, String strategyName, String pathName) {
        
		final ConnectionPoolConfig poolConfig = new ConnectionPoolConfig();
		poolConfig.setMaxTotal(64);
		poolConfig.setMaxIdle(64);
		
        // Arrays.asList(cmd.getOptions()).forEach(opt -> System.out.println(opt.getKey() + ": " + opt.getValue()));

		try (RedisClient redisClient = RedisClient.builder()
			.poolConfig(poolConfig)
			.hostAndPort("localhost", 6379)
			.build()) {
			
			Path path = Path.of(pathName);
			logger.info("Path: {}", path);

			if (cleanUp) {
				logger.info("Clean up data: yes");
				RedisDataRemover.deleteKeysByPattern(redisClient, prefix + ":*");
			}
			
			RowIngestionStrategy strategy = RowIngestionStrategy.getFor(strategyName, redisClient, prefix);
			logger.info("Strategy: {}", strategy.getClass().getName());
			
			CSV2RedisIngester ingester = new CSV2RedisIngester(redisClient, strategy);
			//ingester.ingestCSV(Path.of(path));
			
		}
        
        
/*
		String prefix = "sww";

		CommandLineParser parser = new DefaultParser();
		CommandLine line;

		final ConnectionPoolConfig poolConfig = new ConnectionPoolConfig();
		poolConfig.setMaxTotal(64);
		poolConfig.setMaxIdle(64);

		try (RedisClient redisClient = RedisClient.builder()
				.poolConfig(poolConfig)
				.hostAndPort("localhost", 6379)
				.build()) {

			logger.info("Cleaning up data...");
			RedisDataRemover.deleteKeysByPattern(redisClient, prefix + ":*");

			logger.info("Starting IP ingestion...");
			CSV2RedisIngester ipIngester = new CSV2RedisIngester(redisClient, new IPRowIngestionStrategy(prefix));
			ipIngester.ingestCSV(Path.of("/home/acdhirr/Downloads/logs/ip2location/IP2LOCATION-LITE-DB5.CSV"));
			logger.info("Ingestion ready!");

			// IP2LOCATION also contains *some* clean country coordinates that we will
			// harvest in this pass. These will overwrite the crude country harvesting that
			// was done at the Ip ingestion.
			logger.info("Starting Country ingestion...");
			CSV2RedisIngester countryIngester = new CSV2RedisIngester(redisClient,
					new IPRowIngestionCountryStrategy(prefix));
			countryIngester.ingestCSV(Path.of("/home/acdhirr/Downloads/logs/ip2location/IP2LOCATION-LITE-DB5.CSV"));
			logger.info("Country ingestion ready!");

			logger.info("Starting Nginx Logs ingestion...");
			String scriptSha = LuaScripts.loadInsertVisitsScript(redisClient, prefix);
			CSV2RedisIngester logIngester = new CSV2RedisIngester(redisClient,
					new SWWLogRowIngestionStrategy(scriptSha));
			CSVIngestSettings settings = new CSVIngestSettings(CSVIngestSettings.Separator.SPACE);
			logIngester.ingestDirectory(Path.of("/home/acdhirr/Downloads/logs/sww/"), settings);
			logger.info("Ingestion ready!");

		}
*/			
		
	}
	
	
	

}

