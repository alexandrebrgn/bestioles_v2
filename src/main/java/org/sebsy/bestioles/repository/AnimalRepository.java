package org.sebsy.bestioles.repository;

import java.util.List;

import org.sebsy.bestioles.model.Animal;
import org.sebsy.bestioles.model.Sex;
import org.sebsy.bestioles.model.Species;
import org.sebsy.bestioles.rest.AnimalResume;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import org.springframework.data.rest.core.annotation.RestResource;

@RepositoryRestResource(path = "animaux", collectionResourceRel = "animaux", itemResourceRel = "animal", excerptProjection = AnimalResume.class)
public interface AnimalRepository extends JpaRepository<Animal, Integer> {

    List<Animal> findBySpecies(Species species);

    List<Animal> findBySpeciesCommonName(String commonName);

    @RestResource(path = "findBySpeciesCommonNameParTranche", rel = "findBySpeciesCommonNameParTranche")
    Slice<Animal> findBySpeciesCommonName(String commonName, Pageable pageable);

    List<Animal> findByColorIn(List<String> colors);

    long countBySex(Sex sex);

    @EntityGraph(attributePaths = "species")
    List<Animal> findBySex(Sex sex);

    @RestResource(exported = false)
    @Query("select new org.sebsy.bestioles.repository.ParEspece(a.species.commonName, count(a)) from Animal a group by a.species.commonName order by count(a) desc, a.species.commonName")
    List<ParEspece> compterParEspece();

    @Query(value = "select * from animal where name like concat(:prefixe, '%')", nativeQuery = true)
    List<Animal> nomCommencePar(String prefixe);

    List<Animal> findBySexAndSpeciesCommonNameAndColorIsNotNull(Sex sex, String commonName);

    @Query("select a from Animal a where a.sex = :sex and a.species.commonName = :commonName and a.color is not null")
    List<Animal> malesColoresDEspece(Sex sex, String commonName);

    @Query("select a from Animal a where not exists (select p from Person p where a member of p.animals)")
    List<Animal> sansProprietaire();

    @Query("select count(p) > 0 from Person p where :animal member of p.animals")
    boolean aUnProprietaire(Animal animal);
}
