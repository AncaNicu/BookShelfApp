package com.bookshelf.repository.inmemory;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.bookshelf.model.Author;
import com.bookshelf.repository.interfaces.IAuthorRepository;

public class InMemoryAuthorRepository implements IAuthorRepository 
{
	private final InMemoryDatabase database;
	
	public InMemoryAuthorRepository()
	{
	    this(new InMemoryDatabase());
	}
	
	public InMemoryAuthorRepository(InMemoryDatabase database)
	{
		this.database = Objects.requireNonNull(database, 
				"Database could not be null");
	}

	@Override
	public Author addAuthor(Author author) 
	{	
		author.setAuthorId(database.nextAuthorId);
		database.authors.put(database.nextAuthorId, author);
		database.nextAuthorId++;
		
		return author;
	}

	@Override
	public Optional<Author> findAuthorById(int authorId) 
	{
		return Optional.ofNullable(database.authors.get(authorId));
	}

	@Override
	public List<Author> getAllAuthors() 
	{
		return new ArrayList<>(database.authors.values());
	}

	@Override
	public boolean updateAuthor(int authorId, Author updatedAuthor) 
	{	
		if(!database.authors.containsKey(authorId))
		{
			return false;
		}
		
		updatedAuthor.setAuthorId(authorId);
		database.authors.put(authorId, updatedAuthor);
		
		return true;
	}

	@Override
	public boolean deleteAuthor(int authorId) 
	{		
		return database.authors.remove(authorId) != null;
	}

	//checks if an author already exists
	//for add operation
	@Override
	public boolean existsDuplicate(Author author) 
	{
		for(Author a : database.authors.values())
		{
			if(a.checkEquality(author))
			{
				return true;
			}
		}
		
		return false;
	}

	//checks if an author already exists
	//for update operation
	@Override
	public boolean existsDuplicate(Author author, int excludedAuthorId) 
	{
		for(Author a : database.authors.values())
		{
			if(a.checkEquality(author) && a.getAuthorId()!= excludedAuthorId)
			{
				return true;
			}
		}
		
		return false;
	}

}
