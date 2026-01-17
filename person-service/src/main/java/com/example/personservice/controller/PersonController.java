package com.example.personservice.controller;

import com.example.personservice.model.Person;
import com.example.personservice.repository.PersonRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/persons")
public class PersonController {

    @Autowired
    private PersonRepository repository;

    // 1. Эндпоинт для добавления нового человека
    @PostMapping
    public Person create(@RequestBody Person person) {
        return repository.save(person);
    }

    // 2. Эндпоинт для получения списка всех людей
    @GetMapping
    public List<Person> getAll() {
        return repository.findAll();
    }

    // 3. НОВЫЙ ЭНДПОИНТ: Получение одного человека по ID
    // Именно этот метод вызывает movie-service через Feign Client
    @GetMapping("/{id}")
    public Person getById(@PathVariable Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Человек с ID " + id + " не найден!"));
    }

    @GetMapping("/search")
    public List<Person> searchByName(@RequestParam String name) {
        // Поиск по части имени без учета регистра
        return repository.findAll().stream()
                .filter(p -> p.getName().toLowerCase().contains(name.toLowerCase()))
                .collect(Collectors.toList());
    }

    @DeleteMapping("/{id}")
    public void deletePerson(@PathVariable Long id) {
        repository.deleteById(id);
    }
}