package com.bookshelf.unitofwork;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.bookshelf.enums.ReadingStatus;
import com.bookshelf.model.Author;
import com.bookshelf.model.Book;
import com.bookshelf.model.Genre;
import com.bookshelf.unitofwork.classes.InMemoryUnitOfWorkFactory;
import com.bookshelf.unitofwork.interfaces.IUnitOfWork;

public class InMemoryUnitOfWorkTest 
{
	private InMemoryUnitOfWorkFactory factory;
	
	private IUnitOfWork unitOfWork;
	
	@BeforeEach
	public void setUp()
	{
		factory = new InMemoryUnitOfWorkFactory();
		
		unitOfWork = factory.create();
	}
	
	@AfterEach
	public void closeUOW()
	{
		unitOfWork.close();
	}
	
	//-------------------REPOSITORIES ACCESS TESTS
	
	//check if uow.authors() provides a valid repo
	@Test
	public void unitOfWork_ProvidesAuthorRepository()
	{
		//Act + Assert
		assertNotNull(unitOfWork.authors());
	}
	
	//check if uow.books() provides a valid repo
	@Test
	public void unitOfWork_ProvidesBookRepository()
	{
		//Act + Assert
		assertNotNull(unitOfWork.books());
	}
	
	//check if uow.genres() provides a valid repo
	@Test
	public void unitOfWork_ProvidesGenreRepository()
	{
		//Act + Assert
		assertNotNull(unitOfWork.genres());
	}
	
	//check if all the repos provided by uow 
	//work together through the same uow
	@Test
	public void unitOfWork_ProvidesAllRepositories()
	{
		//Arrange + Act	
		Author author = new Author("Lewis", "Carroll", "British");
		int authorId = unitOfWork.authors().addAuthor(author).getAuthorId();
		
		Genre genre = new Genre("Fantasy");
		int genreId = unitOfWork.genres().addGenre(genre).getGenreId();
		
		Book book = new Book("The Wonderful Wizard of Oz", 1900, 200,
		        ReadingStatus.COMPLETED, authorId, genreId, 3);
		unitOfWork.books().addBook(book);
		
		//Assert
		//check if all objects were added successfully through the uow
		Optional<Author> retrievedAuthor = unitOfWork.authors().findAuthorById(authorId);
		assertFalse(retrievedAuthor.isEmpty());
		assertSame(retrievedAuthor.get(), author);
		
		Optional<Genre> retrievedGenre = unitOfWork.genres().findGenreById(genreId);
		assertFalse(retrievedGenre.isEmpty());
		assertSame(retrievedGenre.get(), genre);
		
		Optional<Book> retrievedBook = unitOfWork.books().findBookById(book.getBookId());
		assertFalse(retrievedBook.isEmpty());
		assertSame(retrievedBook.get(), book);
	}
	
	//-------------------COMMIT BEHAVIOUR
	
	@Test
	public void commit_PersistsChanges()
	{
		//Arrange + Act
		//add an author through the current uow
		Author author = new Author("Lewis", "Carroll", "British");
		int authorId = unitOfWork.authors().addAuthor(author).getAuthorId();
		
		//commit the changes
		unitOfWork.commit();
		
		//create a new uow through the same factory
		try(IUnitOfWork newUnitOfWork = factory.create())
		{
			//Assert
			//check that we can find the author through the 
			//authors repo of the new uow
			assertTrue(newUnitOfWork.authors().
					findAuthorById(authorId).isPresent());
		}
	}
	
	@Test
	public void commit_PersistsChangesAcrossAllRepositories()
	{
		//Arrange + Act	
		//add the objects to the current uow
		Author author = new Author("Lewis", "Carroll", "British");
		int authorId = unitOfWork.authors().addAuthor(author).getAuthorId();
		
		Genre genre = new Genre("Fantasy");
		int genreId = unitOfWork.genres().addGenre(genre).getGenreId();
		
		Book book = new Book("The Wonderful Wizard of Oz", 1900, 200,
		        ReadingStatus.COMPLETED, authorId, genreId, 3);
		int bookId = unitOfWork.books().addBook(book).getBookId();
		
		//commit the changes
		unitOfWork.commit();
		
		//create a new uow through the same factory
		try(IUnitOfWork newUnitOfWork = factory.create())
		{
			//Assert
			//check that we can find the objects through the 
			//repos of the new uow
			assertTrue(newUnitOfWork.authors().
					findAuthorById(authorId).isPresent());
			assertTrue(newUnitOfWork.genres().
					findGenreById(genreId).isPresent());
			assertTrue(newUnitOfWork.books().
					findBookById(bookId).isPresent());
		}
	}
	
	//-------------------ROLLBACK BEHAVIOUR
	
	@Test
	public void rollback_DiscardsChanges()
	{
		//Arrange + Act
		//add an author through the current uow
		Author author = new Author("Lewis", "Carroll", "British");
		int authorId = unitOfWork.authors().addAuthor(author).getAuthorId();
		
		//discard the changes
		unitOfWork.rollback();
		
		//create a new uow through the same factory
		try(IUnitOfWork newUnitOfWork = factory.create())
		{
			//Assert
			//check that we can't find the author through the 
			//authors repo of the new uow
			assertTrue(newUnitOfWork.authors().
					findAuthorById(authorId).isEmpty());
		}
	}
	
	@Test
	public void rollback_DoesNotAffectPreviouslyCommittedData()
	{
		//Arrange + Act
		int author1Id, author2Id;
		
		//add an author through the uow
		Author author1 = new Author("Lewis", "Carroll", "British");
		author1Id = unitOfWork.authors().addAuthor(author1).getAuthorId();
		
		//commit the changes
		unitOfWork.commit();
		
		//create a new uow through the same factory
		try(IUnitOfWork newUnitOfWork = factory.create())
		{
			//add another author through the new uow
			Author author2 = new Author("Emily", "Bronte", "British");
			author2Id = newUnitOfWork.authors().addAuthor(author2).getAuthorId();
			
			//discard the changes
			newUnitOfWork.rollback();
		}

		try(IUnitOfWork assertUnitOfWork = factory.create())
		{
			//Assert
			//check if the committed data is still there
			assertTrue(assertUnitOfWork.authors().
					findAuthorById(author1Id).isPresent());
			
			//and the discarded data is not 
			assertTrue(assertUnitOfWork.authors().
					findAuthorById(author2Id).isEmpty());
		}
	}
	
	//-------------------CLOSE BEHAVIOUR
	
	//checks that the uncommitted changes are not present
	//after closing the uow
	@Test
	public void close_RollsBackUncommittedChanges()
	{
		//Arrange
		//add an author through the current uow
		//without committing the changes
		Author author = new Author("Lewis", "Carroll", "British");
		int authorId = unitOfWork.authors().addAuthor(author).getAuthorId();
		
		//Act
		//close the uow
		unitOfWork.close();
		
		//create a new uow through the same factory
		try(IUnitOfWork newUnitOfWork = factory.create())
		{
			//Assert
			//check that we can't find the author through the 
			//authors repo of the new uow
			//because the changes were discarded
			assertTrue(newUnitOfWork.authors().
					findAuthorById(authorId).isEmpty());
		}
	}
	
	//checks that the committed changes 
	//are still present after closing the uow
	@Test
	public void close_AfterCommitDoesNotUndoChanges()
	{
		//Arrange
		//add an author through the current uow
		Author author = new Author("Lewis", "Carroll", "British");
		int authorId = unitOfWork.authors().addAuthor(author).getAuthorId();
		
		//commit the changes
		unitOfWork.commit();
		
		//Act
		//close the uow
		unitOfWork.close();
		
		//create a new uow through the same factory
		try(IUnitOfWork newUnitOfWork = factory.create())
		{
			//Assert
			//check that we can find the author through the 
			//authors repo of the new uow
			//because the changes were commited
			assertTrue(newUnitOfWork.authors().
					findAuthorById(authorId).isPresent());
		}
	}
	
	//checks that calling close() after rollback() 
	//doesn't throw any exception
	@Test
	public void close_AfterRollbackDoesNotCauseProblems()
	{
		//Arrange
		//add an author through the current uow
		Author author = new Author("Lewis", "Carroll", "British");
		unitOfWork.authors().addAuthor(author);
		
		//discard the changes
		unitOfWork.rollback();
		
		//Act + Assert
		//close the uow
		assertDoesNotThrow(() -> unitOfWork.close());
	}
}
