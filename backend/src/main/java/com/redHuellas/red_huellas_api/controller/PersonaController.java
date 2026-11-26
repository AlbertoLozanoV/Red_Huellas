
package com.redHuellas.red_huellas_api.controller;

import com.redHuellas.red_huellas_api.entity.Persona;
import com.redHuellas.red_huellas_api.repository.PersonaRepository;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/personas")
@CrossOrigin(origins = "https://reddehuellas.serveousercontent.com")
public class PersonaController {

    private final PersonaRepository personaRepository;

    public PersonaController(PersonaRepository personaRepository) {
        this.personaRepository = personaRepository;
    }

    @GetMapping
    public List<Persona> obtenerPersonas() {
        return personaRepository.findAll();
    }
}
