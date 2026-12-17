package org.sebsy.bestioles.demo;

import java.util.List;

import org.sebsy.bestioles.model.Animal;
import org.sebsy.bestioles.model.Sex;
import org.sebsy.bestioles.model.Species;
import org.sebsy.bestioles.repository.AnimalRepository;
import org.sebsy.bestioles.repository.PersonRepository;
import org.sebsy.bestioles.repository.RoleRepository;
import org.sebsy.bestioles.repository.SpeciesRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("requetes")
class DemoRequetes implements ApplicationRunner {

    private final SpeciesRepository speciesRepository;
    private final AnimalRepository animalRepository;
    private final PersonRepository personRepository;
    private final RoleRepository roleRepository;

    DemoRequetes(SpeciesRepository speciesRepository, AnimalRepository animalRepository,
            PersonRepository personRepository, RoleRepository roleRepository) {
        this.speciesRepository = speciesRepository;
        this.animalRepository = animalRepository;
        this.personRepository = personRepository;
        this.roleRepository = roleRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        System.out.println(">>> findFirstByCommonName(Chat) = " + speciesRepository.findFirstByCommonName("Chat"));
        System.out.println(">>> findByLatinNameContainingIgnoreCase(LUPUS) = " + speciesRepository.findByLatinNameContainingIgnoreCase("LUPUS"));
        System.out.println(">>> findByLastnameOrFirstname(Martin, Karim) = " + personRepository.findByLastnameOrFirstname("Martin", "Karim"));
        System.out.println(">>> findByAgeGreaterThanEqual(30) = " + personRepository.findByAgeGreaterThanEqual(30));
        System.out.println(">>> findByActiveTrue() = " + personRepository.findByActiveTrue());
        Species chat = speciesRepository.findFirstByCommonName("Chat").orElseThrow();
        System.out.println(">>> findBySpecies(Chat) = " + animalRepository.findBySpecies(chat));
        System.out.println(">>> findBySpeciesCommonName(Lapin) = " + animalRepository.findBySpeciesCommonName("Lapin"));
        System.out.println(">>> findByColorIn([Roux, Gris]) = " + animalRepository.findByColorIn(List.of("Roux", "Gris")));
        System.out.println(">>> countBySex(F) = " + animalRepository.countBySex(Sex.F));
        System.out.println(">>> toutesTrieesParNom() = " + speciesRepository.toutesTrieesParNom());
        System.out.println(">>> nomCommunComme(C%) = " + speciesRepository.nomCommunComme("C%"));
        System.out.println(">>> ageEntre(25, 40) = " + personRepository.ageEntre(25, 40));
        System.out.println(">>> nomCommencePar(Ca) = " + animalRepository.nomCommencePar("Ca"));
        System.out.println(">>> findBySexAndSpeciesCommonNameAndColorIsNotNull(M, Chien) = " + animalRepository.findBySexAndSpeciesCommonNameAndColorIsNotNull(Sex.M, "Chien"));
        System.out.println(">>> malesColoresDEspece(M, Chien) = " + animalRepository.malesColoresDEspece(Sex.M, "Chien"));
        Animal mia = animalRepository.findById(2).orElseThrow();
        System.out.println(">>> proprietairesDe(Mia) = " + personRepository.proprietairesDe(mia));
        System.out.println(">>> sansProprietaire() = " + animalRepository.sansProprietaire());
        Animal caramel = animalRepository.findById(3).orElseThrow();
        System.out.println(">>> aUnProprietaire(Caramel) = " + animalRepository.aUnProprietaire(caramel));
        System.out.println(">>> aUnProprietaire(Mia) = " + animalRepository.aUnProprietaire(mia));
    }
}
