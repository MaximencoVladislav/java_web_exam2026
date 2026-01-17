package com.example.movieservice.dto;

import lombok.Data;

@Data
public class PersonDTO {
    private Long id;
    private String name;
    private String role; // Будет принимать значения: Actor, Director, Writer, Company
}