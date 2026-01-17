package com.example.movieservice.client;

import com.example.movieservice.dto.PersonDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "PERSON-SERVICE")
public interface PersonClient {
    @GetMapping("/api/persons/{id}")
    PersonDTO getPersonById(@PathVariable("id") Long id);

    @GetMapping("/api/persons/search")
    List<PersonDTO> getPersonsByName(@RequestParam("name") String name);
}