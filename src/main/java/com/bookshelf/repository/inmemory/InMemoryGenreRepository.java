package com.bookshelf.repository.inmemory;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.bookshelf.model.Genre;
import com.bookshelf.repository.interfaces.IGenreRepository;

public class InMemoryGenreRepository implements IGenreRepository
{
	private final InMemoryDatabase database;
	
	public InMemoryGenreRepository()
	{
	    this(new InMemoryDatabase());
	}
	
	public InMemoryGenreRepository(InMemoryDatabase database)
	{
		this.database = Objects.requireNonNull(database, 
				"Database could not be null");
	}
	
	@Override
	public Genre addGenre(Genre genre) 
	{	
		genre.setGenreId(database.nextGenreId);
		database.genres.put(database.nextGenreId, genre);
		database.nextGenreId++;
		
		return genre;
	}
	
	@Override
	public Optional<Genre> findGenreById(int genreId) 
	{
		return Optional.ofNullable(database.genres.get(genreId));
	}

	@Override
	public List<Genre> getAllGenres() 
	{
		return new ArrayList<>(database.genres.values());
	}

	@Override
	public boolean updateGenre(int genreId, Genre updatedGenre) 
	{	
		if(!database.genres.containsKey(genreId))
		{
			return false;
		}
		
		updatedGenre.setGenreId(genreId);
		database.genres.put(genreId, updatedGenre);
		
		return true;
	}

	@Override
	public boolean deleteGenre(int genreId) 
	{
		return database.genres.remove(genreId) != null;
	}

	@Override
	public boolean existsDuplicate(Genre genre) 
	{
		for(Genre g : database.genres.values())
		{
			if(g.checkEquality(genre))
			{
				return true;
			}
		}
		
		return false;
	}

	@Override
	public boolean existsDuplicate(Genre genre, int excludedGenreId) 
	{
		for(Genre g : database.genres.values())
		{
			if(g.checkEquality(genre) && g.getGenreId() != excludedGenreId)
			{
				return true;
			}
		}
		
		return false;
	}

}
