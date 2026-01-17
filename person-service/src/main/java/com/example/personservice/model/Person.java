package com.example.personservice.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Entity
@Data // Аннотация Lombok (генерирует геттеры и сеттеры)
@Table(name = "persons") // Название таблицы в MS SQL
public class Person {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Column(name = "death_date")
    private LocalDate deathDate;

    // Сюда записывается: "ACTOR", "WRITER" или "DIRECTOR"
    private String role;
}