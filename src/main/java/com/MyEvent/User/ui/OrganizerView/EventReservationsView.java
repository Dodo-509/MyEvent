package com.MyEvent.User.ui.OrganizerView;

import com.MyEvent.Event.EventEntity;
import com.MyEvent.Event.EventService;
import com.MyEvent.Reservation.ReservationEntity;
import com.MyEvent.Reservation.ReservationRepository;
import com.MyEvent.User.UserEntity;
import com.MyEvent.User.UserService;
import com.MyEvent.base.ui.MainLayout;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;
import org.springframework.security.core.context.SecurityContextHolder;

import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

@Route(value = "organizer/event/:eventID/reservations", layout = MainLayout.class)
@PageTitle("Gestion des Réservations | MyEvent")
@RolesAllowed("ORGANIZER")
public class EventReservationsView extends VerticalLayout implements BeforeEnterObserver {

    private final EventService eventService;
    private final ReservationRepository reservationRepository;
    private final UserService userService;

    private EventEntity currentEvent;

    // Composants UI
    private final Grid<ReservationEntity> grid = new Grid<>(ReservationEntity.class, false);
    private final TextField searchField = new TextField();
    private final ComboBox<ReservationEntity.StatutResa> statusFilter = new ComboBox<>();
    private Anchor exportAnchor; // Lien invisible pour le téléchargement

    // Stats UI
    private final Span statTotal = new Span("-");
    private final Span statPlaces = new Span("-");
    private final Span statRevenue = new Span("-");

    public EventReservationsView(EventService eventService, ReservationRepository reservationRepository, UserService userService) {
        this.eventService = eventService;
        this.reservationRepository = reservationRepository;
        this.userService = userService;

        setSizeFull();
        setSpacing(true);
        setPadding(true);

        add(createHeader());
        add(createStatsPanel());
        add(createFilterBar()); // Contient maintenant l'export fonctionnel
        add(grid);

        configureGrid();
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        String eventIdStr = event.getRouteParameters().get("eventID").orElse(null);

        if (eventIdStr != null) {
            try {
                Long eventId = Long.parseLong(eventIdStr);
                EventEntity targetEvent = eventService.findById(eventId).orElse(null);

                if (targetEvent == null) {
                    Notification.show("Événement introuvable").addThemeVariants(NotificationVariant.LUMO_ERROR);
                    event.forwardTo("organizer/events");
                    return;
                }

                String currentUserEmail = SecurityContextHolder.getContext().getAuthentication().getName();
                UserEntity currentUser = userService.findByEmail(currentUserEmail).orElseThrow();

                if (!targetEvent.getOrganisateur().getId().equals(currentUser.getId())) {
                    Notification.show("Accès refusé").addThemeVariants(NotificationVariant.LUMO_ERROR);
                    event.forwardTo("organizer/events");
                    return;
                }

                this.currentEvent = targetEvent;
                refreshData();

            } catch (NumberFormatException e) {
                event.forwardTo("organizer/events");
            }
        }
    }

    private void refreshData() {
        if (currentEvent == null) return;

        List<ReservationEntity> allResas = reservationRepository.findAll().stream()
                .filter(r -> r.getEvenement().getId().equals(currentEvent.getId()))
                .collect(Collectors.toList());

        // Mise à jour Stats
        statTotal.setText(String.valueOf(allResas.size()));
        int placesOccupied = allResas.stream()
                .filter(r -> r.getStatut() == ReservationEntity.StatutResa.CONFIRMEE)
                .mapToInt(ReservationEntity::getNombrePlaces).sum();
        statPlaces.setText(placesOccupied + " / " + currentEvent.getCapaciteMax());

        Double revenue = reservationRepository.calculateTotalRevenueByEvenement_Id(currentEvent.getId());
        statRevenue.setText(String.format("%.2f DH", revenue != null ? revenue : 0.0));

        // Mise à jour Grille + Mise à jour du lien CSV
        updateGridAndCsv(allResas);
    }

    private Component createHeader() {
        HorizontalLayout header = new HorizontalLayout();
        header.setWidthFull();
        header.setAlignItems(Alignment.CENTER);
        header.getStyle().set("justify-content", "space-between");

        H2 title = new H2("Réservations");
        Button backBtn = new Button("Retour", VaadinIcon.ARROW_LEFT.create(),
                e -> getUI().ifPresent(ui -> ui.navigate("organizer/events")));
        backBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        header.add(title, backBtn);
        return header;
    }

    private Component createStatsPanel() {
        HorizontalLayout layout = new HorizontalLayout();
        layout.setWidthFull();
        layout.getStyle().set("flex-wrap", "wrap");
        layout.setSpacing(true);

        layout.add(createCard("Total Commandes", statTotal, "var(--lumo-primary-text-color)"));
        layout.add(createCard("Remplissage", statPlaces, "var(--lumo-success-text-color)"));
        layout.add(createCard("Revenu Généré", statRevenue, "#f39c12"));

        return layout;
    }

    private Component createCard(String title, Span valueSpan, String color) {
        VerticalLayout card = new VerticalLayout(new Span(title), valueSpan);
        card.getStyle().set("background", "white").set("border-radius", "10px")
                .set("box-shadow", "0 2px 5px rgba(0,0,0,0.05)").set("padding", "15px")
                .set("flex", "1 1 200px");
        card.setAlignItems(Alignment.CENTER);
        card.setSpacing(false);
        valueSpan.getStyle().set("font-size", "1.4em").set("font-weight", "bold").set("color", color);
        return card;
    }

    private Component createFilterBar() {
        searchField.setPlaceholder("Rechercher...");
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> refreshData());
        searchField.getStyle().set("flex", "1 1 250px");

        statusFilter.setPlaceholder("Statut");
        statusFilter.setItems(ReservationEntity.StatutResa.values());
        statusFilter.setClearButtonVisible(true);
        statusFilter.addValueChangeListener(e -> refreshData());
        statusFilter.getStyle().set("flex", "1 1 200px");

        // --- CONFIGURATION EXPORT CSV ---
        Button exportBtn = new Button("Exporter CSV", VaadinIcon.DOWNLOAD.create());
        exportBtn.addThemeVariants(ButtonVariant.LUMO_SUCCESS);

        // On enveloppe le bouton dans un Anchor (lien de téléchargement)
        // La ressource sera définie dynamiquement dans updateGridAndCsv
        exportAnchor = new Anchor();
        exportAnchor.getElement().setAttribute("download", "reservations.csv"); // Force le nom du fichier
        exportAnchor.add(new Button("Exporter CSV", VaadinIcon.DOWNLOAD.create()));

        HorizontalLayout bar = new HorizontalLayout(searchField, statusFilter, exportAnchor);
        bar.setWidthFull();
        bar.getStyle().set("flex-wrap", "wrap");
        bar.setAlignItems(Alignment.BASELINE);
        return bar;
    }

    private void configureGrid() {
        grid.setSizeFull();
        grid.addColumn(ReservationEntity::getCodeReservation).setHeader("Code").setAutoWidth(true).setSortable(true);
        grid.addColumn(r -> r.getUtilisateur().getNom() + " " + r.getUtilisateur().getPrenom())
                .setHeader("Client").setAutoWidth(true).setSortable(true);
        grid.addColumn(ReservationEntity::getNombrePlaces).setHeader("Places").setAutoWidth(true);
        grid.addColumn(r -> String.format("%.2f DH", r.getMontantTotal())).setHeader("Montant").setSortable(true);
        grid.addComponentColumn(this::createStatusBadge).setHeader("Statut").setAutoWidth(true);

        // --- ACTIONS (Confirmation / Annulation) ---
        grid.addComponentColumn(this::createActionButtons)
                .setHeader("Actions").setFrozenToEnd(true).setAutoWidth(true);
        grid.setMinHeight("50vh");
    }

    private Component createStatusBadge(ReservationEntity r) {
        Span badge = new Span(r.getStatut().name());
        badge.getElement().getThemeList().add("badge");
        if (r.getStatut() == ReservationEntity.StatutResa.CONFIRMEE) badge.getElement().getThemeList().add("success");
        if (r.getStatut() == ReservationEntity.StatutResa.ANNULEE) badge.getElement().getThemeList().add("error");
        return badge;
    }

    private Component createActionButtons(ReservationEntity reservation) {
        HorizontalLayout actions = new HorizontalLayout();

        // 1. Bouton CONFIRMER (Uniquement si EN_ATTENTE ou ANNULEE)
        if (reservation.getStatut() != ReservationEntity.StatutResa.CONFIRMEE) {
            Button confirmBtn = new Button(VaadinIcon.CHECK.create(), e -> {
                reservation.setStatut(ReservationEntity.StatutResa.CONFIRMEE);
                reservationRepository.save(reservation);
                refreshData();
                Notification.show("Réservation confirmée !").addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            });
            confirmBtn.addThemeVariants(ButtonVariant.LUMO_SUCCESS, ButtonVariant.LUMO_SMALL);
            confirmBtn.setTooltipText("Confirmer la réservation");
            actions.add(confirmBtn);
        }

        // 2. Bouton ANNULER (Uniquement si pas déjà ANNULEE)
        if (reservation.getStatut() != ReservationEntity.StatutResa.ANNULEE) {
            Button cancelBtn = new Button(VaadinIcon.CLOSE.create(), e -> {
                reservation.setStatut(ReservationEntity.StatutResa.ANNULEE);
                reservationRepository.save(reservation);
                refreshData();
                Notification.show("Réservation annulée.").addThemeVariants(NotificationVariant.LUMO_CONTRAST);
            });
            cancelBtn.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
            cancelBtn.setTooltipText("Annuler la réservation");
            actions.add(cancelBtn);
        }

        return actions;
    }

    private void updateGridAndCsv(List<ReservationEntity> allData) {
        // 1. Filtrage (rapide en Java)
        List<ReservationEntity> filtered = allData.stream()
                .filter(r -> statusFilter.getValue() == null || r.getStatut() == statusFilter.getValue())
                .filter(r -> searchField.getValue().isEmpty() ||
                        r.getCodeReservation().toLowerCase().contains(searchField.getValue().toLowerCase()) ||
                        r.getUtilisateur().getNom().toLowerCase().contains(searchField.getValue().toLowerCase()))
                .collect(Collectors.toList());

        grid.setItems(filtered);

        // 2. Préparation du contenu CSV (String simple)
        StringBuilder sb = new StringBuilder();
        sb.append("Code;Client;Email;Places;Montant;Statut\\n");

        for (ReservationEntity r : filtered) {
            sb.append(r.getCodeReservation()).append(";")
                    .append(r.getUtilisateur().getNom()).append(" ").append(r.getUtilisateur().getPrenom()).append(";")
                    .append(r.getUtilisateur().getEmail()).append(";")
                    .append(r.getNombrePlaces()).append(";")
                    .append(r.getMontantTotal()).append(";")
                    .append(r.getStatut().name()).append("\\n");
        }

        // 3. EXPORT VIA JAVASCRIPT (Ultra rapide)
        // On nettoie la chaîne pour éviter les erreurs JS (on remplace les simples quotes)
        String safeCsv = sb.toString().replace("'", "\\'");

        // Au lieu d'un lien direct, on déclenche un petit script au clic
        exportAnchor.setHref("javascript:void(0)");
        exportAnchor.getElement().executeJs(
                "this.onclick = function() {" +
                        "  var blob = new Blob(['" + safeCsv + "'], {type: 'text/csv;charset=utf-8;'});" +
                        "  var link = document.createElement('a');" +
                        "  link.href = window.URL.createObjectURL(blob);" +
                        "  link.setAttribute('download', 'reservations.csv');" +
                        "  document.body.appendChild(link);" +
                        "  link.click();" +
                        "  document.body.removeChild(link);" +
                        "};"
        );
    }
}