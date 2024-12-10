package com.kmbd.repository;

import com.kmbd.entity.Actor;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ActorRepository extends JpaRepository<Actor, Long> {

    List<Actor> findByNameIgnoreCaseContaining(String name);

    @Query(value = "SELECT a.* FROM actor a " +
                   "JOIN movie_actor ma ON a.id = ma.actor_id " +
                   "WHERE ma.movie_id = :movieId", nativeQuery = true)

    List<Actor> findActorsByMovieId(@Param("movieId") Long movieId);

    Page<Actor> findByNameContainingIgnoreCase(String name, Pageable pageable);

}
