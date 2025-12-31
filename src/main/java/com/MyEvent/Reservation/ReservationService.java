package com.MyEvent.Reservation;

import com.MyEvent.Event.EventEntity;
import com.MyEvent.User.UserEntity;
import com.MyEvent.Event.EventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final EventRepository eventRepository;

    public ReservationService(ReservationRepository reservationRepository, EventRepository eventRepository) {
        this.reservationRepository = reservationRepository;
        this.eventRepository = eventRepository;
    }

    /**
     * 1. Création d'une réservation avec toutes les vérifications métier
     */
    @Transactional
    public ReservationEntity createReservation(UserEntity user, EventEntity event, int nbPlaces) {
        // Règle : Un événement terminé ne peut plus être modifié ou réservé
        if (event.getStatut() == EventEntity.StatusEvent.TERMINE || event.getDateFin().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("L'événement est terminé.");
        }

        // Règle : Un événement ne peut être réservé que s'il est PUBLIE
        if (event.getStatut() != EventEntity.StatusEvent.PUBLIE) {
            throw new RuntimeException("L'événement n'est pas encore ouvert aux réservations.");
        }

        // Règle : Une réservation ne peut pas dépasser 10 places
        if (nbPlaces <= 0 || nbPlaces > 10) {
            throw new RuntimeException("Le nombre de places doit être entre 1 et 10.");
        }

        // Règle : Capacité maximale
        Integer placesDejaReserves = reservationRepository.sumPlacesByEvenementId(event.getId());
        int totalPlaces = (placesDejaReserves != null ? placesDejaReserves : 0);
        if (totalPlaces + nbPlaces > event.getCapaciteMax()) {
            throw new RuntimeException("Capacité maximale atteinte. Places restantes : " + (event.getCapaciteMax() - totalPlaces));
        }

        // Création
        ReservationEntity res = new ReservationEntity();
        res.setUtilisateur(user);
        res.setEvenement(event);
        res.setNombrePlaces(nbPlaces);
        res.setStatut(ReservationEntity.StatutResa.EN_ATTENTE); // Confirmation immédiate
        res.setDateReservation(LocalDateTime.now());

        // Règle : Montant total = nb places * prix unitaire
        res.setMontantTotal(nbPlaces * event.getPrixUnitaire());

        // Règle : Code unique format EVT-XXXXX (5 chiffres)
        res.setCodeReservation(generateUniqueCode());

        return reservationRepository.save(res);
    }

    /**
     * 2. Annulation avec règle des 48h
     */
    @Transactional
    public void cancelReservation(Long id) {
        ReservationEntity res = reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Réservation introuvable."));

        // Règle : Annulation jusqu'à 48h avant l'événement
        long hoursUntilEvent = ChronoUnit.HOURS.between(LocalDateTime.now(), res.getEvenement().getDateDebut());

        if (hoursUntilEvent < 48) {
            throw new RuntimeException("Annulation impossible : délai de 48h non respecté. Aucun remboursement possible.");
        }

        res.setStatut(ReservationEntity.StatutResa.ANNULEE);
        reservationRepository.save(res);
    }

    /**
     * 3. Vérification d'une réservation par code (pour l'accueil/contrôle)
     */
    public Optional<ReservationEntity> checkByCode(String code) {
        return reservationRepository.findByCodeReservation(code);
    }

    /**
     * 4. Génération d'un récapitulatif (Format String pour affichage Vaadin)
     */
    public String getSummary(ReservationEntity res) {
        return String.format("Réservation %s\nÉvénement : %s\nPlaces : %d\nTotal : %.2f€\nStatut : %s",
                res.getCodeReservation(),
                res.getEvenement().getTitre(),
                res.getNombrePlaces(),
                res.getMontantTotal(),
                res.getStatut());
    }

    /**
     * Confirmation manuelle ou automatique d'une réservation
     */
    @Transactional
    public void confirmReservation(Long reservationId) {
        ReservationEntity res = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("Réservation introuvable."));

        // Règle : On ne peut confirmer qu'une réservation qui est en attente
        if (res.getStatut() != ReservationEntity.StatutResa.EN_ATTENTE) {
            throw new RuntimeException("La réservation ne peut pas être confirmée (Statut actuel : " + res.getStatut() + ")");
        }

        // Règle : Vérifier une dernière fois la capacité avant de confirmer (sécurité double)
        int placesRestantes = getRemainingPlaces(res.getEvenement().getId());
        if (res.getNombrePlaces() > placesRestantes) {
            res.setStatut(ReservationEntity.StatutResa.ANNULEE);
            reservationRepository.save(res);
            throw new RuntimeException("Plus assez de places disponibles. La réservation a été annulée.");
        }

        res.setStatut(ReservationEntity.StatutResa.CONFIRMEE);
        reservationRepository.save(res);
    }

    /**
     * Helper pour calculer les places restantes (utilisé par la confirmation)
     */
    private int getRemainingPlaces(Long eventId) {
        EventEntity event = eventRepository.findById(eventId).orElseThrow();
        Integer reserved = reservationRepository.sumPlacesByEvenementId(eventId);
        return event.getCapaciteMax() - (reserved != null ? reserved : 0);
    }

    /**
     * 5. Statistiques de réservation
     */
    public Map<String, Object> getGlobalStats() {
        List<ReservationEntity> all = reservationRepository.findAll();
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalReservations", all.size());
        stats.put("totalRevenue", all.stream()
                .filter(r -> r.getStatut() == ReservationEntity.StatutResa.CONFIRMEE)
                .mapToDouble(ReservationEntity::getMontantTotal).sum());
        return stats;
    }

    /**
     * Helper : Génération du code unique EVT-XXXXX
     */
    private String generateUniqueCode() {
        Random r = new Random();
        String code;
        do {
            code = "EVT-" + (10000 + r.nextInt(90000));
        } while (reservationRepository.findByCodeReservation(code).isPresent());
        return code;
    }

    public List<ReservationEntity> findByUser(UserEntity user) {
        return reservationRepository.findByUtilisateur(user);
    }
}