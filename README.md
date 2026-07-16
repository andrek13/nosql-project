# nosql-project

A multi-module Maven project demonstrating a data pipeline from a relational database (MySQL) to a NoSQL database (MongoDB), built with Java 21 and Spring.

## Modules

| Module | Description |
|---|---|
| `nosql-datasource` | Plain Java module with JDBC DAOs (`MysqlStudentDao`, `MysqlDownloadDao`) that read student and crawl data from MySQL using Spring JDBC. |
| `mongo-repository` | Spring Boot application that loads students from MySQL via `nosql-datasource`, migrates them into MongoDB (`StudentMongo` documents), and runs queries, projections, and aggregations (`StudentRepository`, `StatisticsService`, `IndexService`). |

## Prerequisites

- Java 21 (JDK)
- Maven 3.9+ (or the included Maven wrapper `./mvnw` in `mongo-repository`)
- Docker

## How to run

### 1. Start MongoDB with Docker

The application (`mongo-repository/src/main/resources/application.properties`) expects MongoDB on `localhost:27017` with user `admin`, password `secret`, and database `mydatabase`:

```bash
docker run -d \
  --name nosql-mongo \
  -p 27017:27017 \
  -e MONGO_INITDB_ROOT_USERNAME=admin \
  -e MONGO_INITDB_ROOT_PASSWORD=secret \
  -e MONGO_INITDB_DATABASE=mydatabase \
  mongo:7
```

Verify it is running:

```bash
docker exec -it nosql-mongo mongosh -u admin -p secret --authenticationDatabase admin
```

### 2. Start MySQL with Docker and load the data script

`nosql-datasource` (see `DaoFactory`) connects to a local MySQL server with database `ais-like`, user `ais-like-user`, and password `iceIceBaby`:

```bash
docker run -d \
  --name nosql-mysql \
  -p 3306:3306 \
  -e MYSQL_ROOT_PASSWORD=root \
  -e MYSQL_DATABASE=ais-like \
  -e MYSQL_USER=ais-like-user \
  -e MYSQL_PASSWORD=iceIceBaby \
  mysql:8
```

Wait a few seconds for the server to initialize, then load the SQL dump/script with the source data (tables `osoba`, `studium`, `studijnyprogram`, ...):

```bash
docker exec -i nosql-mysql mysql -u ais-like-user -piceIceBaby ais-like < ais-like.sql
```

> Replace `ais-like.sql` with the path to your SQL script. If you also want to use the crawl DAOs (`MysqlDownloadDao`), create the `crawl` schema and load its data the same way:
>
> ```bash
> docker exec -i nosql-mysql mysql -u root -proot -e "CREATE DATABASE IF NOT EXISTS crawl; GRANT ALL ON crawl.* TO 'ais-like-user'@'%'; FLUSH PRIVILEGES;"
> docker exec -i nosql-mysql mysql -u ais-like-user -piceIceBaby crawl < crawl.sql
> ```

You can check that the data is loaded:

```bash
docker exec -it nosql-mysql mysql -u ais-like-user -piceIceBaby ais-like -e "SHOW TABLES;"
```

### 3. Build the project

Install the `nosql-datasource` module into your local Maven repository first, since `mongo-repository` depends on it:

```bash
mvn clean install
```

### 4. Run the application

From the `mongo-repository` directory:

```bash
cd mongo-repository
./mvnw spring-boot:run
```

On startup, the application will:

1. Read all students from the MySQL `ais-like` database.
2. Wipe and repopulate the `mydatabase` MongoDB database with `StudentMongo` documents.
3. Print the results of several example queries and aggregations (search by surname, projections, students per study program and year, statistics, indexes).

## Configuration

- **MongoDB connection** — `mongo-repository/src/main/resources/application.properties`:

  ```properties
  spring.mongodb.uri=mongodb://admin:secret@localhost:27017/mydatabase?authSource=admin
  ```

- **MySQL connection** — `nosql-datasource/src/main/java/nosql/aislike/DaoFactory.java` (`getJDBCTemplate2()` is used by default and points to `localhost`; `getJDBCTemplate()` points to a remote server).

Adjust these values if your Docker containers use different credentials or ports.

## Stopping and cleaning up

```bash
docker stop nosql-mongo nosql-mysql
docker rm nosql-mongo nosql-mysql
```

## Tech stack

- Java 21, Maven (multi-module)
- Spring Boot with Spring Data MongoDB (`mongo-repository`)
- Spring JDBC + MySQL Connector/J (`nosql-datasource`)
- Lombok, Jackson, SLF4J/Logback, JUnit 5
