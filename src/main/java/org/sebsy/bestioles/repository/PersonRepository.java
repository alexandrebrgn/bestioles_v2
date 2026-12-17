package org.sebsy.bestioles.repository;

import java.util.List;

import org.sebsy.bestioles.model.Animal;
import org.sebsy.bestioles.model.Person;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.rest.core.annotation.RestResource;

public interface PersonRepository extends JpaRepository<Person, Integer> {

    List<Person> findByLastnameOrFirstname(String lastname, String firstname);

    @RestResource(path = "majeurs", rel = "majeurs")
    List<Person> findByAgeGreaterThanEqual(int age);

    @RestResource(exported = false)
    List<NomComplet> findByActiveTrue();

    Page<Person> findByAgeLessThan(int age, Pageable pageable);

    @Query("select p from Person p where p.age between :min and :max order by p.age")
    List<Person> ageEntre(int min, int max);

    @Query("select p from Person p where :animal member of p.animals")
    List<Person> proprietairesDe(Animal animal);
}
