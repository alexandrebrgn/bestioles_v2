package org.sebsy.bestioles.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class AdoptionServiceTest {

    @Test
    void adopter() {
        List<String> messages = new ArrayList<>();
        Clock clock = Clock.fixed(Instant.parse("2026-12-31T23:30:00Z"), ZoneId.of("Europe/Paris"));
        AdoptionService service = new AdoptionService((to, message) -> messages.add(to + " " + message), clock);

        LocalDate date = service.adopter("Rex", "lea@mail.fr");

        assertEquals(LocalDate.of(2027, 1, 1), date);
        assertEquals(List.of("lea@mail.fr Adoption de Rex confirmée le 01/01/2027"), messages);
    }
}
