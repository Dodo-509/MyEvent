package com.MyEvent.Reservation;

import com.MyEvent.Event.EventEntity;
import com.MyEvent.User.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<ReservationEntity, Long> {
    List<ReservationEntity> findByUtilisateur(UserEntity user);
    List<ReservationEntity> findByEvenementAndStatut(EventEntity event, ReservationEntity.StatutResa statutResa);

    @Query("SELECT SUM(r.nombrePlaces) FROM ReservationEntity r WHERE r.evenement.id = :eventId")
    Integer sumPlacesByEvenementId(Long eventId);

    Optional<ReservationEntity> findByCodeReservation(String code);
    List<ReservationEntity> findByDateReservationBetween(LocalDateTime start, LocalDateTime end);

    @Query("SELECT SUM(r.montantTotal) FROM ReservationEntity r WHERE r.utilisateur.id = :userId")
    Double calculateTotalSpentByUser(Long userId);

    @Query("SELECT SUM(r.montantTotal) FROM ReservationEntity r WHERE r.evenement.id = :eventId AND r.statut = 'CONFIRMEE'")
    Double calculateTotalRevenueByEvenement_Id(@Param("eventId") Long eventId);

    @Query("SELECT SUM(r.montantTotal) FROM ReservationEntity r WHERE r.evenement.organisateur.id = :organizerId AND r.statut = 'CONFIRMEE'")
    Double calculateTotalRevenueByOrganizer(@Param("organizerId") Long organizerId);
}
