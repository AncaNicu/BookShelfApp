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
import com.bookshelf.repository.BookRepositoryContractTest;

public class JdbcBookRepositoryTest extends BookRepositoryContractTest
{
	//holds the conn to the testing db
	private Connection connection;
	
	@BeforeEach
	public void setUp() throws SQLException
	{ 
		//connect to the testing db
		connection = DatabaseConnection.getConnection(
				Path.of("config", "db-test.properties"));

		repository = new JdbcBookRepository(connection);
		
		//insert 3 authors into db
	    authorId1 = insertAuthor("J. R. R.", "Tolkien", "British");
	    authorId2 = insertAuthor("Agatha", "Christie", "British");
	    authorId3 = insertAuthor("Jane", "Austen", "English");

	    //insert 3 genres into db
	    genreId1 = insertGenre("Fantasy");
	    genreId2 = insertGenre("Mystery");
	    genreId3 = insertGenre("Romance");
	}
	
	//inserts an author into the db
	private int insertAuthor(String firstName, String lastName,
	        String nationality) throws SQLException
	{
	    String sql = "INSERT INTO Authors (FirstName, LastName, Nationality) "
	            + "VALUES (?, ?, ?);";

	    try (PreparedStatement statement = connection.prepareStatement(
	            sql, java.sql.Statement.RETURN_GENERATED_KEYS))
	    {
	        statement.setString(1, firstName);
	        statement.setString(2, lastName);
	        statement.setString(3, nationality);

	        statement.executeUpdate();

	        try (ResultSet resultSet = statement.getGeneratedKeys())
	        {
	            if (resultSet.next())
	            {
	                return resultSet.getInt(1);
	            }
	        }
	    }

	    throw new SQLException("Could not retrieve the generated author ID.");
	}
	
	//inserts a genre into the db
	private int insertGenre(String name) throws SQLException
	{
	    String sql = "INSERT INTO Genres (Name) VALUES (?);";

	    try (PreparedStatement statement = connection.prepareStatement(
	            sql, java.sql.Statement.RETURN_GENERATED_KEYS))
	    {
	        statement.setString(1, name);

	        statement.executeUpdate();

	        try (ResultSet resultSet = statement.getGeneratedKeys())
	        {
	            if (resultSet.next())
	            {
	                return resultSet.getInt(1);
	            }
	        }
	    }

	    throw new SQLException("Could not retrieve the generated genre ID.");
	}
	
	//closes the connection after each test
	@AfterEach
	public void tearDown() throws SQLException
	{
		if(connection != null)
		{
			String sql = "DELETE FROM Books;";
			try(PreparedStatement statement = 
					connection.prepareStatement(sql))
			{
				statement.executeUpdate();
			}
			
			sql = "DELETE FROM Genres;";
			try(PreparedStatement statement = 
					connection.prepareStatement(sql))
			{
				statement.executeUpdate();
			}
			
			sql = "DELETE FROM Authors;";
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
