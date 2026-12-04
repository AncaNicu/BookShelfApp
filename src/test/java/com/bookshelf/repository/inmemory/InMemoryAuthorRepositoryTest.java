package com.bookshelf.repository.inmemory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.bookshelf.model.Author;
import com.bookshelf.repository.interfaces.IAuthorRepository;


public class InMemoryAuthorRepositoryTest 
{
	private IAuthorRepository repository;
	
	private InMemoryDatabase database;
	
	@BeforeEach
	public void setUp()
	{
		database = new InMemoryDatabase();
		repository = new InMemoryAuthorRepository(database);
	}
	
	//--------------------------ADD AUTHOR TESTS
	
	//check if the id was correctly added to the new author
	//and the added author is the same as the parameter
	@Test
	public void addAuthor_AssignsId()
	{
		//Arrange
		Author author = new Author("Lewis", "Carroll", "British");
		
		//Act
		Author addedAuthor = repository.addAuthor(author);
		
		//Assert
		assertEquals(1, addedAuthor.getAuthorId());
		assertTrue(author.checkEquality(addedAuthor));
	}
	
	//checks if the id counter increases correctly
	//when adding multiple authors
	@Test
	public void addMultipleAuthors_AssignsUniqueIds()
	{
		//Arrange
		Author author1 = new Author("Lewis", "Carroll", "British");
		Author author2 = new Author("Emily", "Bronte", "British");
		
		//Act
		Author addedAuthor1 = repository.addAuthor(author1);
		Author addedAuthor2 = repository.addAuthor(author2);
		
		//Assert
		assertEquals(1, addedAuthor1.getAuthorId());
		assertTrue(author1.checkEquality(addedAuthor1));
		
		assertEquals(2, addedAuthor2.getAuthorId());
		assertTrue(author2.checkEquality(addedAuthor2));
	}
	
	//--------------------------FIND AN AUTHOR TESTS
	
	//check if an author was returned and
	//the returned author is correct
	@Test
	public void findAuthorById_WhenAuthorExists()
	{
		//Arrange
		Author author = new Author("Lewis", "Carroll", "British");
		repository.addAuthor(author);
		
		//Act
		Optional<Author> result = repository.findAuthorById(1);
		
		//Assert
		assertTrue(result.isPresent());
		assertEquals(1, result.get().getAuthorId());
		assertTrue(author.checkEquality(result.get()));
	}
	
	//checks if there is no author returned 
	//when id doesn't exist
	@Test
	public void findAuthorById_WhenAuthorDoesNotExist()
	{
		//Act
		Optional<Author> result = repository.findAuthorById(1);
		
		//Assert
		assertTrue(result.isEmpty());
	}
	
	//--------------------------GET ALL AUTHORS TESTS
	
	//checks if it returns an empty list when there are no authors
	@Test
	public void getAllAuthors_WhenRepositoryIsEmpty()
	{
		//Act
		List<Author> authors = repository.getAllAuthors();
		
		//Assert
		assertTrue(authors.isEmpty());
	}
	
	//checks if the list of authors returned is correct
	@Test
	public void getAllAuthors_WhenAuthorsExist()
	{
		//Arrange
		Author author1 = new Author("Lewis", "Carroll", "British");
		Author author2 = new Author("Emily", "Bronte", "British");

		repository.addAuthor(author1);
		repository.addAuthor(author2);
		
		//Act
		List<Author> authors = repository.getAllAuthors();
		
		//Assert
		assertEquals(2, authors.size());
		assertTrue(authors.stream().anyMatch(a -> a.checkEquality(author1)));
		assertTrue(authors.stream().anyMatch(a -> a.checkEquality(author2)));
	}
	
	//--------------------------UPDATE AN AUTHOR TESTS
	
	//check if the author was updated successfully
	//when the author exists
	@Test
	public void updateAuthor_WhenAuthorExists()
	{
		//Arrange
		Author author = new Author("Lewis", "Carroll", "British");
		Author updatedAuthor = new Author("Emily", "Bronte", "British");
		
		Author addedAuthor = repository.addAuthor(author);
		int authorId = addedAuthor.getAuthorId();
		
		//Act + Assert
		boolean updated = repository.updateAuthor(authorId, updatedAuthor);
		assertTrue(updated);
		Optional<Author> result = repository.findAuthorById(authorId);
		assertTrue(result.isPresent());
		assertEquals(authorId, 
				result.get().getAuthorId());
		assertTrue(updatedAuthor.checkEquality(result.get()));
	}
	
	//check if it returns false if the id 
	//of the author to be updated doesn't exist
	@Test
	public void updateAuthor_WhenAuthorDoesNotExist()
	{
		//Arrange
		Author updatedAuthor = new Author("Emily", "Bronte", "British");
		
		//Act + Assert
		assertFalse(repository.updateAuthor(1, updatedAuthor));
	}
	
	
	//--------------------------DELETE AN AUTHOR TESTS
	
	//check if it returns true and deletes the author
	// when deleting an existing author
	@Test 
	public void deleteAuthor_WhenAuthorExists()
	{
		//Arrange
		Author author = new Author("Lewis", "Carroll", "British");		
		Author addedAuthor = repository.addAuthor(author);
		int authorId = addedAuthor.getAuthorId();
		
		//Act + Assert
		assertTrue(repository.deleteAuthor(authorId));
		Optional<Author> result = repository.findAuthorById(addedAuthor.getAuthorId());
		assertTrue(result.isEmpty());
	}
	
	//check if the id of a new inserted author
	//is unique
	@Test
	public void doNotReuseAnId_WhenDeleting()
	{
		//Arrange
	    Author author1 = new Author("Lewis", "Carroll", "British");
	    Author author2 = new Author("Emily", "Bronte", "British");
		
	    Author addedAuthor1 = repository.addAuthor(author1);
		int authorIdBeforeDelete = addedAuthor1.getAuthorId();
		
		//Act + Assert
		repository.deleteAuthor(authorIdBeforeDelete);
		Author addedAuthor2 = repository.addAuthor(author2);
		int authorIdAfterDelete = addedAuthor2.getAuthorId();
		
		assertEquals(1, authorIdBeforeDelete);
		assertEquals(2, authorIdAfterDelete);
	}
	
	//check if it returns false when deleting
	//a non-existing author
	@Test 
	public void deleteAuthor_WhenAuthorDoesNotExist()
	{	
		//Act + Assert
		assertFalse(repository.deleteAuthor(1));
	}
	
	//--------------------------DUPLICATE AUTHOR TESTS -> ADD OPERATION
	
	@Test
	public void existDuplicatesForAdd_WhenNoAuthors()
	{
		//Arrange
		Author author = new Author("Lewis", "Carroll", "British");
		author.setAuthorId(1);
	    
		//Act
		boolean result = repository.existsDuplicate(author);
		
		//Assert
		assertFalse(result);
	}
	
	@Test
	public void existDuplicatesForAdd_WhenAuthorExists()
	{
		//Arrange
	    Author author1 = new Author("Lewis", "Carroll", "British");
	    Author author2 = new Author("Emily", "Bronte", "British");
	    author1.setAuthorId(1);
	    author2.setAuthorId(2);
	    
	    repository.addAuthor(author1);
	    repository.addAuthor(author2);
	    
	    Author addedAuthor = new Author("Lewis", "Carroll", "British");
	    
	    //Act
	    boolean result = repository.existsDuplicate(addedAuthor);
	    
	    //Assert
	    assertTrue(result);
	}
	
	@Test
	public void existDuplicatesForAdd_WhenAuthorDoesNotExists()
	{
		//Arrange
	    Author author1 = new Author("Lewis", "Carroll", "British");
	    Author author2 = new Author("Emily", "Bronte", "British");
	    author1.setAuthorId(1);
	    author2.setAuthorId(2);
	    
	    repository.addAuthor(author1);
	    repository.addAuthor(author2);
	    
	    Author addedAuthor = new Author("J. K.", "Rowling", "British");
	    
	    //Act
	    boolean result = repository.existsDuplicate(addedAuthor);
	    
	    //Assert
	    assertFalse(result);
	}
	
	//--------------------------DUPLICATE AUTHOR TESTS -> UPDATE OPERATION
	
	@Test
	public void existDuplicatesForUpdate_WhenMatchingAuthorIdIsExcludedId()
	{
		//Arrange
		int id = 1;
	    Author author1 = new Author("Lewis", "Carroll", "British");
	    Author author2 = new Author("Emily", "Bronte", "British");
	    author1.setAuthorId(id);
	    author2.setAuthorId(2);
	    
	    repository.addAuthor(author1);
	    repository.addAuthor(author2);
	    
	    Author updatedAuthor = new Author("Lewis", "Carroll", "British");
	    updatedAuthor.setAuthorId(id);
	    
	    //Act
	    boolean result = repository.existsDuplicate(updatedAuthor, id);
	    
	    //Assert
	    assertFalse(result);
	}
	
	@Test
	public void existDuplicatesForUpdate_WhenMatchingAuthorExists()
	{
		//Arrange
		int id = 1;
		int notId = 2;
	    Author author1 = new Author("Lewis", "Carroll", "British");
	    Author author2 = new Author("Emily", "Bronte", "British");
	    author1.setAuthorId(id);
	    author2.setAuthorId(notId);
	    
	    repository.addAuthor(author1);
	    repository.addAuthor(author2);
	    
	    Author updatedAuthor = new Author("Emily", "Bronte", "British");
	    updatedAuthor.setAuthorId(id);
	    
	    //Act
	    boolean result = repository.existsDuplicate(updatedAuthor, id);
	    
	    //Assert
	    assertTrue(result);
	}
	
	@Test
	public void existDuplicatesForUpdate_WhenMatchingAuthorDoesNotExist()
	{
		//Arrange
		int id = 1;
		int notId = 2;
	    Author author1 = new Author("Lewis", "Carroll", "British");
	    Author author2 = new Author("Emily", "Bronte", "British");
	    author1.setAuthorId(id);
	    author2.setAuthorId(notId);
	    
	    repository.addAuthor(author1);
	    repository.addAuthor(author2);
	    
	    Author updatedAuthor = new Author("J.K.", "Rowling", "British");
	    updatedAuthor.setAuthorId(id);
	    
	    //Act
	    boolean result = repository.existsDuplicate(updatedAuthor, id);
	    
	    //Assert
	    assertFalse(result);
	}
}
