package com.bookshelf.repository.inmemory;

import org.junit.jupiter.api.BeforeEach;

import com.bookshelf.repository.AuthorRepositoryContractTest;

public class InMemoryAuthorRepositoryTest extends AuthorRepositoryContractTest
{	
	private InMemoryDatabase database;
	
	@BeforeEach
	public void setUp()
	{
		database = new InMemoryDatabase();
		repository = new InMemoryAuthorRepository(database);
	}
}
