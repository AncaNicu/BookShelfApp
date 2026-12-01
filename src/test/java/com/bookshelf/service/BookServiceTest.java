package com.bookshelf.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.bookshelf.enums.ReadingStatus;
import com.bookshelf.exception.DuplicateBookException;
import com.bookshelf.model.Author;
import com.bookshelf.model.Book;
import com.bookshelf.model.Genre;
import com.bookshelf.repository.interfaces.IAuthorRepository;
import com.bookshelf.repository.interfaces.IBookRepository;
import com.bookshelf.repository.interfaces.IGenreRepository;
import com.bookshelf.service.classes.BookService;
import com.bookshelf.unitofwork.interfaces.IUnitOfWork;
import com.bookshelf.unitofwork.interfaces.IUnitOfWorkFactory;

@ExtendWith(MockitoExtension.class)
public class BookServiceTest 
{
	@Mock
	private IUnitOfWorkFactory factoryMock;
	
	@Mock
	private IUnitOfWork uowMock;
	
	@Mock
	private IAuthorRepository authorRepositoryMock;
	@Mock
	private IBookRepository bookRepositoryMock;
	@Mock
	private IGenreRepository genreRepositoryMock;
	
	private BookService service;
	
	@BeforeEach
	void setUp()
	{
		service = new BookService(factoryMock);
	}
	
	//configures the unit of work 
	private void mockUnitOfWork()
	{
	    when(factoryMock.create()).thenReturn(uowMock);
	}
	
	private void mockBookRepository()
	{
	    when(uowMock.books()).thenReturn(bookRepositoryMock);
	}
	
	private void mockAuthorAndGenreRepositories()
	{
		when(uowMock.authors()).thenReturn(authorRepositoryMock);
		when(uowMock.genres()).thenReturn(genreRepositoryMock);
	}
	
	//------------------ADD A BOOK TESTS
	
	@Test
	public void addBook_WhenBookIsValid()
	{
		//Arrange
		mockUnitOfWork();
		mockBookRepository();
		mockAuthorAndGenreRepositories();
		
		int authorId = 100;
		Author a = new Author("Agatha", "Christie", "British");
		int genreId = 122;
		Genre g = new Genre("Fantasy");
		
		Book b = new Book("The Wonderful Wizard of Oz", 1900, 200,
				ReadingStatus.COMPLETED, authorId, genreId, 3);
		
		when(authorRepositoryMock.findAuthorById(authorId)).thenReturn(Optional.of(a));
		when(genreRepositoryMock.findGenreById(genreId)).thenReturn(Optional.of(g));
		
		when(bookRepositoryMock.existsDuplicate(b)).thenReturn(false);
		
		when(bookRepositoryMock.addBook(b)).thenReturn(b);
		
		//Act
		Book result = service.addBook(b);
		
		//Assert
		assertSame(b, result);
		
		verify(factoryMock).create();
		
		verify(authorRepositoryMock).findAuthorById(authorId);
		verify(genreRepositoryMock).findGenreById(genreId);
		
		verify(bookRepositoryMock).existsDuplicate(b);
		verify(bookRepositoryMock).addBook(b);
		
		verify(uowMock).commit();
		verify(uowMock).close();
	}
	
	@Test
	public void addBook_WhenBookIsInvalid()
	{
		//Arrange
		mockUnitOfWork();
		mockAuthorAndGenreRepositories();
		
		int invalidAuthorId = 100;
		int invalidGenreId = 111;
		
		Book b = new Book("The Wonderful Wizard of Oz", 1900, 200,
				ReadingStatus.COMPLETED, invalidAuthorId, invalidGenreId, 3);
		
		when(authorRepositoryMock.findAuthorById(invalidAuthorId)).thenReturn(Optional.empty());
		when(genreRepositoryMock.findGenreById(invalidGenreId)).thenReturn(Optional.empty());
						
		//Act + Assert
		IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
				() -> service.addBook(b));
		
		String expectedMessage = "The author or the genre of the book does not exist.";
		String actualMessage = ex.getMessage();
		
		assertEquals(expectedMessage, actualMessage);
		
		verify(factoryMock).create();
		
		verify(bookRepositoryMock, never()).existsDuplicate(any(Book.class));
		verify(bookRepositoryMock, never()).addBook(any(Book.class));
		
		verify(uowMock, never()).commit();
		verify(uowMock).close();
	}
	
	@Test
	public void addBook_WhenDuplicatedBook()
	{
		//Arrange
		mockUnitOfWork();
		mockBookRepository();
		mockAuthorAndGenreRepositories();
		
		int authorId = 100;
		Author a = new Author("Agatha", "Christie", "British");
		int genreId = 122;
		Genre g = new Genre("Fantasy");
		
		Book b = new Book("The Wonderful Wizard of Oz", 1900, 200,
				ReadingStatus.COMPLETED, authorId, genreId, 3);
		
		when(authorRepositoryMock.findAuthorById(authorId)).thenReturn(Optional.of(a));
		when(genreRepositoryMock.findGenreById(genreId)).thenReturn(Optional.of(g));
		
		when(bookRepositoryMock.existsDuplicate(b)).thenReturn(true);

						
		//Act + Assert
		DuplicateBookException ex = assertThrows(DuplicateBookException.class,
				() -> service.addBook(b));
		
		String expectedMessage = "The book already exists.";
		String actualMessage = ex.getMessage();
		
		assertEquals(expectedMessage, actualMessage);
		
		verify(factoryMock).create();
		
		verify(bookRepositoryMock).existsDuplicate(b);
		verify(bookRepositoryMock, never()).addBook(any(Book.class));
		
		verify(uowMock, never()).commit();
		verify(uowMock).close();
	}
	
	@Test
	public void addBook_WhenBookIsNull()
	{						
		//Act + Assert
		IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
				() -> service.addBook(null));
		
		String expectedMessage = "The book to be added cannot be null.";
		String actualMessage = ex.getMessage();
		
		assertEquals(expectedMessage, actualMessage);
		
		verify(bookRepositoryMock, never()).existsDuplicate(any(Book.class));
		verify(bookRepositoryMock, never()).addBook(any(Book.class));
		
		verify(factoryMock, never()).create();
	}
	
	//------------------FIND A BOOK TESTS
	
	@Test
	public void findBookById_WhenABookExists()
	{
		//Arrange
		mockUnitOfWork();
		mockBookRepository();
		
		int bId = 1;
		Book b = new Book("The Wonderful Wizard of Oz", 1900, 200,
				ReadingStatus.COMPLETED, 1, 1, 3);
		
		when(bookRepositoryMock.findBookById(bId)).thenReturn(Optional.of(b));
		
		//Act
		Optional<Book> foundBook = service.findBookById(bId);
		
		//Assert
		assertSame(b, foundBook.get());
		assertEquals(b.getTitle(), foundBook.get().getTitle());
		assertEquals(b.getPublicationYear(), foundBook.get().getPublicationYear());
		assertEquals(b.getTotalPages(), foundBook.get().getTotalPages());
		assertEquals(b.getStatus(), foundBook.get().getStatus());
		assertEquals(b.getRating(), foundBook.get().getRating());
		assertEquals(b.getAuthorId(), foundBook.get().getAuthorId());
		assertEquals(b.getGenreId(), foundBook.get().getGenreId());
		
		verify(factoryMock).create();
		
		verify(bookRepositoryMock).findBookById(bId);
		
		verify(uowMock).close();
	}
	
	@Test
	public void findBookById_WhenBookDoesNotExist()
	{
		//Assert
		mockUnitOfWork();
		mockBookRepository();
		
		int bId = 1;
		
		when(bookRepositoryMock.findBookById(bId)).thenReturn(Optional.empty());
		
		//Act
		Optional<Book> foundBook = service.findBookById(bId);
		
		//Assert
		assertEquals(Optional.empty(), foundBook);
		
		verify(factoryMock).create();
		
		verify(bookRepositoryMock).findBookById(bId);
		
		verify(uowMock).close();
	}
	
	//------------------GET ALL BOOKS TESTS
	
	@Test
	public void getAllBooks_WhenBooksExist()
	{
		//Assert
		mockUnitOfWork();
		mockBookRepository();
		
		Book b1 = new Book("The Wonderful Wizard of Oz", 1900, 200,
				ReadingStatus.COMPLETED, 1, 1, 3);
		Book b2 = new Book("Murder on the Orient Express", 1934, 310,
				ReadingStatus.COMPLETED, 2, 2, 4);
		
		when(bookRepositoryMock.getAllBooks()).thenReturn(List.of(b1, b2));
		
		//Act
		List<Book> books = service.getAllBooks();
		
		//Assert
		assertEquals(2, books.size());
		
		assertEquals(b1.getTitle(), books.get(0).getTitle());
		assertEquals(b1.getPublicationYear(), books.get(0).getPublicationYear());
		assertEquals(b1.getTotalPages(), books.get(0).getTotalPages());
		assertEquals(b1.getStatus(), books.get(0).getStatus());
		assertEquals(b1.getRating(), books.get(0).getRating());
		assertEquals(b1.getAuthorId(), books.get(0).getAuthorId());
		assertEquals(b1.getGenreId(), books.get(0).getGenreId());
		
		assertEquals(b2.getTitle(), books.get(1).getTitle());
		assertEquals(b2.getPublicationYear(), books.get(1).getPublicationYear());
		assertEquals(b2.getTotalPages(), books.get(1).getTotalPages());
		assertEquals(b2.getStatus(), books.get(1).getStatus());
		assertEquals(b2.getRating(), books.get(1).getRating());
		assertEquals(b2.getAuthorId(), books.get(1).getAuthorId());
		assertEquals(b2.getGenreId(), books.get(1).getGenreId());
		
		verify(factoryMock).create();
		
		verify(bookRepositoryMock).getAllBooks();
		
		verify(uowMock).close();
	}
	
	@Test
	public void getAllBooks_WhenBooksDoNotExist()
	{
		//Assert
		mockUnitOfWork();
		mockBookRepository();
		
		when(bookRepositoryMock.getAllBooks()).thenReturn(List.of());
		
		//Act
		List<Book> books = service.getAllBooks();
		
		//Assert
		assertTrue(books.isEmpty());
		
		verify(factoryMock).create();
		
		verify(bookRepositoryMock).getAllBooks();
		
		verify(uowMock).close();
	}
	
	//------------------UPDATE A BOOK TESTS
	
	@Test
	public void updateBook_WhenBookIsValid()
	{
		//Arrange
		mockUnitOfWork();
		mockBookRepository();
		mockAuthorAndGenreRepositories();
		
		int bId = 1;
		int authorId = 100;
		Author a = new Author("Agatha", "Christie", "British");
		int genreId = 122;
		Genre g = new Genre("Fantasy");
		
		Book b = new Book("The Wonderful Wizard of Oz", 1900, 200,
				ReadingStatus.COMPLETED, authorId, genreId, 3);
		
		when(authorRepositoryMock.findAuthorById(authorId)).thenReturn(Optional.of(a));
		when(genreRepositoryMock.findGenreById(genreId)).thenReturn(Optional.of(g));
		
		when(bookRepositoryMock.existsDuplicate(b, bId)).thenReturn(false);
		
		when(bookRepositoryMock.updateBook(bId, b)).thenReturn(true);
		
		//Act
		boolean result = service.updateBook(bId, b);
		
		//Assert
		assertTrue(result);
		
		verify(factoryMock).create();
		
		verify(authorRepositoryMock).findAuthorById(authorId);
		verify(genreRepositoryMock).findGenreById(genreId);
		
		verify(bookRepositoryMock).existsDuplicate(b, bId);
		verify(bookRepositoryMock).updateBook(bId, b);
		
		verify(uowMock).commit();
		verify(uowMock).close();
	}
	
	@Test
	public void updateBook_WhenBookIsInvalid()
	{
		//Arrange
		mockUnitOfWork();
		mockAuthorAndGenreRepositories();
		
		int invalidAuthorId = 100;
		int invalidGenreId = 111;
		
		int bId = 1;
		
		Book b = new Book("The Wonderful Wizard of Oz", 1900, 200,
				ReadingStatus.COMPLETED, invalidAuthorId, invalidGenreId, 3);
		
		when(authorRepositoryMock.findAuthorById(invalidAuthorId)).thenReturn(Optional.empty());
		when(genreRepositoryMock.findGenreById(invalidGenreId)).thenReturn(Optional.empty());
						
		//Act + Assert
		IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
				() -> service.updateBook(bId, b));
		
		String expectedMessage = "The author or the genre of the book does not exist.";
		String actualMessage = ex.getMessage();
		
		assertEquals(expectedMessage, actualMessage);
		
		verify(factoryMock).create();
		
		verify(bookRepositoryMock, never()).existsDuplicate(any(Book.class), anyInt());
		verify(bookRepositoryMock, never()).updateBook(anyInt(), any(Book.class));
		
		verify(uowMock, never()).commit();
		verify(uowMock).close();
	}
	
	@Test
	public void updateBook_WhenDuplicatedBook()
	{
		//Arrange
		mockUnitOfWork();
		mockBookRepository();
		mockAuthorAndGenreRepositories();
		
		int bId = 1;
		int authorId = 100;
		Author a = new Author("Agatha", "Christie", "British");
		int genreId = 122;
		Genre g = new Genre("Fantasy");
		
		Book b = new Book("The Wonderful Wizard of Oz", 1900, 200,
				ReadingStatus.COMPLETED, authorId, genreId, 3);
		
		when(authorRepositoryMock.findAuthorById(authorId)).thenReturn(Optional.of(a));
		when(genreRepositoryMock.findGenreById(genreId)).thenReturn(Optional.of(g));
		
		when(bookRepositoryMock.existsDuplicate(b, bId)).thenReturn(true);

						
		//Act + Assert
		DuplicateBookException ex = assertThrows(DuplicateBookException.class,
				() -> service.updateBook(bId, b));
		
		String expectedMessage = "The book with the updated data already exists.";
		String actualMessage = ex.getMessage();
		
		assertEquals(expectedMessage, actualMessage);
		
		verify(factoryMock).create();
		
		verify(bookRepositoryMock).existsDuplicate(b, bId);
		verify(bookRepositoryMock, never()).updateBook(anyInt(), any(Book.class));
		
		verify(uowMock, never()).commit();
		verify(uowMock).close();
	}
	
	@Test
	public void updateBook_WhenBookIsNull()
	{	
		//Arrange
		int bId = 1;
				
		//Act + Assert
		IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
				() -> service.updateBook(bId, null));
		
		String expectedMessage = "The book to be updated cannot be null.";
		String actualMessage = ex.getMessage();
		
		assertEquals(expectedMessage, actualMessage);
		
		verify(factoryMock, never()).create();
		
		verify(bookRepositoryMock, never()).existsDuplicate(any(Book.class), anyInt());
		verify(bookRepositoryMock, never()).updateBook(anyInt(), any(Book.class));
		
		verify(uowMock, never()).commit();
	}
	
	@Test
	public void updateBook_WhenBookDoesNotExist()
	{
		//Arrange
		mockUnitOfWork();
		mockBookRepository();
		mockAuthorAndGenreRepositories();
		
		int bId = 1;
		int authorId = 100;
		Author a = new Author("Agatha", "Christie", "British");
		int genreId = 122;
		Genre g = new Genre("Fantasy");
		
		Book b = new Book("The Wonderful Wizard of Oz", 1900, 200,
				ReadingStatus.COMPLETED, authorId, genreId, 3);
		
		when(authorRepositoryMock.findAuthorById(authorId)).thenReturn(Optional.of(a));
		when(genreRepositoryMock.findGenreById(genreId)).thenReturn(Optional.of(g));
		
		when(bookRepositoryMock.existsDuplicate(b, bId)).thenReturn(false);
		
		when(bookRepositoryMock.updateBook(bId, b)).thenReturn(false);
		
		//Act
		boolean result = service.updateBook(bId, b);
		
		//Assert
		assertFalse(result);
		
		verify(factoryMock).create();
		
		verify(bookRepositoryMock).existsDuplicate(b, bId);
		verify(bookRepositoryMock).updateBook(bId, b);
		
		verify(uowMock, never()).commit();
		verify(uowMock).close();
	}
	
	//------------------DELETE A BOOK TESTS
	
	@Test
	public void deleteBook_WhenBookExists()
	{
		//Arrange
		mockUnitOfWork();
		mockBookRepository();
		
		int bId = 1;
				
		when(bookRepositoryMock.deleteBook(bId)).thenReturn(true);
		
		//Act
		boolean result = service.deleteBook(bId);
		
		//Assert
		assertTrue(result);
		
		verify(factoryMock).create();
		
		verify(bookRepositoryMock).deleteBook(bId);
		
		verify(uowMock).commit();
		verify(uowMock).close();
	}
	
	@Test
	public void deleteBook_WhenBookDoesNotExist()
	{
		//Arrange
		mockUnitOfWork();
		mockBookRepository();
		
		int bId = 1;
				
		when(bookRepositoryMock.deleteBook(bId)).thenReturn(false);
		
		//Act
		boolean result = service.deleteBook(bId);
		
		//Assert
		assertFalse(result);
		
		verify(factoryMock).create();
		
		verify(bookRepositoryMock).deleteBook(bId);
		
		verify(uowMock, never()).commit();
		verify(uowMock).close();
	}
}
