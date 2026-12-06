package com.bookshelf.repository.inmemory;

import org.junit.jupiter.api.BeforeEach;

import com.bookshelf.repository.GenreRepositoryContractTest;

public class InMemoryGenreRepositoryTest extends GenreRepositoryContractTest
{	
	private InMemoryDatabase database;
	
	@BeforeEach
	public void setUp()
	{
		database = new InMemoryDatabase();
		repository = new InMemoryGenreRepository(database);
	}
	
}
