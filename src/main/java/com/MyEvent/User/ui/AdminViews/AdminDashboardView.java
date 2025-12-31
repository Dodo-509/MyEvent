package com.MyEvent.User.ui.AdminViews;

import com.MyEvent.Event.EventEntity;
import com.MyEvent.Event.EventService;
import com.MyEvent.Reservation.ReservationRepository;
import com.MyEvent.User.UserEntity;
import com.MyEvent.User.UserService;
import com.MyEvent.base.ui.MainLayout;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;

import java.util.Map;
import java.util.stream.Collectors;

@Route(value = "admin/dashboard", layout = MainLayout.class)
@PageTitle("Tableau de Bord Admin | MyEvent")
@RolesAllowed("ADMIN")
public class AdminDashboardView extends VerticalLayout {

    private final UserService userService;
    private final EventService eventService;
    private final ReservationRepository reservationRepository;

    public AdminDashboardView(UserService userService, EventService eventService, ReservationRepository reservationRepository) {
        this.userService = userService;
        this.eventService = eventService;
        this.reservationRepository = reservationRepository;

        setSizeFull();
        setSpacing(true);
        setPadding(true);
        getStyle().set("background-color", "var(--lumo-contrast-5pct)");

        add(new H2("Vue d'ensemble de la plateforme"));
        // 1. AJOUT DES BOUTONS DE NAVIGATION RAPIDE
        add(createQuickActionsBar());

        // Conteneur principal responsive
        Div dashboardGrid = new Div();
        dashboardGrid.setWidthFull();
        dashboardGrid.getStyle()
                .set("display", "grid")
                .set("grid-template-columns", "repeat(auto-fit, minmax(300px, 1fr))")
                .set("gap", "20px");

        dashboardGrid.add(createUsersCard());
        dashboardGrid.add(createEventsCard());
        dashboardGrid.add(createGlobalStatsCard());

        add(dashboardGrid);
    }
    private Component createQuickActionsBar() {
        HorizontalLayout layout = new HorizontalLayout();
        layout.setWidthFull();
        layout.getStyle().set("flex-wrap", "wrap"); // Responsivité
        layout.setPadding(false);

        // Bouton vers Gestion Utilisateurs
        Button manageUsers = new Button("Gérer Utilisateurs", VaadinIcon.USERS.create(),
                e -> getUI().ifPresent(ui -> ui.navigate("admin/users")));
        manageUsers.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        manageUsers.getStyle().set("flex", "1 1 200px");

        // Bouton vers Gestion Événements
        Button manageEvents = new Button("Gérer Événements", VaadinIcon.CALENDAR.create(),
                e -> getUI().ifPresent(ui -> ui.navigate("admin/events")));
        manageEvents.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        manageEvents.getStyle().set("flex", "1 1 200px");

        // Bouton vers Gestion Réservations
        Button manageResas = new Button("Gérer Réservations", VaadinIcon.TICKET.create(),
                e -> getUI().ifPresent(ui -> ui.navigate("admin/reservations")));
        manageResas.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        manageResas.getStyle().set("flex", "1 1 200px");

        layout.add(manageUsers, manageEvents, manageResas);
        return layout;
    }

    private Component createUsersCard() {
        VerticalLayout card = createStyledCard("Utilisateurs", VaadinIcon.USERS);

        var allUsers = userService.findAll();
        Map<UserEntity.Role, Long> usersByRole = allUsers.stream()
                .collect(Collectors.groupingBy(UserEntity::getRole, Collectors.counting()));

        card.add(createStatLine("Total inscrits", String.valueOf(allUsers.size()), "bold"));
        card.add(createStatLine("Organisateurs", String.valueOf(usersByRole.getOrDefault(UserEntity.Role.ORGANIZER, 0L)), null));
        card.add(createStatLine("Clients", String.valueOf(usersByRole.getOrDefault(UserEntity.Role.CLIENT, 0L)), null));

        return card;
    }

    private Component createEventsCard() {
        VerticalLayout card = createStyledCard("Événements", VaadinIcon.CALENDAR);

        var allEvents = eventService.findAll();
        Map<EventEntity.StatusEvent, Long> eventsByStatus = allEvents.stream()
                .collect(Collectors.groupingBy(EventEntity::getStatut, Collectors.counting()));

        // Ligne de total en gras
        card.add(createStatLine("Total événements", String.valueOf(allEvents.size()), "bold"));

        // Boucle dynamique sur les statuts de l'Enum
        for (EventEntity.StatusEvent status : EventEntity.StatusEvent.values()) {
            String count = String.valueOf(eventsByStatus.getOrDefault(status, 0L));

            // Détermination de la couleur selon tes critères
            String color = switch (status) {
                case PUBLIE -> "var(--lumo-success-text-color)";
                case BROUILLON -> "var(--lumo-secondary-text-color)";
                case ANNULE -> "var(--lumo-error-text-color)";
                case TERMINE -> "var(--lumo-primary-text-color)";
                default -> "var(--lumo-body-text-color)";
            };

            // Utilisation du nom du statut comme libellé
            card.add(createStatLine(status.name(), count, color));
        }

        return card;
    }

    private Component createGlobalStatsCard() {
        VerticalLayout card = createStyledCard("Finance & Réservations", VaadinIcon.CHART_LINE);

        long totalResas = reservationRepository.count();
        // Somme de tous les revenus de la plateforme
        Double revenue = reservationRepository.findAll().stream()
                .mapToDouble(r -> r.getMontantTotal() != null ? r.getMontantTotal() : 0.0)
                .sum();

        card.add(createStatLine("Réservations totales", String.valueOf(totalResas), "bold"));

        Span revenueSpan = new Span(String.format("%.2f DH", revenue));
        revenueSpan.getStyle()
                .set("font-size", "1.8em")
                .set("color", "var(--lumo-primary-color)")
                .set("margin-top", "10px")
                .set("font-weight", "800");

        card.add(new Span("Revenus globaux plateforme"), revenueSpan);

        return card;
    }

    private VerticalLayout createStyledCard(String title, VaadinIcon icon) {
        VerticalLayout card = new VerticalLayout();
        card.getStyle()
                .set("background", "white")
                .set("border-radius", "12px")
                .set("box-shadow", "0 4px 6px rgba(0,0,0,0.05)")
                .set("padding", "20px");

        HorizontalLayout header = new HorizontalLayout(icon.create(), new Span(title));
        header.setAlignItems(Alignment.CENTER);
        header.getStyle().set("color", "var(--lumo-primary-color)").set("font-weight", "bold");

        card.add(header);
        return card;
    }

    private HorizontalLayout createStatLine(String label, String value, String colorOrWeight) {
        HorizontalLayout line = new HorizontalLayout(new Span(label), new Span(value));
        line.setWidthFull();
        line.getStyle().set("justify-content", "space-between").set("border-bottom", "1px solid var(--lumo-contrast-10pct)");

        if ("bold".equals(colorOrWeight)) {
            line.getStyle().set("font-weight", "bold");
        } else if (colorOrWeight != null) {
            line.getStyle().set("color", colorOrWeight).set("font-weight", "600");
        }

        return line;
    }
}