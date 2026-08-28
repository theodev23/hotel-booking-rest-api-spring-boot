package com.agence.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.agence.model.Offre;
import com.agence.model.ReservationResult;
import com.agence.service.AgenceMetierService;

class AgenceControllerTest {

    private final AgenceMetierService service =
            mock(AgenceMetierService.class);

    private final AgenceController controller =
            new AgenceController(service);

    @Test
    void consultationReturnsBadRequestForInvalidNumberOfPeople() {
        ResponseEntity<List<Offre>> response = controller.consulter(
                "Montpellier",
                LocalDate.of(2030, 1, 2),
                LocalDate.of(2030, 1, 5),
                0,
                "AG001"
        );

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verifyNoInteractions(service);
    }

    @Test
    void consultationReturnsBadRequestForBlankAgencyId() {
        ResponseEntity<List<Offre>> response = controller.consulter(
                "Montpellier",
                LocalDate.of(2030, 1, 2),
                LocalDate.of(2030, 1, 5),
                2,
                " "
        );

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verifyNoInteractions(service);
    }

    @Test
    void consultationReturnsOffersForValidRequest() {
        LocalDate arrival = LocalDate.of(2030, 1, 2);
        LocalDate departure = LocalDate.of(2030, 1, 5);

        List<Offre> offers = List.of(new Offre());

        when(
                service.consulter(
                        "Montpellier",
                        arrival,
                        departure,
                        2,
                        "AG001"
                )
        ).thenReturn(offers);

        ResponseEntity<List<Offre>> response = controller.consulter(
                "Montpellier",
                arrival,
                departure,
                2,
                "AG001"
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(offers, response.getBody());

        verify(service).consulter(
                "Montpellier",
                arrival,
                departure,
                2,
                "AG001"
        );
    }

    @Test
    void reservationReturnsBadRequestForBlankOfferId() {
        ResponseEntity<Void> response =
                controller.reserver("");

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        verify(service, never()).reserver("");
    }

    @Test
    void reservationReturnsOkWhenOfferExists() {
        when(service.reserver("Imperator-101"))
                .thenReturn(ReservationResult.RESERVED);

        ResponseEntity<Void> response =
                controller.reserver("Imperator-101");

        assertEquals(HttpStatus.OK, response.getStatusCode());

        verify(service).reserver("Imperator-101");
    }

    @Test
    void reservationReturnsConflictWhenOfferIsAlreadyReserved() {
        when(service.reserver("Imperator-101"))
                .thenReturn(ReservationResult.ALREADY_RESERVED);

        ResponseEntity<Void> response =
                controller.reserver("Imperator-101");

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());

        verify(service).reserver("Imperator-101");
    }

    @Test
    void reservationReturnsServiceUnavailableWhenHotelsCannotBeReached() {
        when(service.reserver("Imperator-101"))
                .thenReturn(ReservationResult.SERVICE_UNAVAILABLE);

        ResponseEntity<Void> response =
                controller.reserver("Imperator-101");

        assertEquals(
                HttpStatus.SERVICE_UNAVAILABLE,
                response.getStatusCode()
        );

        verify(service).reserver("Imperator-101");
    }

    @Test
    void reservationReturnsNotFoundWhenOfferDoesNotExist() {
        when(service.reserver("unknown-offer"))
                .thenReturn(ReservationResult.NOT_FOUND);

        ResponseEntity<Void> response =
                controller.reserver("unknown-offer");

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());

        verify(service).reserver("unknown-offer");
    }
}
