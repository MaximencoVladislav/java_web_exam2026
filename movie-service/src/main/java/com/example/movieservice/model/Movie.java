package com.example.movieservice.model;

import jakarta.persistence.*;
import lombok.Data;
import java.util.List;

@Entity
@Table(name = "movies")
@Data // Аннотация Lombok для геттеров и сеттеров
public class Movie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    private String genre;

    private Integer releaseYear;

    private String description;

    // Здесь мы храним только ID людей из person-service
    @ElementCollection
    @CollectionTable(name = "movie_persons", joinColumns = @JoinColumn(name = "movie_id"))
    @Column(name = "person_id")
    private List<Long> personIds;
}