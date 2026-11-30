package com.bookshelf.unitofwork.classes;

import java.util.Objects;

import com.bookshelf.repository.inmemory.InMemoryAuthorRepository;
import com.bookshelf.repository.inmemory.InMemoryBookRepository;
import com.bookshelf.repository.inmemory.InMemoryDatabase;
import com.bookshelf.repository.inmemory.InMemoryGenreRepository;
import com.bookshelf.repository.interfaces.IAuthorRepository;
import com.bookshelf.repository.interfaces.IBookRepository;
import com.bookshelf.repository.interfaces.IGenreRepository;
import com.bookshelf.unitofwork.interfaces.IUnitOfWork;

public class InMemoryUnitOfWork implements IUnitOfWork 
{
	private final InMemoryUnitOfWorkFactory factory;
	private final InMemoryDatabase database;
	
	//the repos
    private final IAuthorRepository authorRepository;
    private final IBookRepository bookRepository;
    private final IGenreRepository genreRepository;
    
    //tracks if the transaction is completed
    private boolean completed;
	
	public InMemoryUnitOfWork(InMemoryUnitOfWorkFactory factory,
			InMemoryDatabase database)
	{
		this.factory = Objects.requireNonNull(factory, 
				"The factory should not be null.");
		this.database = Objects.requireNonNull(database,
				"The database should not be null.");
		
		//all the repos should point to the same db
		this.authorRepository = new InMemoryAuthorRepository(database);
		this.bookRepository = new InMemoryBookRepository(database);
		this.genreRepository = new InMemoryGenreRepository(database);
		
		this.completed = false;
	}
	@Override
	public IAuthorRepository authors() 
	{
		return authorRepository;
	}

	@Override
	public IBookRepository books() 
	{
		return bookRepository;
	}

	@Override
	public IGenreRepository genres() 
	{
		return genreRepository;
	}

	@Override
	public void commit() 
	{
		//if the transaction has already completed
		if(completed)
		{
			throw new IllegalStateException(
					"The transaction is already completed.");
		}
		
		//ask the factory to update its working database
		factory.commit(database);
		
		//set the transaction as completed
		completed = true;
	}

	@Override
	public void rollback() 
	{
		if(completed)
		{
			return;
		}
		
		completed = true;
		//the working db is automatically discarded
	}

	@Override
	public void close() 
	{
		rollback();
	}

}
