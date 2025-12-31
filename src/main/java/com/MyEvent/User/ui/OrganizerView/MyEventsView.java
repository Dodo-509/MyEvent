package com.MyEvent.User.ui.OrganizerView;

import com.MyEvent.Event.EventEntity;
import com.MyEvent.Event.EventService;
import com.MyEvent.Reservation.ReservationRepository;
import com.MyEvent.User.UserEntity;
import com.MyEvent.User.UserService;
import com.MyEvent.base.ui.MainLayout;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Route(value = "organizer/events", layout = MainLayout.class)
@PageTitle("Mes Événements | MyEvent")
@RolesAllowed("ORGANIZER")

public class MyEventsView extends VerticalLayout {

    private final EventService eventService;
    private final ReservationRepository reservationRepository;
    private final UserEntity currentOrganizer;

    private Grid<EventEntity> grid = new Grid<>(EventEntity.class, false);
    private TextField filterText = new TextField();
    private ComboBox<EventEntity.StatusEvent> statusFilter = new ComboBox<>("Statut");

    public MyEventsView(UserService userService, EventService eventService, ReservationRepository reservationRepository) {
        this.eventService = eventService;
        this.reservationRepository = reservationRepository;

        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        this.currentOrganizer = userService.findByEmail(email).orElseThrow();

        setSizeFull();
        setPadding(true);

        add(createHeader(), createFilterBar(), grid);

        configureGrid();
        updateList();
    }

    private Component createHeader() {
        HorizontalLayout header = new HorizontalLayout(
                new H2("Gestion des Événements"),
                new Button("Créer", VaadinIcon.PLUS.create(), e -> getUI().ifPresent(ui -> ui.navigate("organizer/event/new")))
        );
        header.setWidthFull();
        header.setAlignItems(Alignment.CENTER);
        header.setJustifyContentMode(JustifyContentMode.BETWEEN);
        return header;
    }

    private Component createFilterBar() {
        filterText.setPlaceholder("Filtrer par titre...");
        filterText.setClearButtonVisible(true);
        filterText.setValueChangeMode(ValueChangeMode.LAZY);
        filterText.addValueChangeListener(e -> updateList());

        statusFilter.setItems(EventEntity.StatusEvent.values());
        statusFilter.setPlaceholder("Tous les statuts");
        statusFilter.setClearButtonVisible(true);
        statusFilter.addValueChangeListener(e -> updateList());

        FlexLayout filterLayout = new FlexLayout(filterText, statusFilter);
        filterLayout.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        filterLayout.getStyle().set("gap", "10px");
        filterLayout.setWidthFull();

        filterText.getStyle().set("flex", "1 1 200px");
        statusFilter.getStyle().set("flex", "1 1 200px");

        return filterLayout;
    }

    private void configureGrid() {
        grid.setSizeFull();
        grid.addColumn(EventEntity::getTitre).setHeader("Titre").setSortable(true).setAutoWidth(true);
        grid.addColumn(e -> e.getCategorie()).setHeader("Catégorie").setAutoWidth(true);
        grid.addColumn(e -> e.getDateDebut().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")))
                .setHeader("Date").setSortable(true).setAutoWidth(true);

        // Colonne Statut avec Badge
        grid.addComponentColumn(this::createStatusBadge).setHeader("Statut").setAutoWidth(true);

        // Indicateur de remplissage (ProgressBar)
        grid.addComponentColumn(this::createFillingIndicator).setHeader("Remplissage").setWidth("200px");

        // Actions Colonne
        grid.addComponentColumn(this::createActionButtons).setHeader("Actions").setAutoWidth(true).setFrozenToEnd(true);
    }

    private Component createStatusBadge(EventEntity event) {
        Span badge = new Span(event.getStatut().name());
        badge.getElement().getThemeList().add("badge");
        switch (event.getStatut()) {
            case PUBLIE -> badge.getElement().getThemeList().add("success");
            case ANNULE -> badge.getElement().getThemeList().add("error");
            case BROUILLON -> badge.getElement().getThemeList().add("contrast");
            case TERMINE -> badge.getElement().getThemeList().add("primary");
        }
        return badge;
    }

    private Component createFillingIndicator(EventEntity event) {
        Integer reserved = reservationRepository.sumPlacesByEvenementId(event.getId());
        int current = (reserved != null) ? reserved : 0;
        int max = event.getCapaciteMax();
        double progress = (double) current / max;
        ProgressBar progressBar = new ProgressBar();
        progressBar.setValue(progress);

        Span label = new Span(current + "/" + max);
        label.getStyle().set("font-size", "var(--lumo-font-size-xs)");

        VerticalLayout layout = new VerticalLayout(progressBar, label);
        layout.setPadding(false);
        layout.setSpacing(false);
        layout.setAlignItems(Alignment.CENTER);
        return layout;
    }

    private Component createActionButtons(EventEntity event) {
        HorizontalLayout actions = new HorizontalLayout();

        // Voir (Navigate to public view)
        Button viewBtn = new Button(VaadinIcon.EYE.create(), e -> getUI().ifPresent(ui -> ui.navigate("event/" + event.getId())));
        viewBtn.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY);

        // Modifier
        Button editBtn = new Button(VaadinIcon.EDIT.create(), e -> getUI().ifPresent(ui -> ui.navigate("organizer/event/edit/" + event.getId())));
        editBtn.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY);

        // Publier (Appelle service)
        Button publishBtn = new Button(VaadinIcon.PAPERPLANE.create(), e -> {
            eventService.publish(event.getId());
            updateList();
            Notification.show("Événement publié !").addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        });
        publishBtn.setVisible(event.getStatut() == EventEntity.StatusEvent.BROUILLON);
        publishBtn.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_SUCCESS);

        // Annuler
        Button cancelBtn = new Button(VaadinIcon.CLOSE_CIRCLE.create(), e -> {
            eventService.cancel(event.getId());
            updateList();
            Notification.show("Événement annulé").addThemeVariants(NotificationVariant.LUMO_ERROR);
        });
        cancelBtn.setVisible(event.getStatut() == EventEntity.StatusEvent.PUBLIE);
        cancelBtn.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_ERROR);

        // Supprimer
        Button deleteBtn = new Button(VaadinIcon.TRASH.create(), e -> {
            try {
                eventService.delete(event.getId());
                updateList();
                Notification.show("Supprimé").addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            } catch (Exception ex) {
                Notification.show(ex.getMessage()).addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);

        // Bouton pour voir les réservations de l'événement
        Button resasBtn = new Button(VaadinIcon.TICKET.create(), e -> {
            // Navigation vers l'URL dynamique : organizer/event/{id}/reservations
            getUI().ifPresent(ui -> ui.navigate("organizer/event/" + event.getId() + "/reservations"));
        });
        resasBtn.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_CONTRAST);
        resasBtn.setTooltipText("Voir les réservations"); // Optionnel : pour l'accessibilité

        actions.add(viewBtn, editBtn, resasBtn, publishBtn, cancelBtn, deleteBtn);
        return actions;
    }

    private void updateList() {
        List<EventEntity> events = eventService.findAll().stream()
                .filter(e -> e.getOrganisateur() != null && e.getOrganisateur().getId().equals(currentOrganizer.getId()))
                .filter(e -> filterText.getValue() == null || e.getTitre().toLowerCase().contains(filterText.getValue().toLowerCase()))
                .filter(e -> statusFilter.getValue() == null || e.getStatut() == statusFilter.getValue())
                .collect(Collectors.toList());
        grid.setItems(events);
    }
}