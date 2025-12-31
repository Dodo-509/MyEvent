package com.MyEvent.User;

import com.MyEvent.Event.EventEntity;
import com.MyEvent.Reservation.ReservationEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "users")
public class UserEntity {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String nom;

    @NotBlank
    private String prenom;

    @Email
    @Column(unique = true, nullable = true)
    private String email;

    @NotBlank
    @Size(min = 8)
    private String password;

    @Enumerated(EnumType.STRING)
    private Role role;

    public void setDateInscription(LocalDateTime dateInscription) {
        this.dateInscription = dateInscription;
    }

    private LocalDateTime dateInscription;
    private Boolean actif;
    private String telephone;

    @OneToMany(mappedBy = "organisateur", cascade = CascadeType.ALL)
    private List<EventEntity> evenementsCrees;

    @OneToMany(mappedBy = "utilisateur", cascade = CascadeType.ALL)
    private  List<ReservationEntity> reservationEntities;

    public enum Role { ADMIN, ORGANIZER, CLIENT}
}
