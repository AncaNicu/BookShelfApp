package com.bookshelf.unitofwork;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.bookshelf.database.DatabaseConnection;
import com.bookshelf.model.Genre;
import com.bookshelf.repository.jdbc.JdbcGenreRepository;
import com.bookshelf.unitofwork.classes.JdbcUnitOfWorkFactory;
import com.bookshelf.unitofwork.interfaces.IUnitOfWork;
import com.bookshelf.unitofwork.interfaces.IUnitOfWorkFactory;


public class JdbcUnitOfWorkFactoryTest 
{
	IUnitOfWorkFactory factory;
	
	@BeforeEach
	public void setUpWithCustomConfiguration()
	{
		factory = new JdbcUnitOfWorkFactory(
				Path.of("config", "db-test.properties"));
	}
	
	//check that the factory creates a valid uow
	@Test
	public void create_ReturnsNonNullUnitOfWork()
	{		
		//Act + Assert
		try(IUnitOfWork uow = factory.create())
		{
			assertNotNull(uow);
		}
	}
	
	//check that consecutive calls return different uow instances
	@Test
	public void create_ReturnsDifferentInstances()
	{
		//Act + Assert
		try(IUnitOfWork uow1 = factory.create();
		IUnitOfWork uow2 = factory.create())
		{
			assertNotSame(uow1, uow2);
		}
	}
	
	@Test
	public void create_UsesConfiguredDatabase() throws SQLException
	{		
		Genre genre = new Genre("Thriller");
		int genreId = -1;
		
		//Act
		//add a genre and commit it
		try(IUnitOfWork uow = factory.create())
		{
			genreId = uow.genres().addGenre(genre).getGenreId();
			
			uow.commit();
		}
		
	    // Assert
	    try(Connection testConnection = DatabaseConnection.getConnection(
	            Path.of("config", "db-test.properties")))
	    {
	        JdbcGenreRepository repository =
	                new JdbcGenreRepository(testConnection);

	        Optional<Genre> addedGenre =
	                repository.findGenreById(genreId);

	        //check if the genre is still present 
	        assertTrue(addedGenre.isPresent());
	        assertTrue(genre.checkEquality(addedGenre.get()));

	        //delete the inserted genre
	        String sql = "DELETE FROM Genres WHERE GenreId = ?";

	        try(PreparedStatement statement =
	                testConnection.prepareStatement(sql))
	        {
	            statement.setInt(1, genreId);
	            statement.executeUpdate();
	        }
	    }
	}
}
