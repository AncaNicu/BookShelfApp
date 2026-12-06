package com.bookshelf.repository.jdbc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.bookshelf.database.DatabaseConnection;
import com.bookshelf.repository.AuthorRepositoryContractTest;

public class JdbcAuthorRepositoryTest extends AuthorRepositoryContractTest
{
	//holds the conn to the testing db
	private Connection connection;
	
	@BeforeEach
	public void setUp() throws SQLException
	{ 
		//connect to the testing db
		connection = DatabaseConnection.getConnection(
				Path.of("config", "db-test.properties"));

		repository = new JdbcAuthorRepository(connection);
	}
	
	//closes the connection after each test
	@AfterEach
	public void tearDown() throws SQLException
	{
		if(connection != null)
		{
			String sql = "DELETE FROM Authors;";
			try(PreparedStatement statement = 
					connection.prepareStatement(sql))
			{
				statement.executeUpdate();
			}
		}
		
		if(connection != null && !connection.isClosed())
		{
			connection.close();
		}
	}
	
	@Test
	public void databaseConnection_ConnectsToTestDatabase() throws SQLException
	{
	    assertNotNull(connection);

	    try (PreparedStatement statement =
	            connection.prepareStatement("SELECT DB_NAME()");
	         ResultSet resultSet = statement.executeQuery())
	    {
	        assertTrue(resultSet.next());

	        assertEquals("BookShelfTestDb", resultSet.getString(1));
	    }
	}
}
