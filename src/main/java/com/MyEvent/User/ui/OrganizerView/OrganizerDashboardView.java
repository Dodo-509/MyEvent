package com.MyEvent.User.ui.OrganizerView;

import com.MyEvent.Event.EventEntity;
import com.MyEvent.Event.EventService;
import com.MyEvent.Reservation.ReservationRepository;
import com.MyEvent.User.UserEntity;
import com.MyEvent.User.UserService;
import com.MyEvent.base.ui.MainLayout;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;
import jakarta.annotation.security.RolesAllowed;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Route(value = "organizer/dashboard", layout = MainLayout.class)
@PageTitle("Tableau de bord Organisateur | MyEvent")
@RolesAllowed("ORGANIZER")
public class OrganizerDashboardView extends VerticalLayout {

    private final EventService eventService;
    private final ReservationRepository reservationRepository;
    private final UserEntity currentOrganizer;
    private final List<EventEntity> myAllEvents;

    public OrganizerDashboardView(UserService userService, EventService eventService, ReservationRepository reservationRepository) {
        this.eventService = eventService;
        this.reservationRepository = reservationRepository;

        // 1. Récupération de l'organisateur connecté
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        this.currentOrganizer = userService.findByEmail(email).orElseThrow();

        // 2. Chargement de TOUS ses événements pour calculs
        this.myAllEvents = eventService.findAll().stream()
                .filter(e -> e.getOrganisateur() != null && e.getOrganisateur().getId().equals(currentOrganizer.getId()))
                .collect(Collectors.toList());

        setSizeFull();
        setPadding(true);
        getStyle().set("background-color", "var(--lumo-contrast-5pct)");

        // --- STRUCTURE DE LA PAGE ---
        add(createHeader());
        add(createStatsRow());       // Stats dynamiques par Enum + Revenu

        // SECTION A : Liste rapide (10 derniers)
        add(new H3("A. Aperçu rapide (10 derniers événements créés)"));
        add(createRecentEventsSection());

        // SECTION B : Tableau de bord complet
        Button myEventsBtn = new Button("Voir tout");
        myEventsBtn.addClickListener(
                e ->{
                    UI.getCurrent().navigate(
                            "/organizer/events"
                    );
                }
        );
        add(new H3("B. Gestion et Performance de tous les événements"), myEventsBtn);
        add(createDetailedTableSection());
    }

    private Component createHeader() {
        HorizontalLayout layout = new HorizontalLayout(
                new H2("Espace Organisateur"),
                new Button("Créer un événement", VaadinIcon.PLUS.create(),
                        e -> getUI().ifPresent(ui -> ui.navigate("organizer/event/new")))
        );
        layout.setWidthFull();
        layout.setJustifyContentMode(JustifyContentMode.BETWEEN);
        layout.setAlignItems(Alignment.CENTER);
        return layout;
    }

    private Component createStatsRow() {
        FlexLayout layout = new FlexLayout();
        layout.setWidthFull();
        layout.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        layout.getStyle().set("gap", "15px");

        // Revenu Total Réel via Repository
        Double rev = reservationRepository.calculateTotalRevenueByOrganizer(currentOrganizer.getId());
        double totalRevenue = rev != null ? rev : 0.0;

        layout.add(createStatCard("Revenu Global", String.format("%.2f DH", totalRevenue), VaadinIcon.MONEY, "gold"));
        layout.add(createStatCard("Total événement", String.valueOf(myAllEvents.stream().count()), VaadinIcon.CHART_GRID, "var(--lumo-primary-color)"));

        // Stats dynamiques basées sur l'ENUM de l'entité
        for (EventEntity.StatusEvent status : EventEntity.StatusEvent.values()) {
            long count = myAllEvents.stream().filter(e -> e.getStatut() == status).count();
            layout.add(createStatCard(status.name(), String.valueOf(count), VaadinIcon.CHART_GRID, "var(--lumo-primary-color)"));
        }

        return layout;
    }

    private Component createStatCard(String title, String value, VaadinIcon icon, String color) {
        HorizontalLayout card = new HorizontalLayout();
        card.getStyle().set("background", "white").set("border-radius", "12px").set("padding", "20px");
        card.getElement().getStyle().set("flex", "1 1 200px");
        card.setAlignItems(Alignment.CENTER);

        var i = icon.create();
        i.getStyle().set("color", color);
        i.setSize("2em");

        VerticalLayout v = new VerticalLayout(new Span(title), new H4(value));
        v.setPadding(false); v.setSpacing(false);
        card.add(i, v);
        return card;
    }

    // --- SECTION A : LISTE RAPIDE ---
    private Component createRecentEventsSection() {
        VerticalLayout container = new VerticalLayout();
        container.getStyle().set("background", "white").set("border-radius", "12px").set("padding", "10px");
        container.setSpacing(false);

        List<EventEntity> recent = myAllEvents.stream()
                .sorted((e1, e2) -> e2.getDateCreation().compareTo(e1.getDateCreation()))
                .limit(10)
                .toList();

        if (recent.isEmpty()) container.add(new Span("Aucun événement."));

        for (EventEntity e : recent) {
            FlexLayout row = new FlexLayout();
            row.setWidthFull();
            row.setFlexWrap(FlexLayout.FlexWrap.WRAP);
            row.getStyle().set("padding", "10px").set("border-bottom", "1px solid #eee");

            Span title = new Span(e.getTitre());
            title.getStyle().set("font-weight", "600").set("flex", "1 1 200px");

            Span dateDebut = new Span(e.getDateDebut().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")));
            dateDebut.getStyle().set("margin-right", "20px");

            Span date = new Span("Créé le : " + e.getDateCreation().format(DateTimeFormatter.ofPattern("dd/MM/yy")));
            date.getStyle().set("color", "gray").set("flex", "1 1 150px");

            Span status = new Span(e.getStatut().name());
            status.getElement().getThemeList().add("badge");

            row.add(title,dateDebut, date, status);
            container.add(row);
        }
        return container;
    }

    // --- SECTION B : TABLEAU DÉTAILLÉ ---
    private Component createDetailedTableSection() {
        Grid<EventEntity> grid = new Grid<>(EventEntity.class, false);
        grid.setItems(myAllEvents);
        grid.setAllRowsVisible(true);
        grid.getStyle().set("background", "white").set("border-radius", "12px");

        grid.addColumn(EventEntity::getTitre).setHeader("Nom").setAutoWidth(true).setSortable(true);
        grid.addColumn(e -> e.getStatut().name()).setHeader("Statut");
        grid.addColumn(e -> e.getDateDebut().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"))).setHeader("Date début");
        grid.addColumn(e -> e.getDateFin().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"))).setHeader("Date fin");

        // Réservations (Nombre de places via repo)
        grid.addColumn(e -> {
            Integer count = reservationRepository.sumPlacesByEvenementId(e.getId());
            return (count != null ? count : 0) + " / " + e.getCapaciteMax();
        }).setHeader("Places").setSortable(true);

        // Revenu par événement
        grid.addColumn(e -> {
            Double revenue = reservationRepository.calculateTotalRevenueByEvenement_Id(e.getId());
            return String.format("%.2f DH", revenue != null ? revenue : 0.0);
        }).setHeader("Revenu").setSortable(true);

        grid.addComponentColumn(e -> {
            Button edit = new Button("Gérer", ev -> getUI().ifPresent(ui -> ui.navigate("organizer/events/edit/" + e.getId())));
            edit.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_PRIMARY);
            return edit;
        }).setHeader("Action");

        return grid;
    }
}