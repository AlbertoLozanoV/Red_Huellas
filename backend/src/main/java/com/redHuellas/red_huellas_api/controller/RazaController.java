
package com.redHuellas.red_huellas_api.controller;

import com.redHuellas.red_huellas_api.entity.Raza;
import com.redHuellas.red_huellas_api.repository.RazaRepository;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/razas")
@CrossOrigin(origins = "https://reddehuellas.serveousercontent.com")
public class RazaController {

    private final RazaRepository razaRepository;

    public RazaController(RazaRepository razaRepository) {
        this.razaRepository = razaRepository;
    }

    @GetMapping
    public List<Raza> obtenerRazas() {
        return razaRepository.findAll();
    }

    @GetMapping("/{id}")
    public Raza obtenerRazaPorId(@PathVariable Integer id) {
        return razaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Raza no encontrada"
                ));
    }

    @GetMapping("/especie/{idEspecie}")
    public List<Raza> obtenerRazasPorEspecie(
            @PathVariable Integer idEspecie) {

        return razaRepository.findByIdEspecie(idEspecie);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Raza crearRaza(@RequestBody Raza raza) {
        raza.setIdRaza(null);
        return razaRepository.save(raza);
    }

    @PutMapping("/{id}")
    public Raza actualizarRaza(
            @PathVariable Integer id,
            @RequestBody Raza datos) {

        Raza raza = razaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Raza no encontrada"
                ));

        raza.setIdEspecie(datos.getIdEspecie());
        raza.setNombre(datos.getNombre());

        return razaRepository.save(raza);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarRaza(@PathVariable Integer id) {

        if (!razaRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Raza no encontrada"
            );
        }

        razaRepository.deleteById(id);
    }
}
