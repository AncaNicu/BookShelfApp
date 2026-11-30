package com.bookshelf.ui.console;

import java.util.Scanner;

import com.bookshelf.service.classes.AuthorService;
import com.bookshelf.service.classes.BookService;
import com.bookshelf.service.classes.GenreService;
import com.bookshelf.service.interfaces.IAuthorService;
import com.bookshelf.service.interfaces.IBookService;
import com.bookshelf.service.interfaces.IGenreService;
import com.bookshelf.unitofwork.classes.InMemoryUnitOfWorkFactory;
import com.bookshelf.unitofwork.classes.JdbcUnitOfWorkFactory;
import com.bookshelf.unitofwork.interfaces.IUnitOfWorkFactory;

public class StorageMenu extends Menu
{
	private static final int EXIT_OPTION = 0;
	private static final int IN_MEMORY_OPTION = 1;
	private static final int JDBC_OPTION = 2;
	
	public StorageMenu(Scanner scanner)
	{
		super(scanner);
	}

	@Override
	public void start() 
	{
		int option = -1;
		
		final IUnitOfWorkFactory inMemoryFactory = new InMemoryUnitOfWorkFactory();
		final IUnitOfWorkFactory jdbcFactory = new JdbcUnitOfWorkFactory();
		IUnitOfWorkFactory factory = null;
		
		IAuthorService authorService;
		IBookService bookService;
		IGenreService genreService;
		
		Menu mainMenu;
		
		while(option != EXIT_OPTION)
		{
			displayMenu();
			
			option = handleIntInput();
			
			switch(option)
			{
			case EXIT_OPTION:
				break;
			case IN_MEMORY_OPTION:
				System.out.println("You chose in memory storage.");
				factory = inMemoryFactory;
				break;
			case JDBC_OPTION:
				System.out.println("You chose jdbc storage.");
				factory = jdbcFactory;
				break;
			default:
				System.out.println("Please enter a valid option.");
				break;
			}
			
			if(option == IN_MEMORY_OPTION || option == JDBC_OPTION)
			{
				authorService = new AuthorService(factory);
				bookService = new BookService(factory);
				genreService = new GenreService(factory);
				
				mainMenu = new MainMenu(authorService, bookService, 
						genreService, scanner);
				
				mainMenu.start();
			}
		}
	}

	@Override
	protected void displayMenu() 
	{
		System.out.println("CHOOSE AN OPTION:\n");
		
		System.out.println("\t1. In memory operations");
		System.out.println("\t2. Jdbc operations");
		System.out.println("\t0. Exit");
		System.out.print("Option: ");
	}

}
