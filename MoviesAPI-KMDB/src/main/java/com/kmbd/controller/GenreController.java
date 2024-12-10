package com.kmbd.controller;

import com.kmbd.entity.Genre;
import com.kmbd.service.GenreService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Optional;

@RestController
@RequestMapping("/api/genres")
public class GenreController {

    @Autowired
    private final GenreService genreService;

    // Constructor injection of the GenreService
    public GenreController(GenreService genreService) {
        this.genreService = genreService;
    }
//-----------------------------------------POST
    // Endpoint to create a new Genre
    @PostMapping
    public ResponseEntity<?> createGenre(@Valid @RequestBody Genre genre) {
                // Handle the creation of a single movie
        Genre createdGenre = genreService.createGenre(genre);
        return new ResponseEntity<>(createdGenre, HttpStatus.CREATED);
    }
//-----------------------------------------GET
    // Endpoint to fetch all Genres
    @GetMapping
    public Page<Genre> getAllGenres(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") @Max(value = 100) int size) {
        return genreService.getAllGenres(page, size);
    }

    // Endpoint to fetch a Genre by its ID
    @GetMapping("/{id}")
    public ResponseEntity<Genre> getGenreById(@PathVariable Long id) {
        Optional<Genre> genre = genreService.getGenreById(id);
        
        // If genre is not found, return 404 Not Found
        return genre.map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }
//-----------------------------------------PATCH
    // Endpoint to partially update a Genre by ID
    @PatchMapping("/{id}")
    public ResponseEntity<Genre> updateGenre(@PathVariable Long id, @RequestBody Genre genreUpdates) {
        Genre updatedGenre =  genreService.updateGenre(id, genreUpdates);
        return ResponseEntity.ok(updatedGenre);
    }
//-----------------------------------------DELETE
    // Endpoint to delete a Genre by its ID
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteGenre(@PathVariable Long id, @RequestParam(defaultValue = "false") boolean force) {
        try {
            genreService.deleteGenre(id, force);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }


}