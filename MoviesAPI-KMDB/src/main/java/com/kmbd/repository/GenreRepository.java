package com.kmbd.repository;

import com.kmbd.entity.Genre;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GenreRepository extends JpaRepository<Genre, Long> {
    
    List<Genre> findByMoviesId(Long movieId);
}
