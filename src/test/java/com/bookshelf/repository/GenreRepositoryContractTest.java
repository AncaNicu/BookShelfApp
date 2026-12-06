package com.bookshelf.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.bookshelf.model.Genre;
import com.bookshelf.repository.interfaces.IGenreRepository;

public abstract class GenreRepositoryContractTest 
{
	protected IGenreRepository repository;
	
	//--------------------------ADD GENRE TESTS
	@Test
	public void addGenre_AssignsId()
	{
		//Arrange
		Genre genre = new Genre("Thriller");
		
		//Act
		Genre addedGenre = repository.addGenre(genre);
		int addedGenreId = addedGenre.getGenreId();
		
		//Assert
		assertEquals(addedGenreId, genre.getGenreId());
		assertTrue(genre.checkEquality(addedGenre));
		assertTrue(addedGenreId > 0);
	}
	
	@Test
	public void addMultipleGenres_AssignsUniqueIds()
	{
		//Arrange
		Genre g1 = new Genre("Crime");
		Genre g2 = new Genre("Thriller");
		
		//Act
		Genre addedG1 = repository.addGenre(g1);
		int addedG1Id = addedG1.getGenreId();
		
		Genre addedG2 = repository.addGenre(g2);
		int addedG2Id = addedG2.getGenreId();
		
		//Assert
		assertTrue(g1.checkEquality(addedG1));
		assertTrue(g2.checkEquality(addedG2));
		
		assertTrue(addedG1Id > 0);
		assertTrue(addedG2Id > 0);
		assertTrue(addedG1Id != addedG2Id);
	}
	
	//--------------------------FIND A GENRE TESTS
	@Test
	public void findGenreById_WhenGenreExists()
	{
		//Arrange
		Genre g = new Genre("Thriller");
		int genreId = repository.addGenre(g).getGenreId();
		
		//Act
		Optional<Genre> result = repository.findGenreById(genreId);
		
		//Assert
		assertTrue(result.isPresent());
		assertEquals(genreId, result.get().getGenreId());
		assertTrue(g.checkEquality(result.get()));
	}
	
	@Test
	public void findGenreById_WhenGenreDoesNotExist()
	{
		//Act
		Optional<Genre> result = repository.findGenreById(1);
		
		//Assert
		assertTrue(result.isEmpty());
	}
	
	//--------------------------GET ALL GENRES TESTS
	@Test
	public void getAllGenres_WhenRepositoryIsEmpty()
	{
		//Act
		List<Genre> genres = repository.getAllGenres();
		
		//Assert
		assertTrue(genres.isEmpty());
	}
	
	@Test
	public void getAllGenres_WhenGenresExist()
	{
		//Arrange
		Genre g1 = new Genre("Crime");
		Genre g2 = new Genre("Thriller");
		
		repository.addGenre(g1);
		repository.addGenre(g2);
		
		//Act
		List<Genre> genres = repository.getAllGenres();
		
		//Assert
		assertEquals(2, genres.size());
		assertTrue(genres.stream().anyMatch(g -> g.checkEquality(g1)));
		assertTrue(genres.stream().anyMatch(g -> g.checkEquality(g2)));
	}
	
	//--------------------------UPDATE A GENRE TESTS
	@Test
	public void updateGenre_WhenGenreExists()
	{
		//Arrange
		Genre g = new Genre("Crime");
		Genre updatedG = new Genre("Thriller");

		Genre addedG = repository.addGenre(g);
		int gId = addedG.getGenreId();
		
		//Act + Assert
		boolean updated = repository.updateGenre(gId, updatedG);
		assertTrue(updated);
		Optional<Genre> result = repository.findGenreById(gId);
		assertTrue(result.isPresent());
		assertEquals(gId, result.get().getGenreId());
		assertTrue(updatedG.checkEquality(result.get()));
	}
	
	@Test
	public void updateGenre_WhenGenreDoesNotExist()
	{
		//Arrange
		Genre updatedG = new Genre("Crime");
		
		//Act + Assert
		assertFalse(repository.updateGenre(1, updatedG));
	}
	
	//--------------------------DELETE A GENRE TESTS
	@Test 
	public void deleteGenre_WhenGenreExists()
	{
		//Arrange
		Genre g = new Genre("Thriller");
		Genre addedG = repository.addGenre(g);
		int gId = addedG.getGenreId();
		
		//Act + Assert
		assertTrue(repository.deleteGenre(gId));
		Optional<Genre> result = repository.findGenreById(gId);
		assertTrue(result.isEmpty());
	}
	
	@Test
	public void doNotReuseAnId_WhenDeleting()
	{
		//Arrange
		Genre g1 = new Genre("Crime");
		Genre g2 = new Genre("Thriller");
		
		Genre addedG1 = repository.addGenre(g1);
		int gIdBeforeDelete = addedG1.getGenreId();
		
		//Act + Assert
		repository.deleteGenre(gIdBeforeDelete);
		Genre addedG2 = repository.addGenre(g2);
		int gIdAfterDelete = addedG2.getGenreId();
		
		assertTrue(gIdBeforeDelete != gIdAfterDelete);
	}
	
	@Test 
	public void deleteGenre_WhenGenreDoesNotExist()
	{	
		//Act + Assert
		assertFalse(repository.deleteGenre(1));
	}
	
	//--------------------------DUPLICATE GENRE TESTS -> ADD OPERATION
	
	@Test 
	public void existDuplicatesForAdd_WhenNoGenre()
	{
		//Arrange
		Genre g = new Genre("Thriller");
		
		//Act
		boolean result = repository.existsDuplicate(g);
		
		//Assert
		assertFalse(result);
	}
	
	@Test
	public void existDuplicatesForAdd_WhenGenreExists()
	{
		//Arrange
		Genre g1 = new Genre("Crime");
		Genre g2 = new Genre("Thriller");
		
		repository.addGenre(g1);
		repository.addGenre(g2);
		
		Genre addedGenre = new Genre("Crime");
		
		//Act
		boolean result = repository.existsDuplicate(addedGenre);
		
		//Assert
		assertTrue(result);
	}
	
	@Test
	public void existDuplicatesForAdd_WhenGenreDoesNotExist()
	{
		//Arrange
		Genre g1 = new Genre("Crime");
		Genre g2 = new Genre("Thriller");
		
		repository.addGenre(g1);
		repository.addGenre(g2);
		
		Genre addedGenre = new Genre("Fantasy");
		
		//Act
		boolean result = repository.existsDuplicate(addedGenre);
		
		//Assert
		assertFalse(result);
	}
	
	//--------------------------DUPLICATE GENRE TESTS -> UPDATE OPERATION
	
	@Test
	public void existDuplicatesForUpdate_WhenMatchingGenreIdIsExcludedId()
	{
		//Arrange
		Genre g1 = new Genre("Crime");
		Genre g2 = new Genre("Thriller");
		
		int addedG1Id = repository.addGenre(g1).getGenreId();
		repository.addGenre(g2);
		
		Genre updatedGenre = new Genre("Crime");
		updatedGenre.setGenreId(addedG1Id);
		
		//Act
		boolean result = repository.existsDuplicate(updatedGenre, addedG1Id);
		
		//Assert
		assertFalse(result);
	}
	
	@Test
	public void existDuplicatesForUpdate_WhenMatchingGenreExists()
	{
		//Arrange
		Genre g1 = new Genre("Crime");
		Genre g2 = new Genre("Thriller");
		
		int addedG1Id = repository.addGenre(g1).getGenreId();
		repository.addGenre(g2).getGenreId();
		
		Genre updatedGenre = new Genre("Thriller");
		updatedGenre.setGenreId(addedG1Id);
		
		//Act
		boolean result = repository.existsDuplicate(updatedGenre, addedG1Id);
		
		//Assert
		assertTrue(result);
	}
	
	@Test
	public void existDuplicatesForUpdate_WhenMatchingGenreDoesNotExist()
	{
		//Arrange
		Genre g1 = new Genre("Crime");
		Genre g2 = new Genre("Thriller");
		
		int addedG1Id = repository.addGenre(g1).getGenreId();
		repository.addGenre(g2);
		
		Genre updatedGenre = new Genre("Fantasy");
		updatedGenre.setGenreId(addedG1Id);
		
		//Act
		boolean result = repository.existsDuplicate(updatedGenre, addedG1Id);
		
		//Assert
		assertFalse(result);
	}
}
