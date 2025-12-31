package com.MyEvent.User.ui.AdminViews;

import com.MyEvent.Reservation.ReservationEntity;
import com.MyEvent.Reservation.ReservationRepository;
import com.MyEvent.base.ui.MainLayout;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.select.SelectVariant;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;

import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Route(value = "admin/reservations", layout = MainLayout.class)
@PageTitle("Gestion des Réservations | Admin")
@RolesAllowed("ADMIN")
public class AllReservationsView extends VerticalLayout {

    private final ReservationRepository reservationRepository;
    private final Grid<ReservationEntity> grid = new Grid<>(ReservationEntity.class, false);
    private final TextField searchField = new TextField();
    private final ComboBox<ReservationEntity.StatutResa> statusFilter = new ComboBox<>();
    private final Button exportBtn = new Button("Exporter CSV", VaadinIcon.DOWNLOAD.create());

    // Stats
    private final Span totalAmountSpan = new Span();
    private final Span totalResasSpan = new Span();

    public AllReservationsView(ReservationRepository reservationRepository) {
        this.reservationRepository = reservationRepository;
        setSizeFull();
        setPadding(true);

        add(new H2("Gestion Globale des Réservations"), createStatsHeader(), createFilterBar(), grid);
        configureGrid();
        updateList();
    }

    private Component createStatsHeader() {
        HorizontalLayout layout = new HorizontalLayout();
        layout.setWidthFull();
        layout.getStyle().set("flex-wrap", "wrap");

        Div cardAmount = createStatCard("Chiffre d'Affaires Global", totalAmountSpan, "var(--lumo-primary-text-color)");
        Div cardTotal = createStatCard("Total Réservations", totalResasSpan, "var(--lumo-success-text-color)");

        layout.add(cardAmount, cardTotal);
        return layout;
    }

    private Div createStatCard(String title, Span value, String color) {
        Div card = new Div(new Span(title), value);
        card.getStyle()
                .set("background", "white")
                .set("padding", "15px")
                .set("border-radius", "8px")
                .set("box-shadow", "0 2px 4px rgba(0,0,0,0.1)")
                .set("flex", "1 1 200px")
                .set("display", "flex")
                .set("flex-direction", "column")
                .set("align-items", "center");
        value.getStyle().set("font-size", "1.5em").set("font-weight", "bold").set("color", color);
        return card;
    }

    private Component createFilterBar() {
        searchField.setPlaceholder("Code, Client ou Événement...");
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> updateList());
        searchField.getStyle().set("flex", "2 1 300px");

        statusFilter.setPlaceholder("Filtrer par statut");
        statusFilter.setItems(Arrays.stream(ReservationEntity.StatutResa.values()).collect(Collectors.toList()));
        statusFilter.setClearButtonVisible(true);
        statusFilter.addValueChangeListener(e -> updateList());

        exportBtn.addThemeVariants(ButtonVariant.LUMO_SUCCESS);

        HorizontalLayout bar = new HorizontalLayout(searchField, statusFilter, exportBtn);
        bar.setWidthFull();
        bar.getStyle().set("flex-wrap", "wrap");
        bar.setAlignItems(Alignment.BASELINE);
        return bar;
    }

    private void configureGrid() {
        grid.setSizeFull();
        grid.addColumn(ReservationEntity::getCodeReservation).setHeader("Code").setSortable(true);
        grid.addColumn(r -> r.getUtilisateur().getNom() + " " + r.getUtilisateur().getPrenom()).setHeader("Client");
        grid.addColumn(r -> r.getEvenement().getTitre()).setHeader("Événement");
        grid.addColumn(r -> String.format("%.2f DH", r.getMontantTotal())).setHeader("Montant");

        // Utilisation du Select pour le changement de statut
        grid.addComponentColumn(this::createStatusSelect).setHeader("Statut (Modifier)").setAutoWidth(true);

        grid.addColumn(r -> r.getDateReservation().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")))
                .setHeader("Date");

        grid.setMinHeight("50vh");
    }

    private Component createStatusSelect(ReservationEntity reservation) {
        Select<ReservationEntity.StatutResa> select = new Select<>();
        select.setItems(Arrays.stream(ReservationEntity.StatutResa.values()).collect(Collectors.toList()));
        select.setValue(reservation.getStatut());
        select.addThemeVariants(SelectVariant.LUMO_SMALL);

        select.addValueChangeListener(e -> {
            if (e.getValue() != null && e.getValue() != reservation.getStatut()) {
                reservation.setStatut(e.getValue());
                reservationRepository.save(reservation);
                updateList();
                Notification.show("Statut mis à jour");
            }
        });
        return select;
    }

    private void updateList() {
        List<ReservationEntity> all = reservationRepository.findAll().stream()
                .filter(r -> matchesSearch(r))
                .filter(r -> statusFilter.getValue() == null || r.getStatut() == statusFilter.getValue())
                .collect(Collectors.toList());

        grid.setItems(all);
        updateStats(all);
        prepareExport(all);
    }

    private boolean matchesSearch(ReservationEntity r) {
        String searchTerm = searchField.getValue().toLowerCase();
        return searchTerm.isEmpty() ||
                r.getCodeReservation().toLowerCase().contains(searchTerm) ||
                r.getUtilisateur().getNom().toLowerCase().contains(searchTerm) ||
                r.getEvenement().getTitre().toLowerCase().contains(searchTerm);
    }

    private void updateStats(List<ReservationEntity> list) {
        double total = list.stream().mapToDouble(ReservationEntity::getMontantTotal).sum();
        totalAmountSpan.setText(String.format("%.2f DH", total));
        totalResasSpan.setText(String.valueOf(list.size()));
    }

    private void prepareExport(List<ReservationEntity> data) {
        StringBuilder sb = new StringBuilder();
        sb.append("Code;Client;Evenement;Montant;Statut;Date\\n");
        for (ReservationEntity r : data) {
            sb.append(r.getCodeReservation()).append(";")
                    .append(r.getUtilisateur().getNom()).append(";")
                    .append(r.getEvenement().getTitre()).append(";")
                    .append(r.getMontantTotal()).append(";")
                    .append(r.getStatut().name()).append(";")
                    .append(r.getDateReservation().toString()).append("\\n");
        }

        String safeCsv = sb.toString().replace("'", "\\'");
        exportBtn.getElement().executeJs(
                "this.onclick = function() {" +
                        "  var blob = new Blob(['" + safeCsv + "'], {type: 'text/csv;charset=utf-8;'});" +
                        "  var link = document.createElement('a');" +
                        "  link.href = window.URL.createObjectURL(blob);" +
                        "  link.setAttribute('download', 'all_reservations.csv');" +
                        "  link.click();" +
                        "};"
        );
    }
}