package com.hotel.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.hotel.model.ReservationResult;

class HotelMetierServiceTest {

    private final HotelMetierService service =
            new HotelMetierService("Montpellier");

    @Test
    void differentCityReturnsNoOffers() {
        var offers = service.consulter(
                "Paris",
                LocalDate.of(2030, 1, 2),
                LocalDate.of(2030, 1, 5),
                2
        );

        assertTrue(offers.isEmpty());
    }

    @Test
    void availableOffersAreReturnedBeforeReservation() {
        var offers = service.consulter(
                "Montpellier",
                LocalDate.of(2030, 1, 2),
                LocalDate.of(2030, 1, 5),
                2
        );

        assertEquals(2, offers.size());
    }

    @Test
    void reservationRemovesOfferFromAvailability() {
        assertEquals(
                ReservationResult.RESERVED,
                service.reserver("Imperator-101")
        );

        var offers = service.consulter(
                "Montpellier",
                LocalDate.of(2030, 1, 2),
                LocalDate.of(2030, 1, 5),
                2
        );

        assertFalse(
                offers.stream()
                        .anyMatch(o ->
                                "Imperator-101".equals(o.getIdOffre()))
        );

        assertTrue(
                offers.stream()
                        .anyMatch(o ->
                                "Imperator-102".equals(o.getIdOffre()))
        );
    }

    @Test
    void secondReservationReturnsAlreadyReserved() {
        assertEquals(
                ReservationResult.RESERVED,
                service.reserver("Imperator-101")
        );

        assertEquals(
                ReservationResult.ALREADY_RESERVED,
                service.reserver("Imperator-101")
        );
    }

    @Test
    void unknownOfferReturnsNotFound() {
        assertEquals(
                ReservationResult.NOT_FOUND,
                service.reserver("unknown-offer")
        );
    }
}
