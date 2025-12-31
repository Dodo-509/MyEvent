package com.MyEvent.User.ui.ClientViews;

import com.MyEvent.Event.EventEntity;
import com.MyEvent.Event.EventService;
import com.MyEvent.Reservation.ReservationEntity;
import com.MyEvent.Reservation.ReservationService;
import com.MyEvent.User.UserEntity;
import com.MyEvent.User.UserService;
import com.MyEvent.base.ui.MainLayout;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Html;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.router.*;
import jakarta.annotation.security.PermitAll;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

@Route(value = "event/:eventID/reserve", layout = MainLayout.class)
@PageTitle("Réserver | MyEvent")
@PermitAll
public class ReservationFormView extends VerticalLayout implements BeforeEnterObserver {

    private final EventService eventService;
    private final ReservationService reservationService;
    private final UserService userService;

    private EventEntity event;
    private final VerticalLayout formContainer = new VerticalLayout();
    private final IntegerField ticketSpinner = new IntegerField("Nombre de places");
    private final Span totalPriceLabel = new Span("0.00 DH");
    private final TextArea commentArea = new TextArea("Commentaire (optionnel)");
    private final Button confirmButton = new Button("Confirmer la réservation");

    public ReservationFormView(EventService eventService, ReservationService reservationService, UserService userService) {
        this.eventService = eventService;
        this.reservationService = reservationService;
        this.userService = userService;

        setSizeFull();
        setAlignItems(Alignment.CENTER);

        formContainer.setMaxWidth("600px");
        formContainer.setPadding(true);
        formContainer.getStyle().set("background", "white").set("border-radius", "15px").set("box-shadow", "0 4px 12px rgba(0,0,0,0.1)");

        add(formContainer);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        Long id = event.getRouteParameters().get("eventID").map(Long::parseLong).orElse(null);
        Optional<EventEntity> eventOpt = eventService.findById(id);

        if (eventOpt.isPresent()) {
            this.event = eventOpt.get();
            initForm();
        } else {
            formContainer.add(new H2("Événement introuvable"));
        }
    }

    private void initForm() {
        formContainer.removeAll();

        H2 title = new H2("Finaliser votre réservation");
        H4 eventTitle = new H4(event.getTitre());
        eventTitle.getStyle().set("color", "var(--lumo-primary-color)");

        // Configuration du Spinner (1-10)
        ticketSpinner.setValue(1);
        ticketSpinner.setMin(1);
        ticketSpinner.setMax(event.getCapaciteMax()); // Max 10 ou places restantes
        ticketSpinner.setStepButtonsVisible(true);
        ticketSpinner.addValueChangeListener(e -> updateTotalPrice());

        // Recap Prix
        Div priceInfo = new Div(new Span("Prix unitaire : " + event.getPrixUnitaire() + " MAD"));
        priceInfo.getStyle().set("font-size", "0.9em").set("color", "gray");

        HorizontalLayout totalLayout = new HorizontalLayout(new H3("Total :"), totalPriceLabel);
        totalLayout.setAlignItems(Alignment.BASELINE);
        totalPriceLabel.getStyle().set("color", "var(--lumo-success-text-color)").set("font-size", "1.5em").set("font-weight", "bold");

        commentArea.setWidthFull();
        commentArea.setPlaceholder("Une demande particulière ?");

        confirmButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_LARGE);
        confirmButton.setWidthFull();
        confirmButton.addClickListener(e -> processReservation());

        formContainer.add(title, eventTitle, priceInfo, ticketSpinner, commentArea, new Hr(), totalLayout, confirmButton);
        updateTotalPrice();
    }

    private void updateTotalPrice() {
        if (ticketSpinner.getValue() != null) {
            double total = ticketSpinner.getValue() * event.getPrixUnitaire();
            totalPriceLabel.setText(String.format("%.2f MAD", total));
        }
    }

    private void processReservation() {
        confirmButton.setEnabled(false);
        confirmButton.setText("Traitement...");

        try {
            String email = SecurityContextHolder.getContext().getAuthentication().getName();
            UserEntity user = userService.findByEmail(email).orElseThrow();

            // Appel au service
            ReservationEntity reservation = reservationService.createReservation(
                    user,
                    event,
                    ticketSpinner.getValue()
            );

            showSuccessView(reservation.getCodeReservation());

        } catch (Exception ex) {
            Notification.show("Erreur : " + ex.getMessage(), 5000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            confirmButton.setEnabled(true);
            confirmButton.setText("Confirmer la réservation");
        }
    }

    private void showSuccessView(String reservationCode) {
        formContainer.removeAll();

        Icon checkIcon = VaadinIcon.CHECK_CIRCLE.create();
        checkIcon.setSize("100px");
        checkIcon.setColor("var(--lumo-success-color)");

        H2 successTitle = new H2("Réservation confirmée !");
        Paragraph p = new Paragraph("Merci pour votre confiance. Votre code de réservation est :");

        Span code = new Span("#" + reservationCode);
        code.getStyle().set("font-size", "2em").set("font-weight", "bold").set("background", "#f0f0f0")
                .set("padding", "10px 20px").set("border-radius", "8px");

        Button btnBack = new Button("Mes réservations", e -> UI.getCurrent().navigate("my-reservations"));
        btnBack.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        formContainer.setAlignItems(Alignment.CENTER);
        formContainer.add(checkIcon, successTitle, p, code, new Html("<br>"), btnBack);
    }
}