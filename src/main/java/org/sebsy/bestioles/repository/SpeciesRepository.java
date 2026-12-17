package org.sebsy.bestioles.repository;

import java.util.List;
import java.util.Optional;

import org.sebsy.bestioles.model.Species;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface SpeciesRepository extends JpaRepository<Species, Integer> {

    Optional<Species> findFirstByCommonName(String commonName);

    List<Species> findByLatinNameContainingIgnoreCase(String latinName);

    @Query("select s from Species s order by s.commonName")
    List<Species> toutesTrieesParNom();

    @Query("select s from Species s where s.commonName like :motif")
    List<Species> nomCommunComme(String motif);
}
