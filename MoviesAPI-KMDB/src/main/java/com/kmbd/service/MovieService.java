package com.kmbd.service;

import com.kmbd.entity.Actor;
import com.kmbd.entity.Genre;
import com.kmbd.entity.Movie;
import com.kmbd.exception.InvalidPatchParameterException;
import com.kmbd.exception.InvalidDeleteParameterException;
import com.kmbd.exception.ResourceNotFoundException;
import com.kmbd.repository.ActorRepository;
import com.kmbd.repository.GenreRepository;
import com.kmbd.repository.MovieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;


@Service
public class MovieService {

    @Autowired
    private ActorRepository ActorRepository;
    @Autowired
    private GenreRepository GenreRepository;
    @Autowired
    private MovieRepository movieRepository;


    public List<Actor> getActorsByMovie(Long movieId) {
    return ActorRepository.findActorsByMovieId(movieId);
    }

    public List<Movie> createMovies(List<Movie> movies) {
        return movieRepository.saveAll(movies);
    }    
//-----------------------------------------POST

public Movie createMovie(Movie movie) {
    // Check if actors are provided, and if so, validate them
    if (movie.getActors() != null) {
        List<Actor> validActors = new ArrayList<>();
        for (Actor actor : movie.getActors()) {
            Actor validActor = ActorRepository.findById(actor.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Actor not found with id: " + actor.getId()));
            validActors.add(validActor);
        }
        movie.setActors(validActors);
    }

    // Check if genres are provided, and if so, validate them
    if (movie.getGenres() != null) {
        List<Genre> validGenres = new ArrayList<>();
        for (Genre genre : movie.getGenres()) {
            Genre validGenre = GenreRepository.findById(genre.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Genre not found with id: " + genre.getId()));
            validGenres.add(validGenre);
        }
        movie.setGenres(validGenres);
    }

    // Save the movie
    return movieRepository.save(movie);
}
//-----------------------------------------GET

    // Get all movies
    public Page<Movie> getAllMovies(int page, int size) {
        Pageable pageable = PageRequest.of(page, size); 
        return movieRepository.findAll(pageable);      
    }

    // Get a movie by its ID
    public Movie getMovieById(Long id) {
        Optional<Movie> movie = movieRepository.findById(id);
        return movie.orElse(null);
    }

    public Page<Movie> searchMoviesByTitle(String title, int page, int size) {
        Page<Movie> movie = movieRepository.findByTitleContainingIgnoreCase(title, PageRequest.of(page, size));
        return movie;
    }

    public Page<Movie> getMoviesByGenreId(Long genreId, int page, int size){

        boolean genreExists = GenreRepository.existsById(genreId);
        if (!genreExists) {
            throw new ResourceNotFoundException("Genre with ID " + genreId + " not found.");
        }

        Page<Movie> movies = movieRepository.findByGenres_Id(genreId, PageRequest.of(page, size));
        return movies;
    }

    public Page<Movie> getMoviesByReleaseYear(int releaseYear, int page, int size) {

        Page<Movie> movies = movieRepository.findByReleaseYear(releaseYear, PageRequest.of(page, size));
        return movies;
    }

    public Page<Movie> getMoviesByActor(Long actorId, int page, int size) {

        boolean actorExists = ActorRepository.existsById(actorId);
        if (!actorExists){
            throw new ResourceNotFoundException("Actor with ID " + actorId + " not found.");
        }

        Page<Movie> movies = movieRepository.findByActors_Id(actorId, PageRequest.of(page, size));
        return movies;
    }

//-----------------------------------------PATCH
    // Update an existing movie
    public Movie updateMovie(Long id, Movie movieDetails) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movie with id " + id + " not found."));
                if (movieDetails.getTitle() != null) {
                    if (movieDetails.getTitle().trim().isEmpty()) {
                        throw new InvalidPatchParameterException("Movie title cannot be blank."); 
                        //Needs custom exception type instead of InvalidPatchParameterException
                    }
                    movie.setTitle(movieDetails.getTitle());
                }
                
                if (movieDetails.getDuration() != null) {
                    if (movieDetails.getDuration() < 0) {
                        throw new InvalidPatchParameterException("Movie duration cannot be less than 0.");
                    }
                    movie.setDuration(movieDetails.getDuration());
                }
                
                if (movieDetails.getReleaseYear() != null) {
                    if (movieDetails.getReleaseYear() < 1888) {
                        throw new InvalidPatchParameterException("Release year cannot be earlier than 1888, the year of the first film.");
                    }
                    movie.setReleaseYear(movieDetails.getReleaseYear());
                }

        if (movieDetails.getActors() != null) {
            List<Actor> validActors = new ArrayList<>();
            for (Actor actor : movieDetails.getActors()) {
                Actor validActor = ActorRepository.findById(actor.getId())
                        .orElseThrow(() -> new ResourceNotFoundException("Actor not found with id: " + actor.getId()));
                validActors.add(validActor);
            }
            movie.setActors(validActors);
        }

        
    
        // Check if genres are provided, and if so, validate them
        if (movieDetails.getGenres() != null) {
            List<Genre> validGenres = new ArrayList<>();
            for (Genre genre : movieDetails.getGenres()) {
                Genre validGenre = GenreRepository.findById(genre.getId())
                        .orElseThrow(() -> new ResourceNotFoundException("Genre not found with id: " + genre.getId()));
                validGenres.add(validGenre);
            }
            movie.setGenres(validGenres);
        }


        return movieRepository.save(movie);
    }
//-----------------------------------------DELETE
    public void deleteMovie(Long id, boolean force){
        Movie movie = movieRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id: " + id));
        
        int associatedActorsCount = movie.getActors().size();
        int associatedGenresCount = movie.getActors().size();
        String movieTitle = movie.getTitle();

        if(!force && !movie.getActors().isEmpty()) {
            throw new InvalidDeleteParameterException("Cannot delete movie \""+ movieTitle +"\" with " + associatedActorsCount + " associated actors and " + associatedGenresCount + " genres. Use force=true to delete.");
        }
        if (associatedActorsCount > 0) {
            for (Actor actor : movie.getActors()) {
                actor.getMovies().remove(movie); // Remove this movie from each actor
            }
        }
        if (associatedGenresCount > 0) {
            for (Genre genre : movie.getGenres()) {
                genre.getMovies().remove(movie); // Remove this movie from each genre
            }
        }
        movie.getActors().clear();
        movie.getGenres().clear();
        movieRepository.delete(movie);
    } 
}
