CREATE DATABASE BookShelfDb;
GO

USE BookShelfDb;
GO

CREATE TABLE Authors
(
    AuthorId INT IDENTITY(1,1) PRIMARY KEY,
    FirstName NVARCHAR(100) NOT NULL,
    LastName NVARCHAR(100) NOT NULL,
    Nationality NVARCHAR(100) NOT NULL
);

CREATE TABLE Genres
(
    GenreId INT IDENTITY(1,1) PRIMARY KEY,
    Name NVARCHAR(100) NOT NULL
);

CREATE TABLE Books
(
    BookId INT IDENTITY(1,1) PRIMARY KEY,
    Title NVARCHAR(250) NOT NULL,
    PublicationYear INT NOT NULL,
    TotalPages INT NOT NULL,
    Status NVARCHAR(20) NOT NULL,
    Rating INT NULL,
    AuthorId INT NOT NULL,
    GenreId INT NOT NULL,

    CONSTRAINT CK_Books_PublicationYear
        CHECK (PublicationYear > 0),

    CONSTRAINT CK_Books_TotalPages
        CHECK (TotalPages > 0),

    CONSTRAINT CK_Books_Status
        CHECK (Status IN ('TO_READ', 'READING', 'COMPLETED')),

    CONSTRAINT CK_Books_Rating
        CHECK (Rating IS NULL OR Rating BETWEEN 1 AND 5),

    CONSTRAINT FK_Books_Authors
        FOREIGN KEY (AuthorId) REFERENCES Authors(AuthorId),

    CONSTRAINT FK_Books_Genres
        FOREIGN KEY (GenreId) REFERENCES Genres(GenreId)
);
GO