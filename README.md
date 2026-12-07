\# BookShelfApp – Personal Library Management System



A Java console application for managing a personal book collection. The application allows users to manage books, authors and genres, track reading progress, and rate books.



The project was developed to practise Java application development, object-oriented programming, layered architecture, JDBC database access, transaction management and automated testing.



\## Features



\- \*\*Book management:\*\* Add, view, update and delete books.

\- \*\*Author management:\*\* Add, view, update and delete authors.

\- \*\*Genre management:\*\* Add, view, update and delete genres.

\- \*\*Reading progress:\*\* Track books using reading statuses: `TO\_READ`, `READING` and `COMPLETED`.

\- \*\*Book ratings:\*\* Assign optional ratings from 1 to 5.

\- \*\*Multiple storage options:\*\* Choose between in-memory storage and SQL Server persistence.

\- \*\*Database transactions:\*\* Manage related database operations through the Unit of Work pattern.



\## Technologies



\- \*\*Java 17\*\*

\- \*\*Maven\*\* – dependency and build management

\- \*\*JDBC\*\* – database connectivity

\- \*\*Microsoft SQL Server\*\* – relational database

\- \*\*JUnit 5\*\* – automated testing

\- \*\*Mockito\*\* – mocking dependencies in unit tests

\- \*\*Eclipse IDE\*\* – development environment

\- \*\*Git and GitHub\*\* – version control



\## Architecture



The application follows a layered architecture that separates the console interface, business logic and data access responsibilities.



The main application flow is:



```text

Console UI

&#x20;   |

&#x20;   v

Services

&#x20;   |

&#x20;   v

Unit of Work Factory

&#x20;   |

&#x20;   v

Unit of Work

&#x20;   |

&#x20;   v

Repository Interfaces

&#x20;   |

&#x20;   v

In-Memory / JDBC Repositories

&#x20;   |

&#x20;   v

In-Memory Database / SQL Server

```



\### Main layers



\- \*\*Console UI:\*\* Handles user interaction and menu navigation.

\- \*\*Service layer:\*\* Implements application business logic and validation.

\- \*\*Unit of Work:\*\* Coordinates repository operations and manages transaction boundaries.

\- \*\*Repository layer:\*\* Provides CRUD operations through repository interfaces, with separate in-memory and JDBC implementations.

\- \*\*Domain models:\*\* Represent the main application entities: `Book`, `Author` and `Genre`.



The same service layer works with both storage implementations. The selected storage mechanism is supplied through dependency injection using the Unit of Work factory.



\### Design patterns and concepts



\- Repository Pattern

\- Unit of Work Pattern

\- Dependency Injection

\- Interface-based programming

\- Separation of concerns

\- Object-oriented programming

\- Transaction management



\## Database



The application uses Microsoft SQL Server for persistent storage.



The database contains three main tables:



\- `Authors` – stores author information.

\- `Genres` – stores genre information.

\- `Books` – stores book information and references its author and genre through foreign keys.



The `Books` table also stores the reading status and an optional rating.



\### Database relationships



```text

Authors  1 -------- \* Books

Genres   1 -------- \* Books

```



Each book references one author and one genre. An author or genre can be associated with multiple books.



\## Configuration



Database connection settings are stored in external properties files and are not committed to the repository.



1\. Locate the `config` directory.

2\. Copy `db.properties.example` and name the copy `db.properties`.

3\. Open `db.properties` and configure the connection URL for your SQL Server instance.



Example:



```properties

db.url=jdbc:sqlserver://localhost;instanceName=SQLEXPRESS;databaseName=BookShelfDb;encrypt=true;trustServerCertificate=true;integratedSecurity=true

```



For tests, create a separate `BookShelfTestDb` database and configure `config/db-test.properties` using the same format, with the test database name.



\*\*Important:\*\* The actual `db.properties` and `db-test.properties` files are excluded from version control. Do not commit credentials or other sensitive configuration details.



\### Database setup



Before running the application:



1\. Install Microsoft SQL Server.

2\. Run database/schema.sql in SQL Server Management Studio to create the database and its tables. For integration testing, execute the same script with the database name changed to BookShelfTestDb.

3\. Configure the database connection in `config/db.properties`.



For running the JDBC integration tests, create a separate database named `BookShelfTestDb` with the same table structure and configure `config/db-test.properties`.



\## Running the application



\### Prerequisites



\- Java Development Kit (JDK) 17

\- Maven

\- Microsoft SQL Server (for JDBC storage)



\### Using Eclipse



1\. Clone the repository.

2\. Import the project into Eclipse as an existing Maven project.

3\. Configure the database connection if you want to use SQL Server storage.

4\. Locate `BookShelfApplication.java`.

5\. Run its `main` method as a Java application.

6\. Select the desired storage option from the console menu.



\### Using Maven



Build the project:



```bash

mvn clean package

```



Run the application from Eclipse using `BookShelfApplication.java`.



\## Running the tests



The project uses JUnit 5 and Mockito.



To execute the test suite:



```bash

mvn test

```



The tests cover:



\- Domain model validation and behaviour.

\- In-memory repository operations.

\- JDBC repository operations.

\- Service business logic.

\- In-memory Unit of Work behaviour.

\- JDBC transaction management and Unit of Work factory behaviour.



The JDBC integration tests require a separately configured test database. For Windows Authentication, the Microsoft JDBC driver's native authentication library must also be available to the JVM running the tests.



\## Project structure



The source code is organized into packages according to application responsibilities:



```text

src/

├── main/

│   ├── java/

│   │   └── com/bookshelf/

│   │       ├── database/

│   │       ├── exception/

│   │       ├── model/

│   │       ├── enums/

│   │       ├── repository/

│   │       │   ├── interfaces/

│   │       │   ├── inmemory/

│   │       │   └── jdbc/

│   │       ├── service/

│   │       │   ├── interfaces/

│   │       │   └── classes/

│   │       ├── unitofwork/

│   │       │   ├── interfaces/

│   │       │   └── classes/

│   │       └── ui/

│   └── resources/

└── test/

&#x20;   └── java/

&#x20;       └── com/bookshelf/

└── config/
└── database/

```



The project also contains:



\- `config/` – local database configuration files and an example configuration.

\- `pom.xml` – Maven project configuration and dependencies.

\- `.gitignore` – files and directories excluded from version control.



\## Possible future improvements



\- Add more advanced book searching, filtering and sorting options.

\- Introduce additional reporting and reading statistics.

\- Expand integration test coverage.

\- Improve the console user experience.



\## Author



\*\*Anca Nicu\*\*



GitHub: \[AncaNicu](https://github.com/AncaNicu)



