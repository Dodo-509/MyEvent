package com.MyEvent.User.ui.ClientViews;

import com.MyEvent.Reservation.ReservationEntity;
import com.MyEvent.Reservation.ReservationService;
import com.MyEvent.User.UserEntity;
import com.MyEvent.User.UserService;
import com.MyEvent.base.ui.MainLayout;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import jakarta.annotation.security.PermitAll;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Route(value = "dashboard", layout = MainLayout.class)
@PageTitle("Tableau de bord | MyEvent")
@PermitAll
public class DashboardView extends VerticalLayout {

    private final UserService userService;
    private final ReservationService reservationService;
    private final UserEntity currentUser;

    public DashboardView(UserService userService, ReservationService reservationService) {
        this.userService = userService;
        this.reservationService = reservationService;

        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        this.currentUser = userService.findByEmail(email).orElseThrow();

        setSizeFull();
        setPadding(true);
        setSpacing(true);
        getStyle().set("background-color", "var(--lumo-contrast-5pct)");

        // 1. En-tête avec bouton Profil
        add(createHeader());

        // 2. Cartes de statistiques (Responsive)
        add(createResponsiveStatsGrid());

        // 3. Section centrale (Réservations à venir + Lien Liste)
        add(createUpcomingReservationsSection());
    }

    private Component createHeader() {
        HorizontalLayout header = new HorizontalLayout();
        header.setWidthFull();
        header.setAlignItems(Alignment.CENTER);
        header.setJustifyContentMode(JustifyContentMode.BETWEEN);
        header.getStyle().set("padding", "10px 0");

        H2 title = new H2("Tableau de bord");
        title.getStyle().set("margin", "0");

        Button profileBtn = new Button("Mon Profil", VaadinIcon.USER.create(),
                e -> getUI().ifPresent(ui -> ui.navigate("profile")));
        profileBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        header.add(title, profileBtn);
        return header;
    }

    private Component createResponsiveStatsGrid() {
        Map<String, Object> stats = userService.getUserStats(currentUser.getId());

        FlexLayout layout = new FlexLayout();
        layout.setWidthFull();
        layout.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        layout.getStyle().set("gap", "15px");

        layout.add(
                createStatCard("Mes Billets", stats.get("reservationsCount").toString(), VaadinIcon.TICKET, "#3582ff"),
                createStatCard("Total Dépensé", stats.get("totalSpent").toString() + " MAD", VaadinIcon.MONEY, "#28a745")
        );

        return layout;
    }

    private Component createStatCard(String title, String value, VaadinIcon icon, String color) {
        HorizontalLayout card = new HorizontalLayout();
        card.getStyle()
                .set("background", "white")
                .set("border-radius", "12px")
                .set("padding", "20px")
                .set("box-shadow", "0 2px 4px rgba(0,0,0,0.05)");
        card.getElement().getStyle().set("flex", "1 1 250px");
        card.setAlignItems(Alignment.CENTER);

        Icon i = icon.create();
        i.setColor(color);
        i.setSize("2.5em");

        VerticalLayout textLayout = new VerticalLayout(new Span(title), new H3(value));
        textLayout.setSpacing(false);
        textLayout.setPadding(false);

        card.add(i, textLayout);
        return card;
    }

    private Component createUpcomingReservationsSection() {
        VerticalLayout container = new VerticalLayout();
        container.getStyle().set("background", "white").set("border-radius", "12px").set("padding", "20px");
        container.setWidthFull();

        // En-tête de section avec bouton "Voir tout"
        HorizontalLayout sectionHeader = new HorizontalLayout();
        sectionHeader.setWidthFull();
        sectionHeader.setJustifyContentMode(JustifyContentMode.BETWEEN);
        sectionHeader.setAlignItems(Alignment.CENTER);

        H3 title = new H3("Mes réservations à venir");
        Button viewAllBtn = new Button("Voir tout", VaadinIcon.LIST.create(),
                e -> getUI().ifPresent(ui -> ui.navigate("my-reservations")));
        viewAllBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        sectionHeader.add(title, viewAllBtn);
        container.add(sectionHeader);

        // Liste des réservations (Filtre les confirmées)
        List<ReservationEntity> upcoming = reservationService.findByUser(currentUser).stream()
                .filter(r -> r.getStatut() == ReservationEntity.StatutResa.CONFIRMEE)
                .limit(3) // On n'affiche que les 3 prochaines sur le dashboard
                .collect(Collectors.toList());

        if (upcoming.isEmpty()) {
            container.add(new Paragraph("Aucune réservation à venir."));
        } else {
            for (ReservationEntity res : upcoming) {
                container.add(createReservationRow(res));
            }
        }

        return container;
    }

    private Component createReservationRow(ReservationEntity res) {
        // Layout responsive : s'empile verticalement sur mobile
        FlexLayout row = new FlexLayout();
        row.setWidthFull();
        row.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        row.getStyle()
                .set("border-bottom", "1px solid #eee")
                .set("padding", "15px 0")
                .set("gap", "15px");
        row.setAlignItems(Alignment.CENTER);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy à HH:mm");

        VerticalLayout eventInfo = new VerticalLayout(
                new Span(res.getEvenement().getTitre()),
                new Span(res.getEvenement().getDateDebut().format(formatter))
        );
        eventInfo.setSpacing(false);
        eventInfo.setPadding(false);
        eventInfo.getElement().getStyle().set("flex", "2 1 200px");

        Span price = new Span(res.getMontantTotal() + " MAD");
        price.getStyle().set("font-weight", "bold");
        price.getElement().getStyle().set("flex", "1 1 100px");

        Button detailBtn = new Button("Détails", e -> getUI().ifPresent(ui -> ui.navigate("event/" + res.getEvenement().getId())));
        detailBtn.addThemeVariants(ButtonVariant.LUMO_SMALL);

        row.add(eventInfo, price, detailBtn);
        return row;
    }
}