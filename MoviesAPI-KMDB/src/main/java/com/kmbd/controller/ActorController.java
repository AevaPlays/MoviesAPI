package com.kmbd.controller;

import com.kmbd.entity.Actor;
import com.kmbd.service.ActorService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Optional;

@RestController
@RequestMapping("/api/actors")
public class ActorController {

    private final ActorService actorService;

    public ActorController(ActorService actorService) {
        this.actorService = actorService;
    }
//-----------------------------------------POST
    // POST: Create a new Actor
    @PostMapping
    public ResponseEntity<?> createActor(@Valid @RequestBody Actor actor) {
                // Handle the creation of a single movie
        Actor createdGenre = actorService.createActor(actor);
        return new ResponseEntity<>(createdGenre, HttpStatus.CREATED);
    }
//-----------------------------------------GET

    // GET: Get all Actors
    @GetMapping
    public Page<Actor> getAllActors(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") @Max(value = 100) int size) {
    
        return actorService.getAllActors(page, size);
    }    

    // GET by ID: Get a specific Actor by ID
    @GetMapping("/{id}")
    public ResponseEntity<Actor> getActorById(@PathVariable Long id) {
        Optional<Actor> actor = actorService.getActorById(id);
        return actor.map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @GetMapping("/search")
    public Page<Actor> getActorsByName (@RequestParam String name,
                                        @RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "10") @Max(value = 100, message = "Size cannot be greater than 100.") int size) {
    
    return actorService.searchActorsByName(name, page, size);
}
//-----------------------------------------PATCH
    // PATCH: Update an existing Actor (partially)
    @PatchMapping("/{id}")
    public ResponseEntity<Actor> updateActor(@PathVariable Long id, @RequestBody Actor actorDetails) {
        Actor updatedActor =  actorService.updateActor(id, actorDetails);
        return ResponseEntity.ok(updatedActor);
    }
//-----------------------------------------DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Actor> deleteActor(@PathVariable Long id,
                                             @RequestParam(required = false, defaultValue = "false") boolean force) {
        actorService.deleteActor(id, force);
        return ResponseEntity.noContent().build();
    }

}
