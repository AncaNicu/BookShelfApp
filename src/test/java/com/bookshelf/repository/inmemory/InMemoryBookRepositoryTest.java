package com.bookshelf.repository.inmemory;

import org.junit.jupiter.api.BeforeEach;

import com.bookshelf.repository.BookRepositoryContractTest;

public class InMemoryBookRepositoryTest extends BookRepositoryContractTest
{	
	private InMemoryDatabase database;
	
	@BeforeEach
	public void setUp()
	{
		database = new InMemoryDatabase();
		repository = new InMemoryBookRepository(database);
		
	    authorId1 = 1;
	    authorId2 = 2;
	    authorId3 = 3;

	    genreId1 = 1;
	    genreId2 = 2;
	    genreId3 = 3;
	}
}
