package com.trilobiet.visitorstats.ingester;

import java.io.File;
import java.io.UncheckedIOException;
import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Arrays;

public final class StrategyClassLoader extends URLClassLoader {
	
	// Singleton implementation (lazy)
	private static StrategyClassLoader INSTANCE;
	
	// No public instantiation
	private StrategyClassLoader() {
		
		// Passing RowIngestionStrategyFactory.class.getClassLoader() as the parent
		// ensures plugins added via Eclipse's Run Configuration are also discovered
		// automatically.
        super(getPluginUrls(), RowIngestionStrategyFactory.class.getClassLoader());
	}

    public static synchronized StrategyClassLoader getInstance() {
    	
        if (INSTANCE == null) INSTANCE = new StrategyClassLoader();
        return INSTANCE;
    }	

    
	private static URL[] getPluginUrls() {
		
		File pluginDir = getPluginDir();
		File[] jarFiles = pluginDir.listFiles((dir, filename) -> filename.endsWith(".jar"));

		URL[] urls = new URL[0];
		if (jarFiles != null) {
			urls = Arrays.stream(jarFiles).map(file -> {
				try {
					return file.toURI().toURL();
				} catch (MalformedURLException e) {
					throw new UncheckedIOException(e);
				}
			}).toArray(URL[]::new);
		}

		return urls;
	}
	
	
	private static File getPluginDir() {

		try {
			File jarLocation = new File( App.class
				.getProtectionDomain().getCodeSource().getLocation().toURI());

			// If running from a JAR, getParentFile() is the folder containing the JAR.
			// If running unpacked in an IDE (e.g. target/classes), fall back to working dir
			// or parent.
			File baseDir = jarLocation.isFile() ? jarLocation.getParentFile() : new File(".");
			return new File(baseDir, "plugins");
		} catch (URISyntaxException e) {
			throw new IllegalStateException("Could not determine JAR directory", e);
		}
	}	
	
	
}
