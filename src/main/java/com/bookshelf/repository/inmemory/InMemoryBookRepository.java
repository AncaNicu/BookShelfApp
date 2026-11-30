package com.bookshelf.repository.inmemory;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.bookshelf.model.Book;
import com.bookshelf.repository.interfaces.IBookRepository;

public class InMemoryBookRepository implements IBookRepository 
{
	private final InMemoryDatabase database;
	
	public InMemoryBookRepository()
	{
	    this(new InMemoryDatabase());
	}
	
	public InMemoryBookRepository(InMemoryDatabase database)
	{
		this.database = Objects.requireNonNull(database, 
				"Database could not be null");
	}

	@Override
	public Book addBook(Book book) 
	{
		book.setBookId(database.nextBookId);
		database.books.put(database.nextBookId, book);
		database.nextBookId++;
		
		return book;
	}

	@Override
	public Optional<Book> findBookById(int bookId) 
	{
		return Optional.ofNullable(database.books.get(bookId));
	}

	@Override
	public List<Book> getAllBooks() 
	{
		return new ArrayList<>(database.books.values());
	}

	@Override
	public boolean updateBook(int bookId, Book updatedBook) 
	{
		if(!database.books.containsKey(bookId))
		{
			return false;
		}
		
		updatedBook.setBookId(bookId);
		database.books.put(bookId, updatedBook);
		
		return true;
	}

	@Override
	public boolean deleteBook(int bookId) 
	{
		return database.books.remove(bookId) != null;
	}

	@Override
	public boolean existsDuplicate(Book book) 
	{
		for(Book b : database.books.values())
		{
			if(b.checkEquality(book))
			{
				return true;
			}
		}
		
		return false;
	}

	@Override
	public boolean existsDuplicate(Book book, int excludedBookId) 
	{
		for(Book b : database.books.values())
		{
			if(b.checkEquality(book) && b.getBookId() != excludedBookId)
			{
				return true;
			}
		}
		
		return false;
	}

}
