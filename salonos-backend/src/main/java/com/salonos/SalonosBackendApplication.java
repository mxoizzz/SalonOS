package com.salonos;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SalonosBackendApplication {

	public static void main(String[] args) {
		loadLocalEnvOverrides();
		SpringApplication.run(SalonosBackendApplication.class, args);
	}

	private static void loadLocalEnvOverrides() {
		if (System.getProperty("SALONOS_DB_URL") == null && System.getenv("SALONOS_DB_URL") == null) {
			loadEnvFile(Path.of(".env"));
			loadEnvFile(Path.of("salonos-backend", ".env"));
		}
	}

	private static void loadEnvFile(Path path) {
		if (!Files.exists(path)) {
			return;
		}
		try {
			List<String> lines = Files.readAllLines(path);
			for (String line : lines) {
				String trimmed = line.trim();
				if (trimmed.isEmpty() || trimmed.startsWith("#") || !trimmed.contains("=")) {
					continue;
				}
				int splitIndex = trimmed.indexOf('=');
				String key = trimmed.substring(0, splitIndex).trim();
				String value = trimmed.substring(splitIndex + 1).trim();
				if (System.getProperty(key) == null && System.getenv(key) == null) {
					System.setProperty(key, value);
				}
			}
		} catch (IOException ignored) {
		}
	}

}
