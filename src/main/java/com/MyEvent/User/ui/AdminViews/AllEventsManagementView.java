package com.MyEvent.User.ui.AdminViews;

import com.MyEvent.Event.EventEntity;
import com.MyEvent.Event.EventRepository;
import com.MyEvent.base.ui.MainLayout;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.stream.Collectors;

@Route(value = "admin/events", layout = MainLayout.class)
@PageTitle("Gestion Globale des Événements | MyEvent")
@RolesAllowed("ADMIN")
public class AllEventsManagementView extends VerticalLayout {

    private final EventRepository eventRepository;
    private final Grid<EventEntity> grid = new Grid<>(EventEntity.class, false);
    private final TextField searchField = new TextField();
    private final ComboBox<EventEntity.StatusEvent> statusFilter = new ComboBox<>();

    public AllEventsManagementView(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
        setSizeFull();
        setPadding(true);

        add(new H2("Administration des Événements"), createFilterBar(), grid);
        configureGrid();
        updateList();
    }

    private Component createFilterBar() {
        searchField.setPlaceholder("Titre ou organisateur...");
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> updateList());
        searchField.getStyle().set("flex", "2 1 300px");

        // Utilisation d'un stream pour l'Enum
        statusFilter.setPlaceholder("Filtrer par statut");
        statusFilter.setItems(Arrays.stream(EventEntity.StatusEvent.values()).collect(Collectors.toList()));
        statusFilter.setClearButtonVisible(true);
        statusFilter.addValueChangeListener(e -> updateList());
        statusFilter.getStyle().set("flex", "1 1 200px");

        HorizontalLayout filterBar = new HorizontalLayout(searchField, statusFilter);
        filterBar.setWidthFull();
        filterBar.getStyle().set("flex-wrap", "wrap");
        return filterBar;
    }

    private void configureGrid() {
        grid.setSizeFull();

        grid.addColumn(EventEntity::getTitre).setHeader("Titre").setSortable(true).setResizable(true);

        grid.addColumn(event -> event.getOrganisateur() != null ?
                        event.getOrganisateur().getNom() + " " + event.getOrganisateur().getPrenom() : "N/A")
                .setHeader("Organisateur").setAutoWidth(true);

        grid.addColumn(event -> event.getDateDebut() != null ?
                        event.getDateDebut().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) : "-")
                .setHeader("Date").setAutoWidth(true);

        // Remplacement des badges par des Selects pour changer le statut (Action Publier/Annuler incluse)
        grid.addComponentColumn(this::createStatusSelect).setHeader("Statut (Modifier)").setAutoWidth(true);

        grid.addComponentColumn(this::createActionButtons).setHeader("Actions").setAutoWidth(true);
    }

    private Component createStatusSelect(EventEntity event) {
        Select<EventEntity.StatusEvent> select = new Select<>();
        // Stream pour charger les options
        select.setItems(Arrays.stream(EventEntity.StatusEvent.values()).collect(Collectors.toList()));
        select.setValue(event.getStatut());

        select.addValueChangeListener(e -> {
            if (e.getValue() != null && e.getValue() != event.getStatut()) {
                event.setStatut(e.getValue());
                eventRepository.save(event);
                Notification.show("Statut mis à jour en " + e.getValue());
                updateList();
            }
        });
        return select;
    }

    private Component createActionButtons(EventEntity event) {
        HorizontalLayout actions = new HorizontalLayout();

        // 1. VOIR
        Button viewBtn = new Button(VaadinIcon.EYE.create(), e ->
                getUI().ifPresent(ui -> ui.navigate("event/" + event.getId())));
        viewBtn.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY);

        // 2. MODIFIER (Alias admin)
        Button editBtn = new Button(VaadinIcon.EDIT.create(), e ->
                getUI().ifPresent(ui -> ui.navigate("admin/event/edit/" + event.getId())));
        editBtn.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY);

        // 3. SUPPRIMER (Avec gestion d'erreur pour les réservations)
        Button deleteBtn = new Button(VaadinIcon.TRASH.create(), e -> {
            try {
                eventRepository.delete(event);
                updateList();
                Notification.show("Événement supprimé");
            } catch (DataIntegrityViolationException ex) {
                Notification n = Notification.show("Impossible de supprimer : cet événement possède déjà des réservations.");
                n.addThemeVariants(NotificationVariant.LUMO_ERROR);
            } catch (Exception ex) {
                Notification.show("Une erreur est survenue lors de la suppression.");
            }
        });
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);

        actions.add(viewBtn, editBtn, deleteBtn);
        return actions;
    }

    private void updateList() {
        grid.setItems(eventRepository.findAll().stream()
                .filter(event -> searchField.getValue().isEmpty() ||
                        event.getTitre().toLowerCase().contains(searchField.getValue().toLowerCase()) ||
                        (event.getOrganisateur() != null &&
                                event.getOrganisateur().getNom().toLowerCase().contains(searchField.getValue().toLowerCase())))
                .filter(event -> statusFilter.getValue() == null || event.getStatut() == statusFilter.getValue())
                .collect(Collectors.toList()));
    }
}