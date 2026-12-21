package org.sebsy.bestioles.web;

import java.util.List;

import org.sebsy.bestioles.service.AnimalService;
import org.sebsy.bestioles.service.EspeceDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class EspeceController {

    private final AnimalService service;

    EspeceController(AnimalService service) {
        this.service = service;
    }

    @GetMapping("/api/especes")
    List<EspeceDto> especes() {
        return service.especes();
    }
}
