package com.bookshelf.unitofwork.classes;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Objects;

import com.bookshelf.database.DatabaseConnection;
import com.bookshelf.exception.DataAccessException;
import com.bookshelf.unitofwork.interfaces.IUnitOfWork;
import com.bookshelf.unitofwork.interfaces.IUnitOfWorkFactory;

public class JdbcUnitOfWorkFactory implements IUnitOfWorkFactory 
{
	private final Path configPath;
	
	public JdbcUnitOfWorkFactory()
	{
		this.configPath = null;
	}
	
	public JdbcUnitOfWorkFactory(Path configPath)
	{
		this.configPath = Objects.requireNonNull(configPath);
	}

    // creates and returns a new Unit of Work
    @Override
    public IUnitOfWork create()
    {
        try
        {
            Connection connection;

            if(configPath == null)
            {
                connection = DatabaseConnection.getConnection();
            }
            else
            {
                connection = DatabaseConnection.getConnection(configPath);
            }

            return new JdbcUnitOfWork(connection);
        }
        catch(SQLException e)
        {
            throw new DataAccessException(
                    "Could not create the database transaction.", e);
        }
    }

}
