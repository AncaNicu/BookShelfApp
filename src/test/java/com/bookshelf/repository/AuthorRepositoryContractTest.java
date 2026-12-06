package com.bookshelf.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.bookshelf.model.Author;
import com.bookshelf.repository.interfaces.IAuthorRepository;

public abstract class AuthorRepositoryContractTest 
{
	protected IAuthorRepository repository;
	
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
		int addedAuthorID = addedAuthor.getAuthorId();
		
		//Assert
		assertTrue(addedAuthorID > 0);
		assertEquals(addedAuthorID, author.getAuthorId());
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
		int addedA1Id = addedAuthor1.getAuthorId();
		
		Author addedAuthor2 = repository.addAuthor(author2);
		int addedA2Id = addedAuthor2.getAuthorId();
		
		//Assert		
		assertTrue(author1.checkEquality(addedAuthor1));
		assertTrue(author2.checkEquality(addedAuthor2));
		
		assertTrue(addedA1Id > 0);
		assertTrue(addedA2Id > 0);
		assertTrue(addedA1Id != addedA2Id);
	}
	
	//--------------------------FIND AN AUTHOR TESTS
	
	//check if an author was returned and
	//the returned author is correct
	@Test
	public void findAuthorById_WhenAuthorExists()
	{
		//Arrange
		Author author = new Author("Lewis", "Carroll", "British");
		int authorId = repository.addAuthor(author).getAuthorId();
		
		//Act
		Optional<Author> result = repository.findAuthorById(authorId);
		
		//Assert
		assertTrue(result.isPresent());
		assertEquals(authorId, result.get().getAuthorId());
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
		
		assertTrue(authorIdBeforeDelete != authorIdAfterDelete);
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
	    Author author1 = new Author("Lewis", "Carroll", "British");
	    Author author2 = new Author("Emily", "Bronte", "British");
	    
	    int addedA1Id = repository.addAuthor(author1).getAuthorId();
	    repository.addAuthor(author2);
	    
	    Author updatedAuthor = new Author("Lewis", "Carroll", "British");
	    updatedAuthor.setAuthorId(addedA1Id);
	    
	    //Act
	    boolean result = repository.existsDuplicate(updatedAuthor, addedA1Id);
	    
	    //Assert
	    assertFalse(result);
	}
	
	@Test
	public void existDuplicatesForUpdate_WhenMatchingAuthorExists()
	{
		//Arrange
	    Author author1 = new Author("Lewis", "Carroll", "British");
	    Author author2 = new Author("Emily", "Bronte", "British");
	    
	    int addedA1Id = repository.addAuthor(author1).getAuthorId();
	    repository.addAuthor(author2);
	    
	    Author updatedAuthor = new Author("Emily", "Bronte", "British");
	    updatedAuthor.setAuthorId(addedA1Id);
	    
	    //Act
	    boolean result = repository.existsDuplicate(updatedAuthor, addedA1Id);
	    
	    //Assert
	    assertTrue(result);
	}
	
	@Test
	public void existDuplicatesForUpdate_WhenMatchingAuthorDoesNotExist()
	{
		//Arrange
	    Author author1 = new Author("Lewis", "Carroll", "British");
	    Author author2 = new Author("Emily", "Bronte", "British");
	    
	    int addedA1Id = repository.addAuthor(author1).getAuthorId();
	    repository.addAuthor(author2);
	    
	    Author updatedAuthor = new Author("J.K.", "Rowling", "British");
	    updatedAuthor.setAuthorId(addedA1Id);
	    
	    //Act
	    boolean result = repository.existsDuplicate(updatedAuthor, addedA1Id);
	    
	    //Assert
	    assertFalse(result);
	}
}
