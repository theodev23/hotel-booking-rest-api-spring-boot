package com.agence.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.agence.model.Offre;
import com.agence.model.ReservationResult;

@Service
public class AgenceMetierService {

    private static final BigDecimal PARTNER_RATE =
            new BigDecimal("0.90");

    private static final Logger LOGGER =
            LoggerFactory.getLogger(AgenceMetierService.class);

    private final RestTemplate restTemplate;
    private final String hotelImperatorUrl;
    private final String hotelPullmanUrl;

    public AgenceMetierService(
            RestTemplate restTemplate,
            @Value("${hotels.imperator.base-url}") String hotelImperatorUrl,
            @Value("${hotels.pullman.base-url}") String hotelPullmanUrl) {

        this.restTemplate = restTemplate;
        this.hotelImperatorUrl = hotelImperatorUrl;
        this.hotelPullmanUrl = hotelPullmanUrl;
    }

    public List<Offre> consulter(String ville,
                                 LocalDate dateArrivee,
                                 LocalDate dateDepart,
                                 int nbPersonnes,
                                 String idAgence) {

        List<Offre> toutesLesOffres = new ArrayList<>();

        // Appel Hôtel 1
        try {
            Offre[] h1 = restTemplate.getForObject(
                    hotelImperatorUrl + "/consultation?ville={v}&dateArrivee={da}&dateDepart={dd}&nbPersonnes={nb}",
                    Offre[].class,
                    ville, dateArrivee, dateDepart, nbPersonnes
            );
            if (h1 != null) {
                toutesLesOffres.addAll(Arrays.asList(h1));
            }
        } catch (RestClientException e) {
            LOGGER.warn(
                    "Hotel Imperator unavailable during offer consultation: {}",
                    e.getMessage()
            );
        }

        // Appel Hôtel 2
        try {
            Offre[] h2 = restTemplate.getForObject(
                    hotelPullmanUrl + "/consultation?ville={v}&dateArrivee={da}&dateDepart={dd}&nbPersonnes={nb}",
                    Offre[].class,
                    ville, dateArrivee, dateDepart, nbPersonnes
            );
            if (h2 != null) {
                toutesLesOffres.addAll(Arrays.asList(h2));
            }
        } catch (RestClientException e) {
            LOGGER.warn(
                    "Hotel Pullman unavailable during offer consultation: {}",
                    e.getMessage()
            );
        }

        //filtrage agence
        List<Offre> offresFiltrees = new ArrayList<>();
        for (Offre o : toutesLesOffres) {
            if (o.getNbLits() >= nbPersonnes
                    && !dateArrivee.isBefore(o.getDateDebut())
                    && !dateDepart.isAfter(o.getDateFin())) {

                // application de la tarification agence
                o.setPrix(appliquerTarif(idAgence, o.getPrix()));
                offresFiltrees.add(o);
            }
        }

        return offresFiltrees;
    }

    private BigDecimal appliquerTarif(
            String idAgence,
            BigDecimal prix) {

        if ("AG001".equals(idAgence)) {
            return prix
                    .multiply(PARTNER_RATE)
                    .setScale(2, RoundingMode.HALF_UP);
        }

        return prix;
    }

    public ReservationResult reserver(String idOffre) {
        ReservationResult imperatorResult =
                reserverAuprèsHotel(hotelImperatorUrl, idOffre);

        if (imperatorResult == ReservationResult.RESERVED
                || imperatorResult == ReservationResult.ALREADY_RESERVED) {
            return imperatorResult;
        }

        ReservationResult pullmanResult =
                reserverAuprèsHotel(hotelPullmanUrl, idOffre);

        if (pullmanResult == ReservationResult.RESERVED
                || pullmanResult == ReservationResult.ALREADY_RESERVED) {
            return pullmanResult;
        }

        if (imperatorResult == ReservationResult.SERVICE_UNAVAILABLE
                || pullmanResult == ReservationResult.SERVICE_UNAVAILABLE) {
            return ReservationResult.SERVICE_UNAVAILABLE;
        }

        return ReservationResult.NOT_FOUND;
    }

    private ReservationResult reserverAuprèsHotel(
            String hotelUrl,
            String idOffre) {

        try {
            ResponseEntity<Void> response = restTemplate.postForEntity(
                    hotelUrl + "/reservation?idOffre={id}",
                    null,
                    Void.class,
                    idOffre
            );

            if (response.getStatusCode().is2xxSuccessful()) {
                return ReservationResult.RESERVED;
            }

            return ReservationResult.SERVICE_UNAVAILABLE;

        } catch (HttpClientErrorException.Conflict e) {
            return ReservationResult.ALREADY_RESERVED;

        } catch (HttpClientErrorException.NotFound e) {
            return ReservationResult.NOT_FOUND;

        } catch (RestClientException e) {
            return ReservationResult.SERVICE_UNAVAILABLE;
        }
    }
}