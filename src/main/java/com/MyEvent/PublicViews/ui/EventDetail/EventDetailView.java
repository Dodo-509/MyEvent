package com.MyEvent.PublicViews.ui.EventDetail;

import com.MyEvent.Event.EventEntity;
import com.MyEvent.Event.EventService;
import com.MyEvent.base.ui.MainLayout;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinServletRequest;
import com.vaadin.flow.server.auth.AnonymousAllowed;

import java.util.Optional;

@Route(value = "event", layout = MainLayout.class)
@PageTitle("Détails de l'événement | MyEvent")
@AnonymousAllowed
public class EventDetailView extends VerticalLayout implements HasUrlParameter<Long> {

    private final EventService eventService;
    private final VerticalLayout content = new VerticalLayout();
    private Long eventId;

    public EventDetailView(EventService eventService) {
        this.eventService = eventService;

        setSizeFull();
        setAlignItems(Alignment.CENTER);
        content.setMaxWidth("900px");
        content.setPadding(true);

        add(content);
    }

    @Override
    public void setParameter(BeforeEvent event, Long parameter) {
        this.eventId = parameter;
        refreshDetails();
    }

    private void refreshDetails() {
        content.removeAll();
        Optional<EventEntity> eventOpt = eventService.findById(eventId);

        if (eventOpt.isEmpty()) {
            content.add(new H2("Événement non trouvé"));
            return;
        }

        EventEntity event = eventOpt.get();

        // --- 1. Header (Image & Titre) ---
        Image img = new Image(event.getImageURL(), "Image de l'événement");
        img.setWidthFull();
        img.getStyle().set("border-radius", "15px");

        H1 title = new H1(event.getTitre());
        Span category = new Span(event.getCategorie().toString());
        category.getElement().getThemeList().add("badge pill");

        // --- 2. Informations Clés ---
        HorizontalLayout infoBar = new HorizontalLayout();
        infoBar.setWidthFull();
        infoBar.setJustifyContentMode(JustifyContentMode.BETWEEN);
        infoBar.add(
                createIconInfo(VaadinIcon.CALENDAR, event.getDateDebut().toString()),
                createIconInfo(VaadinIcon.MAP_MARKER, event.getVille()),
                createIconInfo(VaadinIcon.TICKET, event.getPrixUnitaire() + " MAD")
        );
        infoBar.getStyle().set("padding", "20px").set("background", "#f9f9f9").set("border-radius", "10px");

        // --- 3. Description ---
        H3 descTitle = new H3("Description");
        Paragraph description = new Paragraph(event.getDescription() != null ? event.getDescription() : "Aucune description fournie.");

        // --- 4. Section Organisateur ---
        HorizontalLayout organizerBox = new HorizontalLayout();
        organizerBox.setAlignItems(Alignment.CENTER);
        organizerBox.add(VaadinIcon.USER.create(), new Span("Organisé par : " + event.getOrganisateur().getNom()));
        organizerBox.getStyle().set("color", "gray").set("font-style", "italic");

        // --- 5. Sélection et Navigation ---
        Button btnReserver = new Button("Réserver maintenant", VaadinIcon.CART.create());
        btnReserver.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_LARGE);

        btnReserver.addClickListener(e -> {
            // Vérification de connexion
            if (VaadinServletRequest.getCurrent().getUserPrincipal() == null) {
                Notification.show("Veuillez vous connecter pour réserver");
                UI.getCurrent().navigate("login");
            } else {
                UI.getCurrent().navigate("event/" + event.getId() + "/reserve");
            }
        });

        HorizontalLayout actionLayout = new HorizontalLayout(btnReserver);
        actionLayout.setWidthFull();
        actionLayout.setAlignItems(Alignment.BASELINE);
        actionLayout.setFlexGrow(1, btnReserver);

        // --- 6. Maps ---
        IFrame mapFrame = new IFrame("https://maps.google.com/maps?q=" + event.getVille() + "&t=&z=13&ie=UTF8&iwloc=&output=embed");
        mapFrame.setWidthFull();
        mapFrame.setHeight("300px");
        mapFrame.getStyle().set("border", "none").set("border-radius", "10px");

        content.add(img, title, category, infoBar, descTitle, description, organizerBox, mapFrame, actionLayout);
    }

    private HorizontalLayout createIconInfo(VaadinIcon icon, String text) {
        HorizontalLayout layout = new HorizontalLayout(icon.create(), new Span(text));
        layout.setAlignItems(Alignment.CENTER);
        return layout;
    }
}