package com.MyEvent.Event;

import com.MyEvent.Reservation.ReservationEntity;
import com.MyEvent.User.UserEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.MyEvent.Reservation.ReservationRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;

import java.util.*;
import java.util.stream.Collectors;


@Service
public class EventService {

    private final EventRepository eventRepository;
    private final ReservationRepository reservationRepository;

    public EventService(EventRepository eventRepository, ReservationRepository reservationRepository) {
        this.eventRepository = eventRepository;
        this.reservationRepository = reservationRepository;
    }

    // 1 & 2. Création et Modification (La logique de sécurité sera dans la Vue/Controller)
    @Transactional
    public EventEntity saveEvent(EventEntity event) {
        if (event.getId() == null) {
            event.setStatut(EventEntity.StatusEvent.BROUILLON);
            event.setDateCreation(LocalDateTime.now());
        }
        event.setDateModification(LocalDateTime.now());
        return eventRepository.save(event);
    }

    // 3. Publication
    @Transactional
    public void publish(Long id) {
        eventRepository.findById(id).ifPresent(e -> {
            e.setStatut(EventEntity.StatusEvent.PUBLIE);
            eventRepository.save(e);
        });
    }

    // 4. Annulation (Gestion des réservations : on passe les résas en ANNULEE)
    @Transactional
    public void cancel(Long id) {
        eventRepository.findById(id).ifPresent(e -> {
            e.setStatut(EventEntity.StatusEvent.ANNULE);

            // On récupère les réservations liées pour les annuler aussi
            List<ReservationEntity> resas = reservationRepository.findByEvenementAndStatut(e, ReservationEntity.StatutResa.CONFIRMEE);
            resas.forEach(r -> r.setStatut(ReservationEntity.StatutResa.ANNULEE));
            reservationRepository.saveAll(resas);
            eventRepository.save(e);
        });
    }

    // 5. Suppression (Seulement si aucune réservation)
    @Transactional
    public void delete(Long id) {
        Integer count = reservationRepository.sumPlacesByEvenementId(id);
        if (count != null && count > 0) {
            throw new RuntimeException("Suppression impossible : des réservations existent déjà.");
        }
        eventRepository.deleteById(id);
    }

    // 6. Recherche filtres multiples (Usage intensif de Streams)
    public List<EventEntity> searchEvents(String text, String cat, LocalDate from, LocalDate to, Double min, Double max) {
        return eventRepository.findAll().stream()
                .filter(e -> text == null || text.isEmpty() || e.getTitre().toLowerCase().contains(text.toLowerCase()))
                .filter(e -> cat == null || e.getCategorie().equals(cat))
                .filter(e -> from == null || !e.getDateDebut().toLocalDate().isBefore(from))
                .filter(e -> to == null || !e.getDateFin().toLocalDate().isAfter(to))

                // ICI : On compare le prix unitaire avec les deux bornes
                .filter(e -> min == null || e.getPrixUnitaire() >= min)
                .filter(e -> max == null || e.getPrixUnitaire() <= max)
                .toList();
    }

    // 7. Calcul des places disponibles
    public int getAvailablePlaces(Long eventId) {
        EventEntity e = eventRepository.findById(eventId).orElseThrow();
        Integer reserved = reservationRepository.sumPlacesByEvenementId(eventId);
        return e.getCapaciteMax() - (reserved != null ? reserved : 0);
    }

    // 8. Événements populaires (Tri par nombre de réservations via Stream)
    public List<EventEntity> getPopularEvents() {
        return eventRepository.findAll().stream()
                .filter(e -> e.getStatut() == EventEntity.StatusEvent.PUBLIE)
                .sorted((e1, e2) -> {
                    Integer r1 = reservationRepository.sumPlacesByEvenementId(e1.getId());
                    Integer r2 = reservationRepository.sumPlacesByEvenementId(e2.getId());
                    return Integer.compare(r2 != null ? r2 : 0, r1 != null ? r1 : 0);
                })
                .limit(5)
                .collect(Collectors.toList());
    }

    // 9. Statistiques par organisateur
    public Map<String, Object> getOrganizerStats(UserEntity organizer) {
        List<EventEntity> events = eventRepository.findByOrganisateurAndStatut(organizer, null);
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalEvents", events.size());
        stats.put("publishedEvents", events.stream().filter(e -> e.getStatut() == EventEntity.StatusEvent.PUBLIE).count());
        return stats;
    }

    // 10. Vérification automatique (Passage à TERMINE si date de fin passée)
    @Transactional
    public void checkFinishedEvents() {
        List<EventEntity> finished = eventRepository.findAll().stream()
                .filter(e -> e.getStatut() == EventEntity.StatusEvent.PUBLIE && e.getDateFin().isBefore(LocalDateTime.now()))
                .peek(e -> e.setStatut(EventEntity.StatusEvent.TERMINE))
                .collect(Collectors.toList());
        eventRepository.saveAll(finished);
    }

    public Optional<EventEntity> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return eventRepository.findById(id);
    }

    public List<EventEntity> findAll() {
        return eventRepository.findAll();
    }
}
