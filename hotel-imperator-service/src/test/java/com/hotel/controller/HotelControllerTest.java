package com.hotel.controller;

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

import com.hotel.model.Offre;
import com.hotel.model.ReservationResult;
import com.hotel.service.HotelMetierService;

class HotelControllerTest {

    private final HotelMetierService service =
            mock(HotelMetierService.class);

    private final HotelController controller =
            new HotelController(service);

    @Test
    void consultationReturnsBadRequestForInvalidNumberOfPeople() {
        ResponseEntity<List<Offre>> response = controller.consulter(
                "Montpellier",
                LocalDate.of(2030, 1, 2),
                LocalDate.of(2030, 1, 5),
                0
        );

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verifyNoInteractions(service);
    }

    @Test
    void consultationReturnsBadRequestForInvalidDateRange() {
        ResponseEntity<List<Offre>> response = controller.consulter(
                "Montpellier",
                LocalDate.of(2030, 1, 5),
                LocalDate.of(2030, 1, 2),
                2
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
                        2
                )
        ).thenReturn(offers);

        ResponseEntity<List<Offre>> response = controller.consulter(
                "Montpellier",
                arrival,
                departure,
                2
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(offers, response.getBody());

        verify(service).consulter(
                "Montpellier",
                arrival,
                departure,
                2
        );
    }

    @Test
    void reservationReturnsBadRequestForBlankOfferId() {
        ResponseEntity<Void> response =
                controller.reserver("   ");

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        verify(service, never()).reserver("   ");
    }

    @Test
    void reservationReturnsOkWhenOfferExists() {
        when(service.reserver("offer-1"))
                .thenReturn(ReservationResult.RESERVED);

        ResponseEntity<Void> response =
                controller.reserver("offer-1");

        assertEquals(HttpStatus.OK, response.getStatusCode());

        verify(service).reserver("offer-1");
    }

    @Test
    void reservationReturnsConflictWhenOfferIsAlreadyReserved() {
        when(service.reserver("offer-1"))
                .thenReturn(ReservationResult.ALREADY_RESERVED);

        ResponseEntity<Void> response =
                controller.reserver("offer-1");

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());

        verify(service).reserver("offer-1");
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
