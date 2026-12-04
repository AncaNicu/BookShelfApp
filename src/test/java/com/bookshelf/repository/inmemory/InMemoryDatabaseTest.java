package com.bookshelf.repository.inmemory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.bookshelf.enums.ReadingStatus;
import com.bookshelf.model.Author;
import com.bookshelf.model.Book;
import com.bookshelf.model.Genre;

public class InMemoryDatabaseTest 
{
    @Test
    public void createDatabase_InitializesEmptyCollections()
    {
        //Act
    	InMemoryDatabase database = new InMemoryDatabase();

        // Assert
    	assertTrue(database.authors.isEmpty());
    	assertTrue(database.books.isEmpty());
    	assertTrue(database.genres.isEmpty());
    	
    	assertEquals(1, database.nextAuthorId);
    	assertEquals(1, database.nextBookId);
    	assertEquals(1, database.nextGenreId);
    }

    @Test
    public void copyConstructor_WhenDatabaseIsEmpty()
    {
        // Arrange
    	InMemoryDatabase database = new InMemoryDatabase();
    	
        // Act
    	InMemoryDatabase newDatabase = new InMemoryDatabase(database);

        // Assert
    	assertTrue(newDatabase.authors.isEmpty());
    	assertTrue(newDatabase.books.isEmpty());
    	assertTrue(newDatabase.genres.isEmpty());
    	
    	assertEquals(1, newDatabase.nextAuthorId);
    	assertEquals(1, newDatabase.nextBookId);
    	assertEquals(1, newDatabase.nextGenreId);
    	
    	assertNotSame(database, newDatabase);
    }

    @Test
    public void copyConstructor_WhenDatabaseContainsEntities()
    {
        // Arrange
    	InMemoryDatabase database = new InMemoryDatabase();
    	
    	Author author = new Author("Lewis", "Carroll", "British");
    	author.setAuthorId(1);
    	Book book = new Book("The Wonderful Wizard of Oz", 1900, 200,
				ReadingStatus.COMPLETED, 1, 1, 3);
    	book.setBookId(1);
    	Genre genre = new Genre("Fantasy");
    	genre.setGenreId(1);
    	
    	database.authors.put(1, author);
    	database.books.put(1, book);
    	database.genres.put(1, genre);
    	
    	database.nextAuthorId++;
    	database.nextBookId++;
    	database.nextGenreId++;
    	
        // Act
    	InMemoryDatabase newDatabase = new InMemoryDatabase(database);

        // Assert
    	assertEquals(1, newDatabase.authors.size());
    	assertEquals(1, newDatabase.books.size());
    	assertEquals(1, newDatabase.genres.size());
    	
    	assertEquals(2, newDatabase.nextAuthorId);
    	assertEquals(2, newDatabase.nextBookId);
    	assertEquals(2, newDatabase.nextGenreId);
    	
    	Author copiedAuthor = newDatabase.authors.get(1);
    	Book copiedBook = newDatabase.books.get(1);
    	Genre copiedGenre = newDatabase.genres.get(1);
    	
    	assertTrue(author.checkEquality(copiedAuthor));
    	assertTrue(book.checkEquality(copiedBook));
		assertEquals(book.getStatus(), copiedBook.getStatus());
		assertEquals(book.getRating(), copiedBook.getRating());
    	assertTrue(genre.checkEquality(copiedGenre));
    	
    	assertNotSame(database, newDatabase);
    }

    @Test
    public void copyConstructor_CreatesIndependentEntityCopies()
    {
        // Arrange
    	InMemoryDatabase database = new InMemoryDatabase();
    	
    	Author author = new Author("Lewis", "Carroll", "British");
    	author.setAuthorId(1);
    	Book book = new Book("The Wonderful Wizard of Oz", 1900, 200,
				ReadingStatus.COMPLETED, 1, 1, 3);
    	book.setBookId(1);
    	Genre genre = new Genre("Fantasy");
    	genre.setGenreId(1);
    	
    	database.authors.put(1, author);
    	database.books.put(1, book);
    	database.genres.put(1, genre);
    	
    	database.nextAuthorId++;
    	database.nextBookId++;
    	database.nextGenreId++;
    	
        // Act
    	InMemoryDatabase newDatabase = new InMemoryDatabase(database);

        // Assert
    	Author originalAuthor = database.authors.get(1);
    	Book originalBook = database.books.get(1);
    	Genre originalGenre = database.genres.get(1);
    	
    	Author copiedAuthor = newDatabase.authors.get(1);
    	Book copiedBook = newDatabase.books.get(1);
    	Genre copiedGenre = newDatabase.genres.get(1);
    	
    	assertNotSame(database, newDatabase);
    	assertNotSame(originalAuthor, copiedAuthor);
    	assertNotSame(originalBook, copiedBook);
    	assertNotSame(originalGenre, copiedGenre);
    	
    	copiedAuthor.setNationality("American");
    	assertEquals("British", originalAuthor.getNationality());
    	
    	copiedBook.setPublicationYear(2000);
    	assertEquals(1900, originalBook.getPublicationYear());
    	
    	copiedGenre.setName("Crime");
    	assertEquals("Fantasy", originalGenre.getName());
    }

    @Test
    public void copyConstructor_CreatesIndependentCollections()
    {
        // Arrange
    	InMemoryDatabase database = new InMemoryDatabase();
    	
    	Author author = new Author("Lewis", "Carroll", "British");
    	
    	database.authors.put(1, author);
    	
    	database.nextAuthorId++;
    	
        // Act
    	InMemoryDatabase newDatabase = new InMemoryDatabase(database);

    	newDatabase.authors.put(2, new Author("Emily", "Bronte", "British"));

        // Assert
    	assertEquals(1, database.authors.size());
    	assertEquals(2, newDatabase.authors.size());
    	
    	assertFalse(database.authors.containsKey(2));
    }
}
