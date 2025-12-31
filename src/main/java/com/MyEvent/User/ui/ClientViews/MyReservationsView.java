package com.MyEvent.User.ui.ClientViews;

import com.MyEvent.Reservation.ReservationEntity;
import com.MyEvent.Reservation.ReservationService;
import com.MyEvent.User.UserEntity;
import com.MyEvent.User.UserService;
import com.MyEvent.base.ui.MainLayout;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;
import jakarta.annotation.security.PermitAll;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Route(value = "my-reservations", layout = MainLayout.class)
@PageTitle("Mes Réservations | MyEvent")
@PermitAll
public class MyReservationsView extends VerticalLayout {

    private final ReservationService reservationService;
    private final UserService userService;
    private final Grid<ReservationEntity> grid = new Grid<>(ReservationEntity.class, false);
    private final TextField searchField = new TextField();
    private final Select<String> statusFilter = new Select<>();

    private List<ReservationEntity> allReservations;
    private UserEntity currentUser;

    public MyReservationsView(ReservationService reservationService, UserService userService) {
        this.reservationService = reservationService;
        this.userService = userService;

        setSizeFull();
        setPadding(true);

        // 1. Récupération de l'utilisateur
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        this.currentUser = userService.findByEmail(email).orElseThrow();

        // 2. Initialisation des composants
        add(new H2("Mes Réservations"));
        add(createFilterLayout());
        configureGrid();
        add(grid);

        updateList();
    }

    private Component createFilterLayout() {
        // 1. Configuration du champ de recherche
        searchField.setPlaceholder("Code réservation...");
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> updateList());

        // Style responsive pour le champ de recherche
        searchField.setWidthFull();
        searchField.setMaxWidth("400px"); // Limite la taille sur grand écran

        // 2. Configuration du filtre de statut
        statusFilter.setLabel("Statut");
        List<String> statusItems = new java.util.ArrayList<>();
        statusItems.add("Tous");
        for (ReservationEntity.StatutResa status : ReservationEntity.StatutResa.values()) {
            statusItems.add(status.name());
        }
        statusFilter.setItems(statusItems);
        statusFilter.setValue("Tous");
        statusFilter.addValueChangeListener(e -> updateList());

        // Style responsive pour le sélecteur
        statusFilter.setWidthFull();
        statusFilter.setMaxWidth("250px");

        // 3. Agencement avec FlexLayout
        FlexLayout layout = new FlexLayout(searchField, statusFilter);
        layout.setWidthFull();

        // Activation du wrap (passage à la ligne automatique)
        layout.setFlexWrap(FlexLayout.FlexWrap.WRAP);

        // Espacement et alignement
        layout.getStyle().set("gap", "1rem");
        layout.setAlignItems(Alignment.BASELINE);

        // Utilisation de FlexGrow pour que les champs s'adaptent
        // Sur mobile (quand ils wrappent), ils prendront 100%
        searchField.getStyle().set("flex-grow", "1");
        statusFilter.getStyle().set("flex-grow", "1");

        return layout;
    }

    private void configureGrid() {
        grid.addClassNames("reservation-grid");
        grid.setSizeFull();
        grid.addThemeVariants(GridVariant.LUMO_NO_BORDER, GridVariant.LUMO_ROW_STRIPES);

        // Colonne Code avec badge
        grid.addColumn(r -> "#" + r.getCodeReservation()).setHeader("Code").setAutoWidth(true);

        // Colonne Événement
        grid.addColumn(r -> r.getEvenement().getTitre()).setHeader("Événement").setSortable(true).setFlexGrow(1);

        // Colonne Date
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        grid.addColumn(r -> r.getEvenement().getDateDebut().format(formatter))
                .setHeader("Date de l'événement").setSortable(true);

        // Colonne Places et Montant
        grid.addColumn(ReservationEntity::getNombrePlaces).setHeader("Places").setAutoWidth(true);
        grid.addColumn(r -> String.format("%.2f MAD", r.getMontantTotal())).setHeader("Montant").setAutoWidth(true);

        // Colonne Statut avec indicateur visuel (Badge)
        grid.addColumn(new ComponentRenderer<>(this::createStatusBadge)).setHeader("Statut").setAutoWidth(true);

        // Colonne Actions (Annuler)
        grid.addColumn(new ComponentRenderer<>(this::createActions)).setHeader("Actions").setAutoWidth(true);
    }

    private Component createStatusBadge(ReservationEntity reservation) {
        Span badge = new Span(reservation.getStatut().name());
        badge.getElement().getThemeList().add("badge");

        switch (reservation.getStatut().name()) {
            case "CONFIRMEE" -> badge.getElement().getThemeList().add("success");
            case "EN_ATTENTE" -> badge.getElement().getThemeList().add("contrast");
            case "ANNULEE" -> badge.getElement().getThemeList().add("error");
        }
        return badge;
    }

    private Component createActions(ReservationEntity reservation) {
        // Bouton Détails (Redirection vers l'événement)
        Button detailBtn = new Button("Détails", VaadinIcon.EYE.create(), e -> {
            Long eventId = reservation.getEvenement().getId();
            getUI().ifPresent(ui -> ui.navigate("event/" + eventId));
        });
        detailBtn.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY);

        // Bouton Annuler (Conditionnel)
        Button cancelBtn = new Button("Annuler", VaadinIcon.CLOSE.create(), e -> handleCancel(reservation));
        cancelBtn.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);

        // On ne permet l'annulation que si ce n'est pas déjà annulé
        cancelBtn.setEnabled(!reservation.getStatut().name().equals("ANNULEE"));

        // Regroupement dans un layout horizontal
        HorizontalLayout actions = new HorizontalLayout(detailBtn, cancelBtn);
        actions.setSpacing(true);
        return actions;
    }

    private void handleCancel(ReservationEntity reservation) {
        try {
            reservationService.cancelReservation(reservation.getId());
            Notification.show("Réservation annulée avec succès", 3000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            updateList(); // Rafraîchir la grille
        } catch (Exception ex) {
            Notification.show("Impossible d'annuler : " + ex.getMessage(), 5000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private void updateList() {
        // 1. On récupère la liste brute
        allReservations = reservationService.findByUser(currentUser);

        if (allReservations == null) return;

        // 2. On récupère les valeurs des filtres
        String searchValue = searchField.getValue();
        String filterValue = statusFilter.getValue();

        List<ReservationEntity> filteredList = allReservations.stream()
                .filter(r -> {
                    // Filtre de recherche : on vérifie si l'ID contient la saisie
                    boolean matchesSearch = searchField.isEmpty() ||
                            String.valueOf(r.getCodeReservation()).contains(searchValue);

                    // Filtre de statut : ON COMPARE DES STRINGS (.name())
                    // Ou on vérifie si c'est "Tous"
                    boolean matchesStatus = filterValue == null ||
                            filterValue.equals("Tous") ||
                            r.getStatut().name().equals(filterValue);

                    return matchesSearch && matchesStatus;
                })
                .collect(Collectors.toList());

        // 3. Mise à jour de la grille
        grid.setItems(filteredList);
    }
}