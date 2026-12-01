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
import com.bookshelf.exception.DuplicateAuthorException;
import com.bookshelf.model.Author;
import com.bookshelf.model.Book;
import com.bookshelf.repository.interfaces.IAuthorRepository;
import com.bookshelf.repository.interfaces.IBookRepository;
import com.bookshelf.service.classes.AuthorService;
import com.bookshelf.unitofwork.interfaces.IUnitOfWork;
import com.bookshelf.unitofwork.interfaces.IUnitOfWorkFactory;

@ExtendWith(MockitoExtension.class)
public class AuthorServiceTest 
{
	@Mock
	private IUnitOfWorkFactory factoryMock;
	
	@Mock
	private IUnitOfWork uowMock;
	
	@Mock
	private IAuthorRepository authorRepositoryMock;
	
	@Mock
	private IBookRepository bookRepositoryMock;
	
	private AuthorService service;
	
	@BeforeEach
	void setUp()
	{
		service = new AuthorService(factoryMock);
	}
	
	//configures the unit of work 
	private void mockUnitOfWork()
	{
	    when(factoryMock.create()).thenReturn(uowMock);
	    when(uowMock.authors()).thenReturn(authorRepositoryMock);
	}

	private void mockBookRepository()
	{
	    when(uowMock.books()).thenReturn(bookRepositoryMock);
	}
	
	//------------------ADD AN AUTHOR TESTS
	
	@Test
	public void addAuthor_WhenAuthorIsValid()
	{
		//Arrange
		mockUnitOfWork();
		
		Author a = new Author("Agatha", "Christie", "British");
		
		when(authorRepositoryMock.existsDuplicate(a)).thenReturn(false);
		
		when(authorRepositoryMock.addAuthor(a)).thenReturn(a);
		
		//Act
		Author result = service.addAuthor(a);
		
		//Assert
		assertSame(a, result);

		verify(factoryMock).create();
		
		verify(authorRepositoryMock).existsDuplicate(a);
		verify(authorRepositoryMock).addAuthor(a);
		
		verify(uowMock).commit();
		verify(uowMock).close();
	}
	
	@Test
	public void addAuthor_WhenDuplicateAuthor()
	{
		//Arrange
		mockUnitOfWork();
		
		Author a = new Author("Agatha", "Christie", "British");
				
		when(authorRepositoryMock.existsDuplicate(a)).thenReturn(true);
		
		//Act + Assert
		//check if it throws an exception
		DuplicateAuthorException ex = assertThrows(DuplicateAuthorException.class,
				() -> service.addAuthor(a));
		
		String expectedMessage = "The author already exists.";
		String actualMessage = ex.getMessage();
		
		//with the proper message
		assertEquals(expectedMessage, actualMessage);
		
		verify(authorRepositoryMock).existsDuplicate(a);
		verify(authorRepositoryMock, never()).addAuthor(a);
		
		verify(uowMock, never()).commit();
		verify(uowMock).close();
	}
	
	@Test
	public void addAuthor_WhenNullAuthor()
	{		
		//Act + Assert
		IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
				() -> service.addAuthor(null));
		
		String expectedMessage = "The author to be added cannot be null.";
		String actualMessage = ex.getMessage();
		
		assertEquals(expectedMessage, actualMessage);
		
		verify(factoryMock, never()).create();
	}
	
	//------------------FIND AN AUTHOR TESTS
	
	@Test
	public void findAuthorById_WhenAuthorExists()
	{
		//Arrange
		mockUnitOfWork();
		
		int aId = 1;
		Author a = new Author("Agatha", "Christie", "British");
		
		when(authorRepositoryMock.findAuthorById(aId)).thenReturn(Optional.of(a));
		
		//Act
		Optional<Author> foundAuthor = service.findAuthorById(aId);
		
		//Assert
		assertSame(a, foundAuthor.get());
		assertEquals(a.getFirstName(), foundAuthor.get().getFirstName());
		assertEquals(a.getLastName(), foundAuthor.get().getLastName());
		assertEquals(a.getNationality(), foundAuthor.get().getNationality());
		
		verify(factoryMock).create();
		
		verify(authorRepositoryMock).findAuthorById(aId);
		
		verify(uowMock).close();
	}
	
	@Test
	public void findAuthorById_WhenAuthorDoesNotExist()
	{
		//Assert
		mockUnitOfWork();
		
		int aId = 1;
		
		when(authorRepositoryMock.findAuthorById(aId)).thenReturn(Optional.empty());
		
		//Act
		Optional<Author> foundAuthor = service.findAuthorById(aId);
		
		//Assert
		assertEquals(Optional.empty(), foundAuthor);
		
		verify(factoryMock).create();
		
		verify(authorRepositoryMock).findAuthorById(aId);
		
		verify(uowMock).close();
	}
	
	//------------------GET ALL AUTHORS TESTS
	
	@Test
	public void getAllAuthors_WhenAuthorsExist()
	{
		//Assert
		mockUnitOfWork();
		
		Author a1 = new Author("Agatha", "Christie", "British");
		Author a2 = new Author("Emily", "Dickinson", "British");
		
		when(authorRepositoryMock.getAllAuthors()).thenReturn(List.of(a1, a2));
		
		//Act
		List<Author> authors = service.getAllAuthors();
		
		//Assert
		assertEquals(2, authors.size());
		
		assertEquals(a1.getFirstName(), authors.get(0).getFirstName());
		assertEquals(a1.getLastName(), authors.get(0).getLastName());
		assertEquals(a1.getNationality(), authors.get(0).getNationality());
		
		assertEquals(a2.getFirstName(), authors.get(1).getFirstName());
		assertEquals(a2.getLastName(), authors.get(1).getLastName());
		assertEquals(a2.getNationality(), authors.get(1).getNationality());
		
		verify(factoryMock).create();
		
		verify(authorRepositoryMock).getAllAuthors();
		
		verify(uowMock).close();
	}
	
	@Test
	public void getAllAuthors_WhenAuthorsDoNotExist()
	{
		//Assert
		mockUnitOfWork();
		
		when(authorRepositoryMock.getAllAuthors()).thenReturn(List.of());
		
		//Act
		List<Author> authors = service.getAllAuthors();
		
		//Assert
		assertTrue(authors.isEmpty());
		
		verify(factoryMock).create();
		
		verify(authorRepositoryMock).getAllAuthors();
		
		verify(uowMock).close();
	}
	
	//------------------UPDATE AN AUTHOR TESTS
	
	@Test
	public void updateAuthor_WhenAuthorIsValid()
	{
		//Arrange
		mockUnitOfWork();
		
		int aId = 1;
		Author updatedA = new Author("Agatha", "Christie", "British");
		
		when(authorRepositoryMock.existsDuplicate(updatedA, aId)).thenReturn(false);
		
		when(authorRepositoryMock.updateAuthor(aId, updatedA)).thenReturn(true);
		
		//Act
		boolean result = service.updateAuthor(aId, updatedA);
		
		//Assert
		assertTrue(result);
		
		verify(factoryMock).create();
		
		verify(authorRepositoryMock).existsDuplicate(updatedA, aId);
		verify(authorRepositoryMock).updateAuthor(aId, updatedA);
		
		verify(uowMock).commit();
		verify(uowMock).close();
	}
	
	@Test
	public void updateAuthor_WhenDuplicateAuthor()
	{
		//Arrange
		mockUnitOfWork();
		
		int aId = 1;
		Author updatedA = new Author("Agatha", "Christie", "British");
		
		when(authorRepositoryMock.existsDuplicate(updatedA, aId)).thenReturn(true);
		
		//Act + Assert
		DuplicateAuthorException ex = assertThrows(DuplicateAuthorException.class,
				() -> service.updateAuthor(aId, updatedA));
		
		String expectedMessage = "The author with the updated data already exists.";
		String actualMessage = ex.getMessage();
		
		//with the proper message
		assertEquals(expectedMessage, actualMessage);
		
		verify(factoryMock).create();
		
		verify(authorRepositoryMock).existsDuplicate(updatedA, aId);
		verify(authorRepositoryMock, never()).updateAuthor(aId, updatedA);
		
		verify(uowMock, never()).commit();
		verify(uowMock).close();
	}
	
	@Test
	public void updateAuthor_WhenNullAuthor()
	{		
		//Arrange
		int aId = 1;
		
		//Act + Assert
		IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
				() -> service.updateAuthor(aId, null));
		
		String expectedMessage = "The author to be updated cannot be null.";
		String actualMessage = ex.getMessage();
		
		assertEquals(expectedMessage, actualMessage);
		
		verify(factoryMock, never()).create();
		
		verify(authorRepositoryMock, never()).existsDuplicate(any(Author.class));
		verify(authorRepositoryMock, never()).updateAuthor(anyInt(), any(Author.class));
		
		verify(uowMock, never()).commit();
	}
	
	@Test
	public void updateAuthor_WhenAuthorDoesNotExist()
	{
		//Arrange
		mockUnitOfWork();
		
		int aId = 1;
		Author updatedA = new Author("Agatha", "Christie", "British");
		
		when(authorRepositoryMock.existsDuplicate(updatedA, aId)).thenReturn(false);
		
		when(authorRepositoryMock.updateAuthor(aId, updatedA)).thenReturn(false);
		
		//Act
		boolean result = service.updateAuthor(aId, updatedA);
		
		//Assert
		assertFalse(result);
		
		verify(factoryMock).create();
		
		verify(authorRepositoryMock).existsDuplicate(updatedA, aId);
		verify(authorRepositoryMock).updateAuthor(aId, updatedA);
		
		verify(uowMock, never()).commit();
		verify(uowMock).close();
	}
	
	//------------------DELETE AN AUTHOR TESTS
	
	@Test
	public void deleteAuthor_WhenAuthorExists()
	{
		//Arrange
		mockUnitOfWork();
		mockBookRepository();
		
		int aId = 1;
		int notAId = 2;
		int gId = 1;
		int b1Id = 1;
		int b2Id = 2;
		
		Author a = new Author("George", "Orwell", "British");
		a.setAuthorId(aId);
		
		Book b1 = new Book("1984", 1948, 200, ReadingStatus.COMPLETED,
				aId, gId, 4);
		b1.setBookId(b1Id);
		
		Book b2 = new Book("Nemesis", 1971, 2074, ReadingStatus.READING,
				notAId, gId, null);
		b2.setBookId(b2Id);
		
		when(authorRepositoryMock.findAuthorById(aId)).thenReturn(Optional.of(a));
		when(bookRepositoryMock.getAllBooks()).thenReturn(List.of(b1, b2));
		
		when(bookRepositoryMock.deleteBook(b1Id)).thenReturn(true);
				
		when(authorRepositoryMock.deleteAuthor(aId)).thenReturn(true);
		
		//Act
		boolean result = service.deleteAuthor(aId);
		
		//Assert
		assertTrue(result);
		
		verify(factoryMock).create();
		
		verify(authorRepositoryMock).findAuthorById(aId);
		
		verify(bookRepositoryMock).getAllBooks();
		verify(bookRepositoryMock).deleteBook(b1Id);
		verify(bookRepositoryMock, never()).deleteBook(b2Id);
		
		verify(authorRepositoryMock).deleteAuthor(aId);
		
		verify(uowMock).commit();
		verify(uowMock).close();
	}
	
	@Test
	public void deleteAuthor_WhenAuthorDoesNotExist()
	{
		//Arrange
		mockUnitOfWork();
		
		int aId = 1;
			
		when(authorRepositoryMock.findAuthorById(aId)).thenReturn(Optional.empty());
		
		//Act
		boolean result = service.deleteAuthor(aId);
		
		//Assert
		assertFalse(result);
		
		verify(factoryMock).create();
		
		verify(authorRepositoryMock).findAuthorById(aId);
		
		verify(bookRepositoryMock, never()).getAllBooks();
		verify(authorRepositoryMock, never()).deleteAuthor(anyInt());
		
		verify(uowMock, never()).commit();
		verify(uowMock).close();
	}
	
	@Test
	public void deleteAuthor_WhenAuthorExistsBookCannotBeDeleted()
	{
		//Arrange
		mockUnitOfWork();
		mockBookRepository();
		
		int aId = 1;
		int notAId = 2;
		int gId = 1;
		int b1Id = 1;
		int b2Id = 2;
		
		Author a = new Author("George", "Orwell", "British");
		
		Book b1 = new Book("1984", 1948, 200, ReadingStatus.COMPLETED,
				aId, gId, 4);
		b1.setBookId(b1Id);
		
		Book b2 = new Book("Nemesis", 1971, 2074, ReadingStatus.READING,
				notAId, gId, null);
		b2.setBookId(b2Id);
		
		when(authorRepositoryMock.findAuthorById(aId)).thenReturn(Optional.of(a));
		when(bookRepositoryMock.getAllBooks()).thenReturn(List.of(b1, b2));
		
		when(bookRepositoryMock.deleteBook(b1Id)).thenReturn(false);
						
		//Act + Assert
		IllegalStateException ex = assertThrows(IllegalStateException.class,
				() -> service.deleteAuthor(aId));
		
		assertEquals("Could not delete a book belonging to the author.", ex.getMessage());
		
		verify(factoryMock).create();
		
		verify(authorRepositoryMock).findAuthorById(aId);
		
		verify(bookRepositoryMock).getAllBooks();
		verify(bookRepositoryMock).deleteBook(b1Id);
		verify(bookRepositoryMock, never()).deleteBook(b2Id);
		
		verify(authorRepositoryMock, never()).deleteAuthor(aId);
		
		verify(uowMock, never()).commit();
		verify(uowMock).close();
	}
	
	@Test
	public void deleteAuthor_WhenAuthorExistsButCannotBeDeleted()
	{
		//Arrange
		mockUnitOfWork();
		mockBookRepository();
		
		int aId = 1;
		int notAId = 2;
		int gId = 1;
		int b1Id = 1;
		int b2Id = 2;
		
		Author a = new Author("George", "Orwell", "British");
		
		Book b1 = new Book("1984", 1948, 200, ReadingStatus.COMPLETED,
				aId, gId, 4);
		b1.setBookId(b1Id);
		
		Book b2 = new Book("Nemesis", 1971, 2074, ReadingStatus.READING,
				notAId, gId, null);
		b2.setBookId(b2Id);
		
		when(authorRepositoryMock.findAuthorById(aId)).thenReturn(Optional.of(a));
		when(bookRepositoryMock.getAllBooks()).thenReturn(List.of(b1, b2));
		
		when(bookRepositoryMock.deleteBook(b1Id)).thenReturn(true);
				
		when(authorRepositoryMock.deleteAuthor(aId)).thenReturn(false);
		
		//Act + Assert
		IllegalStateException ex = assertThrows(IllegalStateException.class,
				() -> service.deleteAuthor(aId));
		
		assertEquals("Could not delete the author.", ex.getMessage());
		
		verify(factoryMock).create();
		
		verify(authorRepositoryMock).findAuthorById(aId);
		
		verify(bookRepositoryMock).getAllBooks();
		verify(bookRepositoryMock).deleteBook(b1Id);
		verify(bookRepositoryMock, never()).deleteBook(b2Id);
		
		verify(authorRepositoryMock).deleteAuthor(aId);
		
		verify(uowMock, never()).commit();
		verify(uowMock).close();
	}
}
