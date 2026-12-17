package org.sebsy.bestioles.rest;

import org.sebsy.bestioles.model.Animal;
import org.sebsy.bestioles.model.Person;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.rest.core.config.RepositoryRestConfiguration;
import org.springframework.data.rest.webmvc.config.RepositoryRestConfigurer;
import org.springframework.http.HttpMethod;
import org.springframework.web.servlet.config.annotation.CorsRegistry;

@Configuration
class RestConfig implements RepositoryRestConfigurer {

    @Override
    public void configureRepositoryRestConfiguration(RepositoryRestConfiguration config, CorsRegistry cors) {
        config.exposeIdsFor(Animal.class);
        config.getProjectionConfiguration().addProjection(AnimalResume.class);
        config.getExposureConfiguration()
                .forDomainType(Person.class)
                .withItemExposure((metadata, methods) -> methods.disable(HttpMethod.DELETE));
    }
}
