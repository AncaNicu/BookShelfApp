package com.bookshelf;

import com.bookshelf.ui.console.Menu;
import com.bookshelf.ui.console.StorageMenu;

import java.util.Scanner;

public class BookShelfApplication 
{	
    public static void main(String[] args)
    {
    	try(Scanner scanner = new Scanner(System.in))
    	{
        	Menu storageMenu = new StorageMenu(scanner);
        	
        	storageMenu.start();
    	}
    }
}
