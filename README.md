# Movies API

## Description

Movies API is a robust REST API for managing a movie database built using **Spring Boot** and **JPA**. This system is designed to digitize and streamline the management of movie data, allowing film societies to easily maintain and search their collections. It supports CRUD operations for entities like **Movies**, **Genres**, and **Actors**, as well as filtering and advanced querying capabilities.

This API enables users to:
- Create, retrieve, update, and delete Movies, Genres, and Actors
- Associate movies with multiple genres and actors
- Retrieve movies by genre, release year, or actor
- Provide error handling and validation for input data
- Use pagination for results

## Table of contents

1. [Features](#features)
2. [Installation](#installation)
3. [Postman](#postman)
4. [Usage](#usage)
5. [Endpoints](#endpoints)
6. [Error Handling](#error-handling)
7. [HTTP Status Codes](#http-status-codes)
8. [Bonus Features](#bonus)

## Features

- **CRUD Operations** for Movie, Genre, and Actor entities.
- **Many-to-Many** relationships between Movies, Genres, and Actors.
- **Filtering** capabilities for Movies by genre, release year, actor, etc.
- **Pagination** support for GET requests.
- **Search functionality** for movies by title (case-insensitive), etc.
- **Error Handling** with appropriate messages and status codes.
- **Global Exception Handling** with `@RestControllerAdvice`.
- **Force deletion** for entities with existing relationships (e.g., delete Genre/Actor with related Movies).

## Installation

### Prerequisites
- **JDK 21**
- **SQLite**
- **Maven**
- **Postman**

### Steps

1. Clone the repository:
   ```bash
   git clone https://gitea.kood.tech/amiraerte/kmdb.git

2. Install Maven and run the application:
    ```bash
    mvn clean install && mvn spring-boot:run

## Postman

### 1. Open Postman
### 2. Import the collection
- Launch Postman and go to the top left corner of your screen and click Import.
- Select Upload Files and choose the downloaded "Movie Database API.postman_collection" file from the project folder.

## Usage

The API is designed to manage movies, genres, and actors with the following functionalities:

- **Create** new Movies, Genres, and Actors
- **Read** movies, genres, and actors, including filtering by genre, actor, or release year
- **Update** existing Movies, Genres, and Actors
- **Delete** entities with the option for force deletion

## Endpoints

### Movies Requests

| Method | Endpoint                                 | Description                                                                        |
|--------|------------------------------------------|------------------------------------------------------------------------------------|
| GET    | `/api/movies`                            | Retrieve all movies (paginated).                                                  |
| GET    | `/api/movies/{id}`                       | Retrieve a specific movie by ID.                                                  |
| POST   | `/api/movies`                            | Add a new movie.                                                                  |
| PATCH  | `/api/movies/{id}`                       | Partially update an existing movie by ID.                                         |
| DELETE | `/api/movies/{id}`                       | Delete a specific movie by ID (`?force=true` to force delete movie with relations).|
| GET    | `/api/movies/{id}/actors`                | Retrieve all actors associated with a specific movie.                             |
| GET    | `/api/movies/search?year={releaseYear}`  | Retrieve all movies released in a specific year.                                  |
| GET    | `/api/movies/search?actor={actorId}`     | Retrieve all movies with a certain actor.                                         |
| GET    | `/api/movies/search?genre={genreId}`     | Retrieve all movies in a certain genre.                                           |
| GET    | `/api/movies/search?title={title}`       | Search all movies with a partial, case-insensitive title match.                   |

### Actors Requests

| Method | Endpoint                  | Description                                                                        |
|--------|---------------------------|------------------------------------------------------------------------------------|
| GET    | `/api/actors`             | Retrieve all actors, with optional pagination                                      |
| GET    | `/api/actors/{id}`        | Retrieve a specific actor by ID                                                    |
| POST   | `/api/actors`             | Add a new actor                                                                    |
| PATCH  | `/api/actors/{id}`        | Update specific fields of an existing actor by ID                                  |
| DELETE | `/api/actors/{id}`        | Delete a specific actor by ID (`?force=true` to force delete actor with relations) |
| GET    | `/api/actors/search?name={name}` | Search all actors with a partial case-insensitive name match                       |

### Genres Requests

| Method | Endpoint              | Description                                                                        |
|--------|-----------------------|------------------------------------------------------------------------------------|
| GET    | `/api/genres`         | Retrieve all genres, with optional pagination                                      |
| GET    | `/api/genres/{id}`    | Retrieve a specific genre by ID                                                    |
| POST   | `/api/genres`         | Add a new genre                                                                    |
| PATCH  | `/api/genres/{id}`    | Update specific fields of an existing genre by ID                                  |
| DELETE | `/api/genres/{id}`    | Delete a specific genre by ID (`?force=true` to force delete genre with relations) |

## Error Handling

The API includes robust error handling for various scenarios, ensuring meaningful responses and status codes are returned. Common errors such as invalid inputs, missing resources, and server issues are managed with appropriate HTTP status codes and error messages. All errors are caught globally to provide consistent responses across the API.

## HTTP status'

The API uses appropriate HTTP status codes for various responses:

```200 OK: Successful GET request
201 Created: Successful POST request
204 No Content: Successful DELETE or PATCH request
400 Bad Request: Invalid request data
404 Not Found: Resource not found
500 Internal Server Error: Server-related issues
```

## Bonus Features

- **Pagination**: Retrieve paginated movie results.

- **Basic Search**: Search movies by title with partial matching.

- **Case Insensitive Search**: Title search is case-insensitive.

- **Error Handling & Validation**: Proper validation for pagination and input parameters.