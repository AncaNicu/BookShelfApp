package com.bookshelf.repository.inmemory;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import com.bookshelf.model.Author;
import com.bookshelf.model.Book;
import com.bookshelf.model.Genre;

public class InMemoryDatabase 
{
	Map<Integer, Author> authors;
	Map<Integer, Book> books;
	Map<Integer, Genre> genres;
	
	int nextAuthorId;
	int nextBookId;
	int nextGenreId;
	
	public InMemoryDatabase()
	{
		authors = new HashMap<>();
		books = new HashMap<>();
		genres = new HashMap<>();
		
		nextAuthorId = 1;
		nextBookId = 1;
		nextGenreId = 1;
	}
	
	//copy constructor
	public InMemoryDatabase(InMemoryDatabase inMemoryDatabase)
	{
		Objects.requireNonNull(inMemoryDatabase, "Database cannot be null.");
		
		deepCopyForAuthors(inMemoryDatabase.authors);
		deepCopyForBooks(inMemoryDatabase.books);
		deepCopyForGenres(inMemoryDatabase.genres);
		
		this.nextAuthorId = inMemoryDatabase.nextAuthorId;
		this.nextBookId = inMemoryDatabase.nextBookId;
		this.nextGenreId = inMemoryDatabase.nextGenreId;
	}
	
	private void deepCopyForAuthors(Map<Integer, Author> authors)
	{
		this.authors = new HashMap<>();
		
		for(Map.Entry<Integer, Author> entry : authors.entrySet())
		{
			this.authors.put(entry.getKey(), new Author(entry.getValue()));
		}
	}
	
	private void deepCopyForBooks(Map<Integer, Book> books)
	{
		this.books = new HashMap<>();
		
		for(Map.Entry<Integer, Book> entry : books.entrySet())
		{
			this.books.put(entry.getKey(), new Book(entry.getValue()));
		}
	}
	
	private void deepCopyForGenres(Map<Integer, Genre> genres)
	{
		this.genres = new HashMap<>();
		
		for(Map.Entry<Integer, Genre> entry : genres.entrySet())
		{
			this.genres.put(entry.getKey(), new Genre(entry.getValue()));
		}
	}
}
