package com.bookshelf.unitofwork;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.bookshelf.model.Genre;
import com.bookshelf.unitofwork.classes.InMemoryUnitOfWorkFactory;
import com.bookshelf.unitofwork.interfaces.IUnitOfWork;
import com.bookshelf.unitofwork.interfaces.IUnitOfWorkFactory;

public class InMemoryUnitOfWorkFactoryTest 
{
	IUnitOfWorkFactory factory;
	
	@BeforeEach
	public void setUp()
	{
		factory = new InMemoryUnitOfWorkFactory();
	}
	
	//---------------------CREATE TESTS
	
	//checks that it creates a new (not null) uow
	@Test
	public void create_ReturnsNewUnitOfWork()
	{
		//Act
		try(IUnitOfWork uow = factory.create())
		{
			//Assert
			assertNotNull(uow);
		}
	}
	
	//checks that every call to create() creates a new uow instance
	@Test
	public void create_ReturnsDifferentUnitOfWorkInstances()
	{
		//Act
		try(IUnitOfWork uow1 = factory.create();
		IUnitOfWork uow2 = factory.create())
		{
			//Assert
			//checks if both instances are not null
			assertNotNull(uow1);
			assertNotNull(uow2);
			
			//and they are not the same
			assertNotSame(uow1, uow2);
		}
	}
	
	//checks that 2 uow don't share the same db
	@Test
	public void create_ProvidesIndependentWorkingDatabases()
	{
		//Arrange + Act
		try(IUnitOfWork uow1 = factory.create())
		{
			//add a genre with uow, but don't commit
			Genre genre = new Genre("Fantasy");
			int genreId = uow1.genres().addGenre(genre).getGenreId();
			
			try(IUnitOfWork uow2 = factory.create())
			{
				//Assert
				//checks that the genre is not in the db of uow2
				assertTrue(uow2.genres().findGenreById(genreId).isEmpty());
			}
		}
	}
	
	//checks that a new ouw has the current committed db
	@Test
	public void create_UsesLatestCommittedDatabase()
	{
		//Arrange + Act
		try(IUnitOfWork uow1 = factory.create())
		{
			//add a genre with uow and commit
			Genre genre = new Genre("Fantasy");
			int genreId = uow1.genres().addGenre(genre).getGenreId();
			uow1.commit();
			
			try(IUnitOfWork uow2 = factory.create())
			{
				//Assert
				//checks that the genre is in the db of uow2
				assertTrue(uow2.genres().findGenreById(genreId).isPresent());
			}
		}
	}
}
