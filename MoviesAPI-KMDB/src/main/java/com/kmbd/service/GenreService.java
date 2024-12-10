package com.kmbd.service;


import com.kmbd.entity.Genre;
import com.kmbd.entity.Movie;
import com.kmbd.exception.InvalidDeleteParameterException;
import com.kmbd.exception.InvalidPatchParameterException;
import com.kmbd.exception.ResourceNotFoundException;
import com.kmbd.repository.GenreRepository;
import com.kmbd.repository.MovieRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class GenreService {

    @Autowired
    private GenreRepository genreRepository;

    @Autowired
    private MovieRepository movieRepository;

    // Constructor injection
    public GenreService(GenreRepository genreRepository) {
        this.genreRepository = genreRepository;
    }
//-----------------------------------------POST
    // Create a single Genre
        public Genre createGenre(Genre genre) {
        if (genre.getMovies() != null) {
            List<Movie> validMovies = new ArrayList<>();
            for (Movie movie : genre.getMovies()) {
                Movie validMovie = movieRepository.findById(movie.getId())
                        .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id: " + movie.getId()));
                validMovies.add(validMovie);

                // Synchronize the relationship on the owning side (Movie)
                validMovie.getGenres().add(genre);
            }
            genre.setMovies(validMovies);  // Set validated movies
        }
        return genreRepository.save(genre);  // Save the genre with updated movies
    }
 

    // Create multiple Genres
    public List<Genre> createGenres(List<Genre> genres) {
        return genreRepository.saveAll(genres);
    }
//-----------------------------------------GET
    // Get all Genres
    public Page<Genre> getAllGenres(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return genreRepository.findAll(pageable);
    }

    // Get a single Genre by ID
    public Optional<Genre> getGenreById(Long id) {
        return genreRepository.findById(id);
    }

    // Find Genres by a list of IDs
    public Set<Genre> findGenresByIds(List<Long> ids) {
        return new HashSet<>(genreRepository.findAllById(ids));
    }

//-----------------------------------------PATCH

    public Genre updateGenre(Long id, Genre genreDetails) {
        Genre genre = genreRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Genre with id " + id + " not found."));
        if (genreDetails.getName() != null) {
            if (genreDetails.getName().trim().isEmpty()) {
            throw new InvalidPatchParameterException("Genre name cannot be blank.");
        }
        genre.setName(genreDetails.getName());
    }

                if (genreDetails.getMovies() != null) {

                // Clear current genre-movie relationships
                for (Movie movie : genre.getMovies()) {
                    movie.getGenres().remove(genre);
                }
                genre.getMovies().clear();

                List<Movie> validMovies = new ArrayList<>();
                for (Movie movie : genreDetails.getMovies()) {
                    Movie validMovie = movieRepository.findById(movie.getId())
                            .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id: " + movie.getId()));
                    validMovies.add(validMovie);
        
                    // Synchronize the relationship on the owning side (Movie)
                    validMovie.getGenres().add(genre);
                }
                genre.setMovies(validMovies);  // Set validated movies
            }

        return genreRepository.save(genre);
    }
//-----------------------------------------DELETE
    // Delete a single Genre by ID
    public void deleteGenre(Long id, boolean force) {
        Genre genre = genreRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Genre not found with id: " + id));

        long associatedMoviesCount = genre.getMovies().size();
        String getGenre = genre.getName();

        if (!force && associatedMoviesCount > 0) {
            throw new InvalidDeleteParameterException("Cannot delete genre \"" + getGenre +"\" with " + associatedMoviesCount+ " associated movies. Use force=true to delete.");
        }
        if (associatedMoviesCount > 0) {
            for (Movie movie : genre.getMovies()) {
                movie.getGenres().remove(genre);
            }
        }
        genreRepository.deleteById(id);
    }
}