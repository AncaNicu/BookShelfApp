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
import com.bookshelf.exception.DuplicateGenreException;
import com.bookshelf.model.Book;
import com.bookshelf.model.Genre;
import com.bookshelf.repository.interfaces.IBookRepository;
import com.bookshelf.repository.interfaces.IGenreRepository;
import com.bookshelf.service.classes.GenreService;
import com.bookshelf.unitofwork.interfaces.IUnitOfWork;
import com.bookshelf.unitofwork.interfaces.IUnitOfWorkFactory;

@ExtendWith(MockitoExtension.class)
public class GenreServiceTest 
{
	@Mock
	private IUnitOfWorkFactory factoryMock;
	
	@Mock
	private IUnitOfWork uowMock;
	
	@Mock
	private IGenreRepository genreRepositoryMock;
	
	@Mock
	private IBookRepository bookRepositoryMock;
	
	private GenreService service;
	
	@BeforeEach
	void setUp()
	{
		service = new GenreService(factoryMock);
	}
	
	//configures the unit of work 
	private void mockUnitOfWork()
	{
	    when(factoryMock.create()).thenReturn(uowMock);
	    when(uowMock.genres()).thenReturn(genreRepositoryMock);
	}

	private void mockBookRepository()
	{
	    when(uowMock.books()).thenReturn(bookRepositoryMock);
	}
	
	//------------------ADD A GENRE TESTS
	
	@Test
	public void addGenre_WhenGenreIsValid()
	{
		//Arrange
		mockUnitOfWork();
		
		Genre g = new Genre("Fantasy");
		
		when(genreRepositoryMock.existsDuplicate(g)).thenReturn(false);
		
		when(genreRepositoryMock.addGenre(g)).thenReturn(g);
		
		//Act
		Genre result = service.addGenre(g);
		
		//Assert
		assertSame(g, result);
		
		verify(factoryMock).create();
		
		verify(genreRepositoryMock).existsDuplicate(g);
		verify(genreRepositoryMock).addGenre(g);
		
		verify(uowMock).commit();
		verify(uowMock).close();
	}
	
	@Test
	public void addGenre_WhenDuplicateGenre()
	{
		//Arrange
		mockUnitOfWork();
		
		Genre g = new Genre("Fantasy");
		
		when(genreRepositoryMock.existsDuplicate(g)).thenReturn(true);
		
		//Act + Assert
		DuplicateGenreException ex = assertThrows(DuplicateGenreException.class,
				() -> service.addGenre(g));
		
		String expectedMessage = "The genre already exists.";
		String actualMessage = ex.getMessage();
		
		assertEquals(expectedMessage, actualMessage);
		
		verify(factoryMock).create();
		
		verify(genreRepositoryMock).existsDuplicate(g);
		verify(genreRepositoryMock, never()).addGenre(g);
		
		verify(uowMock, never()).commit();
		verify(uowMock).close();
	}
	
	@Test
	public void addGenre_WhenNullGenre()
	{		
		//Act + Assert
		IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
				() -> service.addGenre(null));
		
		String expectedMessage = "The genre to be added cannot be null.";
		String actualMessage = ex.getMessage();
		
		assertEquals(expectedMessage, actualMessage);
		
		verify(factoryMock, never()).create();
	}
	
	//------------------FIND A GENRE TESTS
	
	@Test
	public void findGenreById_WhenGenreExists()
	{
		//Assert
		mockUnitOfWork();
		
		int gId = 1;
		Genre g = new Genre("Fantasy");
		
		when(genreRepositoryMock.findGenreById(gId)).thenReturn(Optional.of(g));
		
		//Act
		Optional<Genre> foundGenre = service.findGenreById(gId);
		
		//Assert
		assertSame(g, foundGenre.get());
		assertEquals(g.getName(), foundGenre.get().getName());
		
		verify(factoryMock).create();
		
		verify(genreRepositoryMock).findGenreById(gId);
		
		verify(uowMock).close();
	}
	
	@Test
	public void findGenreById_WhenGenreDoesNotExist()
	{
		//Assert
		mockUnitOfWork();
		
		int gId = 1;
		
		when(genreRepositoryMock.findGenreById(gId)).thenReturn(Optional.empty());
		
		//Act
		Optional<Genre> foundGenre = service.findGenreById(gId);
		
		//Assert
		assertEquals(Optional.empty(), foundGenre);
		
		verify(factoryMock).create();
		
		verify(genreRepositoryMock).findGenreById(gId);
		
		verify(uowMock).close();
	}
	
	//------------------GET ALL GENRES TESTS
	
	@Test
	public void getAllGenres_WhenGenresExist()
	{
		//Assert
		mockUnitOfWork();
		
		Genre g1 = new Genre("Fantasy");
		Genre g2 = new Genre("Adventure");
		
		when(genreRepositoryMock.getAllGenres()).thenReturn(List.of(g1, g2));
		
		//Act
		List<Genre> genres = service.getAllGenres();
		
		//Assert
		assertEquals(2, genres.size());
		
		assertEquals(g1.getName(), genres.get(0).getName());
		
		assertEquals(g2.getName(), genres.get(1).getName());
		
		verify(factoryMock).create();
		
		verify(genreRepositoryMock).getAllGenres();
		
		verify(uowMock).close();
	}
	
	@Test
	public void getAllGenres_WhenGenresDoNotExist()
	{
		//Assert
		mockUnitOfWork();
		
		when(genreRepositoryMock.getAllGenres()).thenReturn(List.of());
		
		//Act
		List<Genre> genres = service.getAllGenres();
		
		//Assert
		assertTrue(genres.isEmpty());
		
		verify(factoryMock).create();
		
		verify(genreRepositoryMock).getAllGenres();
		
		verify(uowMock).close();
	}
	
	//------------------UPDATE A GENRE TESTS
	
	@Test
	public void updateGenre_WhenGenreIsValid()
	{
		//Arrange
		mockUnitOfWork();
		
		int gId = 1;
		Genre updatedG = new Genre("Fantasy");
		
		when(genreRepositoryMock.existsDuplicate(updatedG, gId)).thenReturn(false);
		
		when(genreRepositoryMock.updateGenre(gId, updatedG)).thenReturn(true);
		
		//Act
		boolean result = service.updateGenre(gId, updatedG);
		
		//Assert
		assertTrue(result);
		
		verify(factoryMock).create();
		
		verify(genreRepositoryMock).existsDuplicate(updatedG, gId);
		verify(genreRepositoryMock).updateGenre(gId, updatedG);
		
		verify(uowMock).commit();
		verify(uowMock).close();
	}
	
	@Test
	public void updateGenre_WhenDuplicateGenre()
	{
		//Arrange
		mockUnitOfWork();
		
		int gId = 1;
		Genre updatedG = new Genre("Fantasy");
		
		when(genreRepositoryMock.existsDuplicate(updatedG, gId)).thenReturn(true);
		
		//Act + Assert
		DuplicateGenreException ex = assertThrows(DuplicateGenreException.class,
				() -> service.updateGenre(gId, updatedG));
		
		String expectedMessage = "The genre with the updated data already exists.";
		String actualMessage = ex.getMessage();
		
		assertEquals(expectedMessage, actualMessage);
		
		verify(factoryMock).create();
		
		verify(genreRepositoryMock).existsDuplicate(updatedG, gId);
		verify(genreRepositoryMock, never()).updateGenre(gId, updatedG);
		
		verify(uowMock, never()).commit();
		verify(uowMock).close();
	}
	
	@Test
	public void updateGenre_WhenNullGenre()
	{		
		//Arrange
		int gId = 1;
		
		//Act + Assert
		IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
				() -> service.updateGenre(gId, null));
		
		String expectedMessage = "The genre to be updated cannot be null.";
		String actualMessage = ex.getMessage();
		
		assertEquals(expectedMessage, actualMessage);
		
		verify(factoryMock, never()).create();
		
		verify(genreRepositoryMock, never()).existsDuplicate(any(Genre.class));
		verify(genreRepositoryMock, never()).updateGenre(anyInt(), any(Genre.class));
		
		verify(uowMock, never()).commit();
	}
	
	@Test
	public void updateGenre_WhenGenreDoesNotExist()
	{
		//Arrange
		mockUnitOfWork();
		
		int gId = 1;
		Genre updatedG = new Genre("Fantasy");
		
		when(genreRepositoryMock.existsDuplicate(updatedG, gId)).thenReturn(false);
		
		when(genreRepositoryMock.updateGenre(gId, updatedG)).thenReturn(false);
		
		//Act
		boolean result = service.updateGenre(gId, updatedG);
		
		//Assert
		assertFalse(result);
		
		verify(factoryMock).create();
		
		verify(genreRepositoryMock).existsDuplicate(updatedG, gId);
		verify(genreRepositoryMock).updateGenre(gId, updatedG);
		
		verify(uowMock, never()).commit();
		verify(uowMock).close();
	}
	
	//------------------DELETE A GENRE TESTS
	
	@Test
	public void deleteGenre_WhenGenreExists()
	{
		//Arrange
		mockUnitOfWork();
		mockBookRepository();
		
		int gId = 1;
		int notGId = 2;
		int aId = 1;
		int b1Id = 1;
		int b2Id = 2;
		
		Genre g = new Genre("Distopy");
		g.setGenreId(gId);
		
		Book b1 = new Book("1984", 1948, 200, ReadingStatus.COMPLETED,
				aId, gId, 4);
		b1.setBookId(b1Id);
		
		Book b2 = new Book("Nemesis", 1971, 2074, ReadingStatus.READING,
				aId, notGId, null);
		b2.setBookId(b2Id);
		
		when(genreRepositoryMock.findGenreById(gId)).thenReturn(Optional.of(g));		
		when(bookRepositoryMock.getAllBooks()).thenReturn(List.of(b1, b2));
		
		when(bookRepositoryMock.deleteBook(b1Id)).thenReturn(true);
		
		when(genreRepositoryMock.deleteGenre(gId)).thenReturn(true);
		
		//Act
		boolean result = service.deleteGenre(gId);
		
		//Assert
		assertTrue(result);
		
		verify(factoryMock).create();
		
		verify(genreRepositoryMock).findGenreById(gId);
		
		verify(bookRepositoryMock).getAllBooks();
		verify(bookRepositoryMock).deleteBook(b1Id);
		verify(bookRepositoryMock, never()).deleteBook(b2Id);
		
		verify(genreRepositoryMock).deleteGenre(gId);
		
		verify(uowMock).commit();
		verify(uowMock).close();
	}
	
	@Test
	public void deleteGenre_WhenGenreDoesNotExist()
	{
		//Arrange
		mockUnitOfWork();
		
		int gId = 1;
				
		when(genreRepositoryMock.findGenreById(gId)).thenReturn(Optional.empty());
		
		//Act
		boolean result = service.deleteGenre(gId);
		
		//Assert
		assertFalse(result);
		
		verify(factoryMock).create();
		
		verify(genreRepositoryMock).findGenreById(gId);
		
		verify(bookRepositoryMock, never()).getAllBooks();
		verify(genreRepositoryMock, never()).deleteGenre(anyInt());
		
		verify(uowMock, never()).commit();
		verify(uowMock).close();
	}
	
	@Test
	public void deleteGenre_WhenGenreExistsBookCannotBeDeleted()
	{
		//Arrange
		mockUnitOfWork();
		mockBookRepository();
		
		int gId = 1;
		int notGId = 2;
		int aId = 1;
		int b1Id = 1;
		int b2Id = 2;
		
		Genre g = new Genre("Distopy");
		g.setGenreId(gId);
		
		Book b1 = new Book("1984", 1948, 200, ReadingStatus.COMPLETED,
				aId, gId, 4);
		b1.setBookId(b1Id);
		
		Book b2 = new Book("Nemesis", 1971, 2074, ReadingStatus.READING,
				aId, notGId, null);
		b2.setBookId(b2Id);
		
		when(genreRepositoryMock.findGenreById(gId)).thenReturn(Optional.of(g));		
		when(bookRepositoryMock.getAllBooks()).thenReturn(List.of(b1, b2));
		
		when(bookRepositoryMock.deleteBook(b1Id)).thenReturn(false);
		
		//Act + Assert
		IllegalStateException ex = assertThrows(IllegalStateException.class,
				() -> service.deleteGenre(gId));
		
		assertEquals("Could not delete a book belonging to the genre.", ex.getMessage());
		
		verify(factoryMock).create();
		
		verify(genreRepositoryMock).findGenreById(gId);
		
		verify(bookRepositoryMock).getAllBooks();
		verify(bookRepositoryMock).deleteBook(b1Id);
		verify(bookRepositoryMock, never()).deleteBook(b2Id);
		
		verify(genreRepositoryMock, never()).deleteGenre(gId);
		
		verify(uowMock, never()).commit();
		verify(uowMock).close();
	}
	
	@Test
	public void deleteGenre_WhenGenreExistsButCannotBeDeleted()
	{
		//Arrange
		mockUnitOfWork();
		mockBookRepository();
		
		int gId = 1;
		int notGId = 2;
		int aId = 1;
		int b1Id = 1;
		int b2Id = 2;
		
		Genre g = new Genre("Distopy");
		g.setGenreId(gId);
		
		Book b1 = new Book("1984", 1948, 200, ReadingStatus.COMPLETED,
				aId, gId, 4);
		b1.setBookId(b1Id);
		
		Book b2 = new Book("Nemesis", 1971, 2074, ReadingStatus.READING,
				aId, notGId, null);
		b2.setBookId(b2Id);
		
		when(genreRepositoryMock.findGenreById(gId)).thenReturn(Optional.of(g));		
		when(bookRepositoryMock.getAllBooks()).thenReturn(List.of(b1, b2));
		
		when(bookRepositoryMock.deleteBook(b1Id)).thenReturn(true);
		
		when(genreRepositoryMock.deleteGenre(gId)).thenReturn(false);
		
		//Act + Assert
		IllegalStateException ex = assertThrows(IllegalStateException.class,
				() -> service.deleteGenre(gId));
		
		assertEquals("Could not delete the genre.", ex.getMessage());
		
		verify(factoryMock).create();
		
		verify(genreRepositoryMock).findGenreById(gId);
		
		verify(bookRepositoryMock).getAllBooks();
		verify(bookRepositoryMock).deleteBook(b1Id);
		verify(bookRepositoryMock, never()).deleteBook(b2Id);
		
		verify(genreRepositoryMock).deleteGenre(gId);
		
		verify(uowMock, never()).commit();
		verify(uowMock).close();
	}
}
