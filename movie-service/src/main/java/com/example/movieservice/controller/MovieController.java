package com.example.movieservice.controller;

import com.example.movieservice.client.PersonClient;
import com.example.movieservice.dto.PersonDTO;
import com.example.movieservice.model.Movie;
import com.example.movieservice.repository.MovieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/movies")
public class MovieController {

    @Autowired private MovieRepository movieRepository;
    @Autowired private PersonClient personClient;

    // --- 1. Поиск: Жанр и Год ---
    @GetMapping("/search")
    public List<Movie> search(@RequestParam String genre, @RequestParam Integer year) {
        return movieRepository.findByGenreAndReleaseYear(genre, year);
    }

    // --- 2a. Поиск по ЛЮДЯМ (Актер, Режиссер, Сценарист) ---
    @GetMapping("/by-person")
    public List<Movie> getByPerson(@RequestParam String name, @RequestParam String role) {
        // Исключаем компании из этого поиска
        if ("Company".equalsIgnoreCase(role)) {
            throw new IllegalArgumentException("Use /by-company for companies");
        }
        return findMoviesByRole(name, role);
    }

    // --- 2b. Поиск по КОМПАНИЯМ ---
    @GetMapping("/by-company")
    public List<Movie> getByCompany(@RequestParam String name) {
        return findMoviesByRole(name, "Company");
    }

    // Вспомогательный метод для фильтрации
    private List<Movie> findMoviesByRole(String name, String role) {
        List<PersonDTO> results = personClient.getPersonsByName(name);
        return results.stream()
                .filter(p -> role.equalsIgnoreCase(p.getRole()))
                .flatMap(p -> movieRepository.findAllByPersonId(p.getId()).stream())
                .distinct()
                .collect(Collectors.toList());
    }

    // --- 3. Топ Актеров (N фильмов) ---
    @GetMapping("/prolific-actors")
    public List<Map<String, Object>> getProlificActors(@RequestParam int n) {
        return movieRepository.findAll().stream()
                .flatMap(m -> m.getPersonIds().stream().map(id -> Map.entry(id, m.getTitle())))
                .collect(Collectors.groupingBy(Map.Entry::getKey, Collectors.mapping(Map.Entry::getValue, Collectors.toList())))
                .entrySet().stream()
                .filter(e -> e.getValue().size() > n)
                .map(e -> {
                    PersonDTO p = personClient.getPersonById(e.getKey());
                    if (p != null && "Actor".equalsIgnoreCase(p.getRole())) {
                        return Map.of("actorName", p.getName(), "count", e.getValue().size(), "movies", e.getValue());
                    }
                    return null;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    // --- 4. Коллаборации (Актер + Режиссеры) ---
    @GetMapping("/collaborations/{actorId}")
    public Map<String, Object> getCollaborations(@PathVariable Long actorId) {
        PersonDTO actor = personClient.getPersonById(actorId);
        if (actor == null || !"Actor".equalsIgnoreCase(actor.getRole())) {
            return Map.of("error", "Person not found or not an actor");
        }

        List<Movie> movies = movieRepository.findAllByPersonId(actorId);
        Set<String> directors = movies.stream()
                .flatMap(m -> m.getPersonIds().stream())
                .filter(id -> !id.equals(actorId))
                .map(id -> personClient.getPersonById(id))
                .filter(p -> p != null && "Director".equalsIgnoreCase(p.getRole()))
                .map(PersonDTO::getName)
                .collect(Collectors.toSet());

        return Map.of("actorName", actor.getName(), "directorsWorkedWith", directors);
    }

    @DeleteMapping("/{id}")
    public void deleteMovie(@PathVariable Long id) {
        movieRepository.deleteById(id);
    }

    // Чтобы можно было СОЗДАВАТЬ фильмы (POST запрос)
    @PostMapping
    public Movie createMovie(@RequestBody Movie movie) {
        return movieRepository.save(movie);
    }

    // Чтобы можно было увидеть ВЕСЬ список фильмов (GET запрос)
    @GetMapping
    public List<Movie> getAllMovies() {
        return movieRepository.findAll();
    }

    @PutMapping("/{id}")
    public Movie updateMovie(@PathVariable Long id, @RequestBody Movie movieDetails) {
        return movieRepository.findById(id).map(movie -> {
            movie.setTitle(movieDetails.getTitle());
            movie.setGenre(movieDetails.getGenre());
            movie.setReleaseYear(movieDetails.getReleaseYear());
            movie.setDescription(movieDetails.getDescription());
            movie.setPersonIds(movieDetails.getPersonIds()); // Обновляем список ID
            return movieRepository.save(movie);
        }).orElseThrow(() -> new RuntimeException("Movie not found with id " + id));
    }

    // Поиск фильмов по любому ID (хоть актер, хоть компания)
    @GetMapping("/by-id/{personId}")
    public List<Movie> getByPersonId(@PathVariable Long personId) {
        return movieRepository.findAllByPersonId(personId);
    }
}