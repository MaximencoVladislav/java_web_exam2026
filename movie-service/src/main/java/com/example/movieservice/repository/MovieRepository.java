package com.example.movieservice.repository;

import com.example.movieservice.model.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface MovieRepository extends JpaRepository<Movie, Long> {

    // Поиск по жанру и году
    List<Movie> findByGenreAndReleaseYear(String genre, Integer releaseYear);

    // Поиск всех фильмов, где в списке personIds содержится конкретный ID
    @Query(value = "SELECT * FROM movies m JOIN movie_persons mp ON m.id = mp.movie_id WHERE mp.person_id = :personId", nativeQuery = true)
    List<Movie> findAllByPersonId(@Param("personId") Long personId);
}