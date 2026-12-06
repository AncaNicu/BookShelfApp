package com.bookshelf.database;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Objects;
import java.util.Properties;

public final class DatabaseConnection
{
    private static final Path CONFIG_PATH =
            Path.of("config", "db.properties");

    private DatabaseConnection()
    {
        //Utility class: prevent instantiation.
    }

    //provides the connection for running the app
    //using the app db configuration
    public static Connection getConnection() throws SQLException
    {
    	return getConnection(CONFIG_PATH);
    }
    
    //allows a different configuration file
    public static Connection getConnection(Path configPath) throws SQLException
    {
    	Objects.requireNonNull(configPath, "Configuration path cannot be null.");
    	 
        Properties properties = new Properties();

        try (InputStream input = Files.newInputStream(configPath))
        {
            properties.load(input);
        }
        catch (IOException e)
        {
            throw new IllegalStateException(
                    "Could not load database configuration.", e);
        }

        String url = properties.getProperty("db.url");

        if (url == null || url.isBlank())
        {
            throw new IllegalStateException(
                    "Database URL is missing from the configuration file.");
        }

        return DriverManager.getConnection(url);
    }
}

