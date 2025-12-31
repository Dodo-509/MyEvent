package com.MyEvent.Event;

import com.MyEvent.User.UserEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
public class EventEntity {

    public EventEntity(){}
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(min = 5, max = 100)
    private String titre;

    @NotBlank
    @Size(max = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    private Categorie categorie;

    @Future(message = "La date doit être dans le futur")
    @NotNull
    private LocalDateTime dateDebut;

    @Future
    @NotNull
    private LocalDateTime dateFin;

    @NotBlank
    private String lieu;
    @NotBlank
    private String ville;

    @Min(1)
    @NotNull
    private Integer capaciteMax;

    @PositiveOrZero @NotNull
    private Double prixUnitaire;

    private String imageURL;

    @ManyToOne
    @JoinColumn(name = "organisateur_id")
    private UserEntity organisateur;

    @Enumerated(EnumType.STRING)
    private StatusEvent statut = StatusEvent.BROUILLON;

    private LocalDateTime dateCreation = LocalDateTime.now();
    private LocalDateTime dateModification;

    @AssertTrue(message = "La date de fin doit être ultérieure à la date début")
    private boolean isDateValid(){
        return dateDebut != null && dateFin != null && dateFin.isAfter(dateDebut);
    }

    public enum Categorie { CONCERT, THEATRE, CONFERENCE, SPORT, AUTRE}
    public enum StatusEvent { BROUILLON, PUBLIE, ANNULE, TERMINE}
}
