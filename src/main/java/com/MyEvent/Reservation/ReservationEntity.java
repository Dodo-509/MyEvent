package com.MyEvent.Reservation;

import com.MyEvent.Event.EventEntity;
import com.MyEvent.User.UserEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
public class ReservationEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Min(1)
    private Integer nombrePlaces;

    private Double montantTotal;

    private LocalDateTime dateReservation = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    private StatutResa statut;

    @Column(unique = true)
    private String codeReservation;

    private String commentaire;

    public enum StatutResa {EN_ATTENTE, CONFIRMEE, ANNULEE}

    @ManyToOne
    @JoinColumn(name = "user_id")
    private UserEntity utilisateur;

    public Long getId() {
        return id;
    }

    @ManyToOne
    @JoinColumn(name = "event_id")
    private EventEntity evenement;

}
