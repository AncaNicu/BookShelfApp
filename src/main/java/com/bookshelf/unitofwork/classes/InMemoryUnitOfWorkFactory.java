package com.bookshelf.unitofwork.classes;

import com.bookshelf.repository.inmemory.InMemoryDatabase;
import com.bookshelf.unitofwork.interfaces.IUnitOfWork;
import com.bookshelf.unitofwork.interfaces.IUnitOfWorkFactory;

//manages the committed in memory database
public class InMemoryUnitOfWorkFactory implements IUnitOfWorkFactory 
{
	//the currently commited db
	private InMemoryDatabase database;
	
	public InMemoryUnitOfWorkFactory()
	{
		this.database = new InMemoryDatabase(); 
	}
	
	@Override
	public IUnitOfWork create() 
	{
		//creates a deep copy of the working database
		InMemoryDatabase workingDatabase = new InMemoryDatabase(database);
		
		//creates and returns a new unit of work
		//having the working database
		return new InMemoryUnitOfWork(this, workingDatabase);
	}

	//replaces the committed db with the working committed one
	void commit (InMemoryDatabase workingDatabase)
	{
		this.database = new InMemoryDatabase(workingDatabase);
	}
}
