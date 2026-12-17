package org.sebsy.bestioles.rest;

import org.sebsy.bestioles.model.Animal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.rest.core.config.Projection;

@Projection(name = "resume", types = Animal.class)
public interface AnimalResume {

    String getName();

    @Value("#{target.species.commonName}")
    String getEspece();
}
