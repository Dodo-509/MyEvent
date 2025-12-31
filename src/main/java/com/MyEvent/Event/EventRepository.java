package com.MyEvent.Event;

import com.MyEvent.User.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface EventRepository extends JpaRepository<EventEntity, Long> {
    List<EventEntity> findByCategorie(EventEntity.Categorie categorie);
    List<EventEntity> findByStatutAndDateDebutBetween(EventEntity.StatusEvent statut, LocalDateTime start, LocalDateTime end);
    List<EventEntity> findByOrganisateurAndStatut(UserEntity organisateur, EventEntity.StatusEvent statut);
    List<EventEntity> findByStatutAndDateFinAfter(EventEntity.StatusEvent statut, LocalDateTime now);

    long countByCategorie(EventEntity.Categorie categorie);
    List<EventEntity> findByLieuContainingOrVilleContaining(String lieu, String ville);
    List<EventEntity> findByTitreContainingIgnoreCase(String titre);
    List<EventEntity> findByPrixUnitaireBetween(Double min, Double max);
}
