package com.kmbd.controller;

import com.kmbd.entity.Actor;
import com.kmbd.entity.Movie;
import com.kmbd.service.MovieService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import com.kmbd.service.ActorService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;


@RestController
@RequestMapping("/api/movies")
public class MovieController {



    private final MovieService movieService;

    public MovieController(MovieService movieService, ActorService actorService) {
        this.movieService = movieService;
        
    }
  
//-----------------------------------------POST

 @PostMapping
    public ResponseEntity<?> createMovie(@Valid @RequestBody Movie movie) {
        // Handle the creation of a single movie
        Movie createdMovie = movieService.createMovie(movie);
        return new ResponseEntity<>(createdMovie, HttpStatus.CREATED);
        
    }

//-----------------------------------------GET
    @GetMapping("/{movieId}/actors")
    public ResponseEntity<List<Actor>> getActorsByMovie(@PathVariable Long movieId) {
        List<Actor> actors = movieService.getActorsByMovie(movieId);
        return ResponseEntity.ok(actors);
    }

    // Get all movies (using GET)
    @GetMapping
    public Page<Movie> getAllMovies(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") @Max(value = 100) int size) {

        return movieService.getAllMovies(page, size);
    }

    // Get a movie by its ID (using GET)
    @GetMapping("/{id}")
    public ResponseEntity<Movie> getMovieById(@PathVariable Long id) {
        Movie movie = movieService.getMovieById(id);
        return movie != null ? new ResponseEntity<>(movie, HttpStatus.OK) : new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @GetMapping("/search")
    public Page<Movie> searchMovies(
        @RequestParam(required = false) String title,
        @RequestParam(required = false) Long genre,
        @RequestParam(required = false) Integer year,
        @RequestParam(required = false) Long actor,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") @Max(value = 100, message = "Size can not be greater than 100") int size) {

            if (title != null) {
                return movieService.searchMoviesByTitle(title, page, size);
            } else if (genre != null) {
                return movieService.getMoviesByGenreId(genre, page, size);
            } else if (year != null) {
                return movieService.getMoviesByReleaseYear(year, page, size);
            } else if (actor != null) {
                return movieService.getMoviesByActor(actor, page, size);
            }

            return Page.empty();
        }
    
//-----------------------------------------PATCH
    @PatchMapping("/{id}")
    public ResponseEntity<Movie> updateMovie(@PathVariable Long id, @RequestBody Movie movieDetails) {
        Movie updatedMovie =  movieService.updateMovie(id, movieDetails);
        return ResponseEntity.ok(updatedMovie);
    }

//-----------------------------------------DELETE
    
@DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMovie(@PathVariable Long id, @RequestParam(defaultValue = "false") boolean force) {
        movieService.deleteMovie(id, force);
        return ResponseEntity.noContent().build(); // 204 No Content
    }
}
