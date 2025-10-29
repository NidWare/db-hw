package ru.db.homework.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class CassandraConfig {
    private String[] contactPoints;
    private String user;
    private String password;
    private String keyspace;

    public static CassandraConfig load(String configPath) throws IOException {
        Properties properties = new Properties();
        
        try (InputStream input = new FileInputStream(configPath)) {
            properties.load(input);
        }

        CassandraConfig config = new CassandraConfig();
        
        String contactPointStr = properties.getProperty("contactpoint");
        if (contactPointStr == null || contactPointStr.trim().isEmpty()) {
            throw new IllegalArgumentException("contactpoint is required in config file");
        }
        config.contactPoints = contactPointStr.split(",");
        for (int i = 0; i < config.contactPoints.length; i++) {
            config.contactPoints[i] = config.contactPoints[i].trim();
        }

        config.user = properties.getProperty("user");
        if (config.user == null || config.user.trim().isEmpty()) {
            throw new IllegalArgumentException("user is required in config file");
        }

        config.password = properties.getProperty("password");
        if (config.password == null || config.password.trim().isEmpty()) {
            throw new IllegalArgumentException("password is required in config file");
        }

        config.keyspace = properties.getProperty("keyspace");
        if (config.keyspace == null || config.keyspace.trim().isEmpty()) {
            throw new IllegalArgumentException("keyspace is required in config file");
        }

        return config;
    }

    public String[] getContactPoints() {
        return contactPoints;
    }

    public String getUser() {
        return user;
    }

    public String getPassword() {
        return password;
    }

    public String getKeyspace() {
        return keyspace;
    }

    @Override
    public String toString() {
        return "CassandraConfig{" +
                "contactPoints=" + String.join(",", contactPoints) +
                ", user='" + user + '\'' +
                ", keyspace='" + keyspace + '\'' +
                '}';
    }
}
