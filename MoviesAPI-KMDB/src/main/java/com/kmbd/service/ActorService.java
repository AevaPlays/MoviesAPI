package com.kmbd.service;

import com.kmbd.entity.Actor;
import com.kmbd.entity.Movie;
import com.kmbd.exception.InvalidDeleteParameterException;
import com.kmbd.exception.InvalidPatchParameterException;
import com.kmbd.exception.ResourceNotFoundException;
import com.kmbd.repository.ActorRepository;
import com.kmbd.repository.MovieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;


@Service
public class ActorService {

    private final ActorRepository actorRepository;

    // Constructor-based dependency injection
    @Autowired
    public ActorService(ActorRepository actorRepository) {
        this.actorRepository = actorRepository;
    }
    @Autowired
    private MovieRepository movieRepository;

//-----------------------------------------POST
    // POST: Create a new Actor
public Actor createActor(Actor actor) {
    if (actor.getMovies() != null) {
        List<Movie> validMovies = new ArrayList<>();
        for (Movie movie : actor.getMovies()) {
            Movie validMovie = movieRepository.findById(movie.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id: " + movie.getId()));
            validMovies.add(validMovie);

            // Synchronize the relationship on the owning side (Movie)
            validMovie.getActors().add(actor);
        }
        actor.setMovies(validMovies);  // Set validated movies
    }
    return actorRepository.save(actor);  // Save the actor with updated movies
}
 
    public List<Actor> createActors(List<Actor> actors) {
        return actorRepository.saveAll(actors);
    }    
//-----------------------------------------GET
    // GET: Get all Actors
public Page<Actor> getAllActors(int page, int size) {
    Pageable pageable = PageRequest.of(page, size);
    return actorRepository.findAll(pageable);
}

    // GET by ID: Get a specific Actor by ID
    public Optional<Actor> getActorById(Long id) {
        return actorRepository.findById(id);
    }
    public List<Actor> findByIds(List<Long> ids) {
        return actorRepository.findAllById(ids);
    }

    public Page<Actor> searchActorsByName(String name, int page, int size) {
        return actorRepository.findByNameContainingIgnoreCase(name, PageRequest.of(page, size));
    }

//-----------------------------------------PATCH
    // PATCH: Update an existing Actor
    public Actor updateActor(Long id, Actor actorDetails) {
        Actor actor = actorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Actor with id " + id + " not found."));

                if (actorDetails.getName() != null) {
                    if (actorDetails.getName().trim().isEmpty()) {
                        throw new InvalidPatchParameterException("Actor name cannot be blank."); 
                    }
                    actor.setName(actorDetails.getName());
                }
                
                if (actorDetails.getBirthDate() != null) {
                    if (!isValidDate(actorDetails.getBirthDate())) {
                        throw new InvalidPatchParameterException("Birth date is not a valid date. Use the format yyyy-MM-dd.");
                    }
                    actor.setBirthDate(actorDetails.getBirthDate());
                }

            if (actorDetails.getMovies() != null) {

                // Clear current actor-movie relationships
                for (Movie movie : actor.getMovies()) {
                    movie.getActors().remove(actor);
                }
                actor.getMovies().clear();

                List<Movie> validMovies = new ArrayList<>();
                for (Movie movie : actorDetails.getMovies()) {
                    Movie validMovie = movieRepository.findById(movie.getId())
                            .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id: " + movie.getId()));
                    validMovies.add(validMovie);
        
                    // Synchronize the relationship on the owning side (Movie)
                    validMovie.getActors().add(actor);
                }
                actor.setMovies(validMovies);  // Set validated movies
            }

            return actorRepository.save(actor);

    }
//-----------------------------------------DELETE
    public void deleteActor(Long id, boolean force) {
        Actor actor = actorRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Actor with id " + id + " not found."));

        if (actor.getMovies().isEmpty() || force) {
            actorRepository.deleteById(id);
        } else {
            throw new InvalidDeleteParameterException("Cannot delete actor '" + actor.getName() + "' because it has " + actor.getMovies().size() + " associated movies.");
        }
    }

//-------HELPER METHODS

    private boolean isValidDate(String dateStr) {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            LocalDate.parse(dateStr, formatter);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }
}
