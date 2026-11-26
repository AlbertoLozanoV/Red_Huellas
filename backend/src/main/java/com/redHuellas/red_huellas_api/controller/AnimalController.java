
package com.redHuellas.red_huellas_api.controller;

import com.redHuellas.red_huellas_api.entity.Animal;
import com.redHuellas.red_huellas_api.repository.AnimalRepository;

import org.springframework.dao.DataIntegrityViolationException;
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


import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.RequestParam;


import java.util.List;

@RestController
@RequestMapping("/api/animales")
@CrossOrigin(origins = "https://reddehuellas.serveousercontent.com")
public class AnimalController {

    private final AnimalRepository animalRepository;

    public AnimalController(AnimalRepository animalRepository) {
        this.animalRepository = animalRepository;
    }

    @GetMapping
    public List<Animal> obtenerAnimales() {
        return animalRepository.findAll();
    }


@GetMapping("/admin")
public Page<Animal> obtenerAnimalesAdmin(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(required = false) Integer especie,
        @RequestParam(required = false) String condicion,
        @RequestParam(required = false) String busqueda) {

    String condicionFiltro = (condicion == null || condicion.isBlank())
            ? null
            : condicion.trim();

    String busquedaFiltro = (busqueda == null || busqueda.isBlank())
            ? null
            : busqueda.trim();

    int pagina = Math.max(page, 0);
    int tamano = Math.min(Math.max(size, 1), 50);

    Pageable pageable = PageRequest.of(pagina, tamano);

    return animalRepository.buscarAnimalesAdmin(
            especie,
            condicionFiltro,
            busquedaFiltro,
            pageable
    );
}


    @GetMapping("/{id}")
    public Animal obtenerAnimalPorId(@PathVariable Integer id) {
        return animalRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Animal no encontrado"
                ));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Animal crearAnimal(@RequestBody Animal animal) {
        animal.setIdAnimal(null);
        animal.setFechaRegistro(null);

        return animalRepository.save(animal);
    }

    @PutMapping("/{id}")
    public Animal actualizarAnimal(
            @PathVariable Integer id,
            @RequestBody Animal datos) {

        Animal animal = animalRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Animal no encontrado"
                ));

        animal.setIdEspecie(datos.getIdEspecie());
        animal.setIdRaza(datos.getIdRaza());
        animal.setNombre(datos.getNombre());
        animal.setSexo(datos.getSexo());
        animal.setEdadAproximada(datos.getEdadAproximada());
        animal.setCondicion(datos.getCondicion());
        animal.setDescripcion(datos.getDescripcion());

        return animalRepository.save(animal);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarAnimal(@PathVariable Integer id) {

        if (!animalRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Animal no encontrado"
            );
        }

        try {
            animalRepository.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se puede eliminar este animal porque tiene solicitudes de adopción relacionadas."
            );
        }
    }
}
