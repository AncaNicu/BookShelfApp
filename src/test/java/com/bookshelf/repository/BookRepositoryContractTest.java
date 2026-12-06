package com.bookshelf.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.bookshelf.enums.ReadingStatus;
import com.bookshelf.model.Book;
import com.bookshelf.repository.interfaces.IBookRepository;

public abstract class BookRepositoryContractTest 
{
	protected IBookRepository repository;
	
	protected int authorId1;
	protected int authorId2;
	protected int authorId3;

	protected int genreId1;
	protected int genreId2;
	protected int genreId3;
	
	//--------------------------ADD BOOK TESTS
	@Test
	public void addBook_AssignsId()
	{
		//Arrange
		Book b = new Book("The Wonderful Wizard of Oz", 1900, 200,
				ReadingStatus.COMPLETED, authorId1, genreId1, 3);
		
		//Act
		Book addedB = repository.addBook(b);
		int addedBId = addedB.getBookId();
		
		//Assert
		assertEquals(addedBId, b.getBookId());
		assertTrue(b.checkEquality(addedB));
		assertEquals(b.getStatus(), addedB.getStatus());
		assertEquals(b.getRating(), addedB.getRating());
		assertTrue(addedBId > 0);
	}
	
	@Test
	public void addBook_WhenNullRating()
	{
		//Arrange
		Book b = new Book("The Wonderful Wizard of Oz", 1900, 200,
				ReadingStatus.COMPLETED, authorId1, genreId1, null);
		
		//Act
		Book addedB = repository.addBook(b);
		int addedBId = addedB.getBookId();
		
		//Assert
		assertEquals(addedBId, b.getBookId());
		assertTrue(b.checkEquality(addedB));
		assertEquals(b.getStatus(), addedB.getStatus());
		assertNull(addedB.getRating());
	}
	
	@Test
	public void addMultipleBooks_AssignsUniqueIds()
	{
		//Arrange
		Book b1 = new Book("The Wonderful Wizard of Oz", 1900, 200,
				ReadingStatus.COMPLETED, authorId1, genreId1, 3);
		Book b2 = new Book("Murder on the Orient Express", 1934, 310,
				ReadingStatus.COMPLETED, authorId2, genreId2, 4);
		
		//Act
		Book addedB1 = repository.addBook(b1);
		int addedB1Id = addedB1.getBookId();
		
		Book addedB2 = repository.addBook(b2);
		int addedB2Id = addedB2.getBookId();
		
		//Assert
		assertEquals(addedB1Id, b1.getBookId());
		assertTrue(b1.checkEquality(addedB1));
		assertEquals(b1.getStatus(), addedB1.getStatus());
		assertEquals(b1.getRating(), addedB1.getRating());
		
		assertEquals(addedB2Id, b2.getBookId());
		assertTrue(b2.checkEquality(addedB2));
		assertEquals(b2.getStatus(), addedB2.getStatus());
		assertEquals(b2.getRating(), addedB2.getRating());
		
		assertEquals(authorId1, addedB1.getAuthorId());
		assertEquals(genreId1, addedB1.getGenreId());

		assertEquals(authorId2, addedB2.getAuthorId());
		assertEquals(genreId2, addedB2.getGenreId());
		
		assertTrue(addedB1Id > 0);
		assertTrue(addedB2Id > 0);
		assertTrue(addedB1Id != addedB2Id);
	}
	
	//--------------------------FIND A BOOK TESTS
	
	@Test
	public void findBookById_WhenBookExists()
	{
		//Arrange
		Book b = new Book("The Wonderful Wizard of Oz", 1900, 200,
				ReadingStatus.COMPLETED, authorId1, genreId1, 3);
		int bId = repository.addBook(b).getBookId();
		
		//Act
		Optional<Book> result = repository.findBookById(bId);
		
		//Assert
		assertTrue(result.isPresent());
		assertEquals(bId, result.get().getBookId());
		assertTrue(b.checkEquality(result.get()));
		assertEquals(b.getStatus(), result.get().getStatus());
		assertEquals(b.getRating(), result.get().getRating());
	}
	
	@Test
	public void findBookById_WhenBookDoesNotExist()
	{
		//Act
		Optional<Book> result = repository.findBookById(1);
		
		//Assert
		assertTrue(result.isEmpty());
	}
	
	//--------------------------GET ALL BOOKS TESTS
	
	@Test
	public void getAllBooks_WhenRepositoryIsEmpty()
	{
		//Act
		List<Book> books = repository.getAllBooks();
		
		//Assert
		assertTrue(books.isEmpty());
	}
	
	@Test
	public void getAllBooks_WhenBooksExist()
	{
		//Arrange
		Book b1 = new Book("The Wonderful Wizard of Oz", 1900, 200,
				ReadingStatus.COMPLETED, authorId1, genreId1, 3);
		Book b2 = new Book("Murder on the Orient Express", 1934, 310,
				ReadingStatus.COMPLETED, authorId2, genreId2, 4);

		repository.addBook(b1);
		repository.addBook(b2);
		
		//Act
		List<Book> books = repository.getAllBooks();
		
		//Assert
		assertEquals(2, books.size());
		assertTrue(books.stream().anyMatch(b -> b.checkEquality(b1)));
		assertTrue(books.stream().anyMatch(b -> b.checkEquality(b2)));
	}
	
	//--------------------------UPDATE A BOOK TESTS
	@Test
	public void updateBook_WhenBookExists()
	{
		//Arrange
		Book b = new Book("The Wonderful Wizard of Oz", 1900, 200,
				ReadingStatus.COMPLETED, authorId1, genreId1, 3);
		Book updatedB = new Book("Murder on the Orient Express", 1934, 310,
				ReadingStatus.COMPLETED, authorId2, genreId2, 4);
		
		Book addedB = repository.addBook(b);
		int bId = addedB.getBookId();
		
		//Act + Assert
		boolean updated = repository.updateBook(bId, updatedB);
		assertTrue(updated);
		Optional<Book> result = repository.findBookById(bId);
		assertTrue(result.isPresent());
		assertEquals(bId, 
				result.get().getBookId());
		assertTrue(updatedB.checkEquality(result.get()));
		assertEquals(updatedB.getStatus(), result.get().getStatus());
		assertEquals(updatedB.getRating(), result.get().getRating());
	}
	
	@Test
	public void updateBook_WhenBookDoesNotExist()
	{
		//Arrange
		Book updatedB = new Book("Murder on the Orient Express", 1934, 310,
				ReadingStatus.COMPLETED, authorId2, genreId2, 4);
		
		//Act + Assert
		assertFalse(repository.updateBook(1, updatedB));
	}
	
	//--------------------------DELETE A BOOK TESTS
	@Test 
	public void deleteBook_WhenBookExists()
	{
		//Arrange
		Book b = new Book("The Wonderful Wizard of Oz", 1900, 200,
				ReadingStatus.COMPLETED, authorId1, genreId1, 3);
		
		Book addedB = repository.addBook(b);
		int bId = addedB.getBookId();
		
		//Act + Assert
		assertTrue(repository.deleteBook(bId));
		Optional<Book> result = repository.findBookById(addedB.getBookId());
		assertTrue(result.isEmpty());
	}
	
	@Test
	public void doNotReuseAnId_WhenDeleting()
	{
		//Arrange
		Book b1 = new Book("The Wonderful Wizard of Oz", 1900, 200,
				ReadingStatus.COMPLETED, authorId1, genreId1, 3);
		Book b2 = new Book("Murder on the Orient Express", 1934, 310,
				ReadingStatus.COMPLETED, authorId2, genreId2, 4);

		Book addedB1 = repository.addBook(b1);
		int bIdBeforeDeleting = addedB1.getBookId();
		
		//Act + Assert
		repository.deleteBook(bIdBeforeDeleting);
		Book addedB2 = repository.addBook(b2);
		int bIdAfterDelete = addedB2.getBookId();
		
		assertTrue(bIdBeforeDeleting != bIdAfterDelete);
	}
	
	@Test 
	public void deleteBook_WhenBookDoesNotExist()
	{	
		//Act + Assert
		assertFalse(repository.deleteBook(1));
	}
	
	//--------------------------DUPLICATE BOOK TESTS -> ADD OPERATION
	
	@Test
	public void existDuplicatesForAdd_WhenNoBooks()
	{
		//Arrange
		Book b = new Book("The Wonderful Wizard of Oz", 1900, 200,
				ReadingStatus.COMPLETED, authorId1, genreId1, 3);
		
		//Act
		boolean result = repository.existsDuplicate(b);
		
		//Assert
		assertFalse(result);
	}
	
	@Test
	public void existDuplicatesForAdd_WhenBookExists()
	{
		//Arrange
		Book b1 = new Book("The Wonderful Wizard of Oz", 1900, 200,
				ReadingStatus.COMPLETED, authorId1, genreId1, 3);
		Book b2 = new Book("Murder on the Orient Express", 1934, 310,
				ReadingStatus.COMPLETED, authorId2, genreId2, 4);
		
		repository.addBook(b1);
		repository.addBook(b2);
		
		Book addedBook = new Book("The Wonderful Wizard of Oz", 1900, 200,
				ReadingStatus.COMPLETED, authorId1, genreId1, 3);
		
		//Act
		boolean result = repository.existsDuplicate(addedBook);
		
		//Assert
		assertTrue(result);
	}
	
	@Test
	public void existDuplicatesForAdd_WhenBookDoesNotExist()
	{
		//Arrange
		Book b1 = new Book("The Wonderful Wizard of Oz", 1900, 200,
				ReadingStatus.COMPLETED, authorId1, genreId1, 3);
		Book b2 = new Book("Murder on the Orient Express", 1934, 310,
				ReadingStatus.COMPLETED, authorId2, genreId2, 4);
		
		repository.addBook(b1);
		repository.addBook(b2);
		
		Book addedBook = new Book("Nemesis", 1971, 290,
				ReadingStatus.COMPLETED, authorId3, genreId3, 5);
		
		//Act
		boolean result = repository.existsDuplicate(addedBook);
		
		//Assert
		assertFalse(result);
	}
	
	@Test
	public void existDuplicatesForAdd_WhenBookExistsWithDifferentStatusOrRating()
	{
		//Arrange
		Book b1 = new Book("The Wonderful Wizard of Oz", 1900, 200,
				ReadingStatus.COMPLETED, authorId1, genreId1, 3);
		Book b2 = new Book("Murder on the Orient Express", 1934, 310,
				ReadingStatus.COMPLETED, authorId2, genreId2, 4);
		
		repository.addBook(b1);
		repository.addBook(b2);
		
		Book addedBook1 = new Book("The Wonderful Wizard of Oz", 1900, 200,
				ReadingStatus.READING, authorId1, genreId1, 3);
		
		Book addedBook2 = new Book("Murder on the Orient Express", 1934, 310,
				ReadingStatus.COMPLETED, authorId2, genreId2, 2);
		
		//Act
		boolean result1 = repository.existsDuplicate(addedBook1);
		boolean result2 = repository.existsDuplicate(addedBook2);
		
		//Assert
		assertTrue(result1);
		assertTrue(result2);
	}
	
	//--------------------------DUPLICATE BOOK TESTS -> UPDATE OPERATION
	
	@Test
	public void existDuplicatesForUpdate_WhenMatchingBookIdIsExcludedId()
	{
		//Arrange
		Book b1 = new Book("The Wonderful Wizard of Oz", 1900, 200,
				ReadingStatus.COMPLETED, authorId1, genreId1, 3);
		Book b2 = new Book("Murder on the Orient Express", 1934, 310,
				ReadingStatus.COMPLETED, authorId2, genreId2, 4);
		
		int aaddedB1Id = repository.addBook(b1).getBookId();
		repository.addBook(b2);
		
		Book updatedBook = new Book("The Wonderful Wizard of Oz", 1900, 200,
				ReadingStatus.COMPLETED, authorId1, genreId1, 3);
		updatedBook.setBookId(aaddedB1Id);
		
		//Act
		boolean result = repository.existsDuplicate(updatedBook, aaddedB1Id);
		
		//Assert
		assertFalse(result);
	}
	
	@Test
	public void existDuplicatesForUpdate_WhenMatchingBookExists()
	{
		//Arrange
		Book b1 = new Book("The Wonderful Wizard of Oz", 1900, 200,
				ReadingStatus.COMPLETED, authorId1, genreId1, 3);
		Book b2 = new Book("Murder on the Orient Express", 1934, 310,
				ReadingStatus.COMPLETED, authorId2, genreId2, 4);
		
		int addedB1Id = repository.addBook(b1).getBookId();
		repository.addBook(b2);
		
		Book updatedBook = new Book("Murder on the Orient Express", 1934, 310,
				ReadingStatus.COMPLETED, authorId2, genreId2, 4);
		updatedBook.setBookId(addedB1Id);
		
		//Act
		boolean result = repository.existsDuplicate(updatedBook, addedB1Id);
		
		//Assert
		assertTrue(result);
	}
	
	@Test
	public void existDuplicatesForUpdate_WhenMatchingBookDoesNotExist()
	{
		//Arrange
		Book b1 = new Book("The Wonderful Wizard of Oz", 1900, 200,
				ReadingStatus.COMPLETED, authorId1, genreId1, 3);
		Book b2 = new Book("Murder on the Orient Express", 1934, 310,
				ReadingStatus.COMPLETED, authorId2, genreId2, 4);
		
		int addedB1Id = repository.addBook(b1).getBookId();
		repository.addBook(b2);
		
		Book updatedBook = new Book("Nemesis", 1971, 290,
				ReadingStatus.COMPLETED, authorId3, genreId3, 5);
		updatedBook.setBookId(addedB1Id);
		
		//Act
		boolean result = repository.existsDuplicate(updatedBook, addedB1Id);
		
		//Assert
		assertFalse(result);
	}
}
