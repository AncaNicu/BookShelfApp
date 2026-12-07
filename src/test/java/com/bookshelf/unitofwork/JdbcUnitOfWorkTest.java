package com.bookshelf.unitofwork;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.bookshelf.database.DatabaseConnection;
import com.bookshelf.model.Author;
import com.bookshelf.unitofwork.classes.JdbcUnitOfWorkFactory;
import com.bookshelf.unitofwork.interfaces.IUnitOfWork;
import com.bookshelf.unitofwork.interfaces.IUnitOfWorkFactory;

public class JdbcUnitOfWorkTest 
{
	//the factory that creates uow
	private IUnitOfWorkFactory factory;
	
	//holds the conn to the testing db
	private Connection connection;
	
	@BeforeEach
	public void setUp() throws SQLException
	{
		//connect to the testing db
		connection = DatabaseConnection.getConnection(
				Path.of("config", "db-test.properties"));
		
		factory = new JdbcUnitOfWorkFactory(
				Path.of("config", "db-test.properties"));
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
	
	//-----------------------COMMIT TESTS
	
	@Test
	public void create_ProvidesAllRepositories()
	{
		//Act + Assert
		try(IUnitOfWork uow = factory.create())
		{
			//check that the uow and the repos are not null
			assertNotNull(uow);
			
			assertNotNull(uow.authors());
			assertNotNull(uow.books());
			assertNotNull(uow.genres());
		}
	}
	
	@Test
	public void commit_PersistsChanges()
	{
		//Arrange
		Author author = new Author("Lewis", "Carroll", "British");
		int authorId;
		
		//Act
		//add an actor an commit the changes
		try(IUnitOfWork uow1 = factory.create())
		{
			//add the author to the db and 
			authorId = uow1.authors().addAuthor(author).getAuthorId();
			
			//commit the changes
			uow1.commit();
		}
		
		//create a new uow and check
		//if the changes persisted
		try(IUnitOfWork uow2 = factory.create())
		{
			//try to find the inserted author
			Optional<Author> addedAuthor = uow2.authors().findAuthorById(authorId);
			
			//Assert
			assertTrue(addedAuthor.isPresent());
			
			assertTrue(author.checkEquality(addedAuthor.get()));
		}
	}
	
	//-----------------------ROLLBACK TESTS
	@Test
	public void rollback_DiscardsChanges()
	{
		//Arrange
		Author author = new Author("Lewis", "Carroll", "British");
		int authorId;
		
		//Act
		//add an actor and rollback
		try(IUnitOfWork uow1 = factory.create())
		{
			//add the author to the db and 
			authorId = uow1.authors().addAuthor(author).getAuthorId();
			
			//discard the changes
			uow1.rollback();
		}
		
		//create a new uow and check
		//if the changes persisted
		try(IUnitOfWork uow2 = factory.create())
		{
			//try to find the inserted author
			Optional<Author> addedAuthor = uow2.authors().findAuthorById(authorId);
			
			//Assert
			assertTrue(addedAuthor.isEmpty());
		}
	}
	
	@Test
	public void close_RollsBackUncommittedChanges()
	{
		//Arrange
		Author author = new Author("Lewis", "Carroll", "British");
		int authorId;
		
		//Act
		//add an actor, but don't commit the changes
		try(IUnitOfWork uow1 = factory.create())
		{
			//add the author to the db and 
			authorId = uow1.authors().addAuthor(author).getAuthorId();
		}
		
		//create a new uow and check
		//if the changes persisted
		try(IUnitOfWork uow2 = factory.create())
		{
			//try to find the inserted author
			Optional<Author> addedAuthor = uow2.authors().findAuthorById(authorId);
			
			//Assert
			assertTrue(addedAuthor.isEmpty());
		}
	}
}
