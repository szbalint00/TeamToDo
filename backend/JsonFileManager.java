package backend;

import com.google.gson.*;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.logging.Level;
import java.util.logging.Logger;

public class JsonFileManager {
	private static final Logger LOGGER = Logger.getLogger(JsonFileManager.class.getName());
	private static final String DEFAULT_CONFIG_PATH = "config.json";

	private final Gson gson;

	public JsonFileManager() {
		this.gson = new GsonBuilder().setPrettyPrinting().create();
	}

	public void saveConfig(AppConfig config) throws IOException {
		saveConfig(config, DEFAULT_CONFIG_PATH);
	}

	public void saveConfig(AppConfig config, String filePath) throws IOException {
		try (FileWriter writer = new FileWriter(filePath)) {
			gson.toJson(config, writer);
			LOGGER.log(Level.INFO, "Config saved to {0}", filePath);
		}
	}

	public AppConfig loadConfig() throws IOException {
		return loadConfig(DEFAULT_CONFIG_PATH);
	}

	public AppConfig loadConfig(String filePath) throws IOException {
		if (!Files.exists(Paths.get(filePath))) {
			return null;
		}
		try (FileReader reader = new FileReader(filePath)) {
			return gson.fromJson(reader, AppConfig.class);
		}
	}
}