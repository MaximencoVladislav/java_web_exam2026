package com.example.movieservice.dto;

import lombok.Data;
import java.util.List;

@Data
public class MovieResponseDTO {
    private Long id;
    private String title;
    private Integer releaseYear;
    private String description;
    private List<PersonDTO> actors; // Теперь Java знает, что тут люди
}