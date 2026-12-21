package org.sebsy.bestioles.web;

import java.net.URI;
import java.util.List;

import org.sebsy.bestioles.service.AnimalDto;
import org.sebsy.bestioles.service.AnimalForm;
import org.sebsy.bestioles.service.AnimalService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/animaux")
class AnimalController {

    private final AnimalService service;

    AnimalController(AnimalService service) {
        this.service = service;
    }

    @GetMapping
    List<AnimalDto> lister() {
        return service.lister(Pageable.unpaged(Sort.by("name")));
    }

    @GetMapping("/{id}")
    AnimalDto trouver(@PathVariable Integer id) {
        return service.trouver(id);
    }

    @PostMapping
    ResponseEntity<AnimalDto> creer(@Valid @RequestBody AnimalForm form) {
        AnimalDto cree = service.creer(form);
        return ResponseEntity.created(URI.create("/api/animaux/" + cree.id())).body(cree);
    }

    @PutMapping("/{id}")
    AnimalDto modifier(@PathVariable Integer id, @Valid @RequestBody AnimalForm form) {
        return service.modifier(id, form);
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> supprimer(@PathVariable Integer id) {
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
