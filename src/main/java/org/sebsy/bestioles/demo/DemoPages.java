package org.sebsy.bestioles.demo;

import org.sebsy.bestioles.model.Animal;
import org.sebsy.bestioles.model.Person;
import org.sebsy.bestioles.model.Sex;
import org.sebsy.bestioles.repository.NomComplet;
import org.sebsy.bestioles.repository.AnimalRepository;
import org.sebsy.bestioles.repository.PersonRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

@Component
@Profile("pages")
class DemoPages implements ApplicationRunner {

    private final PersonRepository personRepository;
    private final AnimalRepository animalRepository;

    DemoPages(PersonRepository personRepository, AnimalRepository animalRepository) {
        this.personRepository = personRepository;
        this.animalRepository = animalRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        System.out.println(">>> étape 1 · findByAgeLessThan(40, page 0, 2 par page, tri prénom)");
        Page<Person> page1 = personRepository.findByAgeLessThan(40, PageRequest.of(0, 2, Sort.by("firstname")));
        System.out.println(page1.getContent() + " pages=" + page1.getTotalPages() + " total=" + page1.getTotalElements());

        System.out.println(">>> étape 2 · findByAgeLessThan(60, page 0, 10 par page)");
        Page<Person> page2 = personRepository.findByAgeLessThan(60, PageRequest.of(0, 10));
        System.out.println(page2.getContent() + " pages=" + page2.getTotalPages() + " total=" + page2.getTotalElements());

        System.out.println(">>> étape 3 · findAll(page 1, 2 par page, tri nom)");
        Page<Animal> page3 = animalRepository.findAll(PageRequest.of(1, 2, Sort.by("name")));
        System.out.println(page3.getContent() + " pages=" + page3.getTotalPages() + " total=" + page3.getTotalElements());

        System.out.println(">>> étape 4 · findBySpeciesCommonName(Chat, page 0, 2 par page)");
        Slice<Animal> slice = animalRepository.findBySpeciesCommonName("Chat", PageRequest.of(0, 2));
        System.out.println(slice.getContent() + " hasNext=" + slice.hasNext());

        System.out.println(">>> étape 7 · findByActiveTrue()");
        for (NomComplet n : personRepository.findByActiveTrue()) {
            System.out.println(n.getFirstname() + " " + n.getLastname());
        }

        System.out.println(">>> étape 8 · compterParEspece()");
        animalRepository.compterParEspece().forEach(System.out::println);

        System.out.println(">>> étape 10 · findBySpeciesCommonName(Lapin)");
        try {
            for (Animal a : animalRepository.findBySpeciesCommonName("Lapin")) {
                System.out.println(a.getName() + " : " + a.getSpecies().getCommonName());
            }
        } catch (Exception e) {
            System.out.println(e.getClass().getName() + " : " + e.getMessage());
        }

        System.out.println(">>> étape 11 · findBySex(M)");
        for (Animal a : animalRepository.findBySex(Sex.M)) {
            System.out.println(a.getName() + " : " + a.getSpecies().getCommonName());
        }

        System.out.println(">>> fin");
    }
}
