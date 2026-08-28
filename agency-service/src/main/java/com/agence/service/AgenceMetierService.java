package com.agence.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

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
        } catch (Exception e) {
            System.out.println("Hôtel 1 indisponible");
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
        } catch (Exception e) {
            System.out.println("Hôtel 2 indisponible");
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

    private double appliquerTarif(String idAgence, double prix) {
        if ("AG001".equals(idAgence)) {
            return prix * 0.9; // remise de 10 %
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