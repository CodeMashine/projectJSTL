package com.javarush.mashin.projectjstl.config;

import com.javarush.mashin.projectjstl.exception.ProjectJSTLException;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Properties;

public class ApplicationProperties extends Properties {
	public ApplicationProperties() {
		try (InputStream is = ApplicationProperties.class.getResourceAsStream("/application.properties")) {
			if (is == null) {
				throw new ProjectJSTLException("Application properties file not found");
			}
			this.load(is);
		} catch (IOException e) {
			throw new ProjectJSTLException(e);
		}
		setProperty();
	}

	private void setProperty() {
		Map<String, String> externalEnv = System.getenv();

		for (Map.Entry<Object, Object> entry : this.entrySet()) {
			String key = entry.getKey()
					.toString();
			String value = entry.getValue()
					.toString();

			if (value.startsWith("${") && value.endsWith("}")) {
				String[] inlet = value.substring(2, value.length() - 1)
						.split(":", 2);

				String envKey = inlet[0];
				String defaultValue = inlet[1];
				this.setProperty(key, externalEnv.getOrDefault(envKey, defaultValue));
			}
		}
	}

	private String getKeyEnvFormat(String key) {
		return key.replace(".", "_")
				.toUpperCase();
	}

}
