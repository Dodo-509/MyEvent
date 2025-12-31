package com.MyEvent.PublicViews.ui.HomeView;

import com.MyEvent.Event.EventEntity;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.theme.lumo.LumoUtility;

import java.time.format.DateTimeFormatter;

public class EventCard extends VerticalLayout {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd MMM yyyy");

    private final EventEntity event;

    public EventCard(EventEntity event) {
        this.event = event;

        setPadding(false);
        setSpacing(false);
        setWidth("320px");

        // Style de la carte
        addClassNames(
                LumoUtility.Background.BASE,
                LumoUtility.BorderRadius.MEDIUM,
                LumoUtility.BoxShadow.SMALL,
                LumoUtility.Display.FLEX,
                LumoUtility.FlexDirection.COLUMN
        );

        // Effet de survol CSS
        getStyle().set("border", "1px solid var(--lumo-contrast-10pct)")
                .set("transition", "all 0.2s ease-in-out");

        add(createImageSection(), createContentSection(), createFooterSection());
    }

    private Div createImageSection() {
        Div imageContainer = new Div();
        imageContainer.setWidthFull();
        imageContainer.setHeight("180px");
        imageContainer.addClassName(LumoUtility.Position.RELATIVE);

        // Image par défaut (Placeholder) car ton entité n'a pas encore de champ ImageURL
        Image image = new Image(event.getImageURL() == null ? "" : event.getImageURL(), "Image de l'événement");
        image.setSizeFull();
        image.addClassNames(
                LumoUtility.Background.PRIMARY_10,
                LumoUtility.Display.FLEX,
                LumoUtility.AlignItems.CENTER,
                LumoUtility.JustifyContent.CENTER
        );
        image.getStyle().set("border-radius", "var(--lumo-border-radius-m) var(--lumo-border-radius-m) 0 0");


        imageContainer.add(image);

        // Badge de prix (Utilise getPrix() de ton entité)
        Span priceBadge = new Span(String.format("%.0f DH", event.getPrixUnitaire()));
        priceBadge.addClassNames(
                LumoUtility.Background.SUCCESS,
                LumoUtility.TextColor.SUCCESS_CONTRAST,
                LumoUtility.Padding.Horizontal.SMALL,
                LumoUtility.BorderRadius.MEDIUM,
                LumoUtility.FontWeight.BOLD
        );
        priceBadge.getStyle()
                .set("position", "absolute")
                .set("top", "var(--lumo-space-s)")
                .set("right", "var(--lumo-space-s)");

        imageContainer.add(priceBadge);
        return imageContainer;
    }

    private VerticalLayout createContentSection() {
        VerticalLayout body = new VerticalLayout();
        body.setPadding(true);
        body.setSpacing(false);

        // Titre
        H3 titre = new H3(event.getTitre());
        titre.addClassNames(LumoUtility.Margin.Bottom.XSMALL, LumoUtility.FontSize.MEDIUM);

        // Date (DateDebut)
        HorizontalLayout dateRow = new HorizontalLayout(VaadinIcon.CALENDAR.create(), new Span(event.getDateDebut().format(DATE_FORMATTER)));
        dateRow.setAlignItems(FlexComponent.Alignment.CENTER);
        dateRow.addClassNames(LumoUtility.FontSize.SMALL, LumoUtility.TextColor.SECONDARY);
        dateRow.setSpacing(true);

        // Ville
        HorizontalLayout locRow = new HorizontalLayout(VaadinIcon.MAP_MARKER.create(), new Span(event.getVille()));
        locRow.setAlignItems(FlexComponent.Alignment.CENTER);
        locRow.addClassNames(LumoUtility.FontSize.SMALL, LumoUtility.TextColor.SECONDARY);
        locRow.setSpacing(true);

        body.add(titre, dateRow, locRow);
        return body;
    }

    private HorizontalLayout createFooterSection() {
        HorizontalLayout footer = new HorizontalLayout();
        footer.setWidthFull();
        footer.setPadding(true);
        footer.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        footer.setAlignItems(FlexComponent.Alignment.CENTER);

        // --- CORRECTION ICI ---
        // On utilise la classe utilitaire directe pour la bordure haute
        footer.addClassName(LumoUtility.Border.TOP);
        footer.getStyle().set("border-top", "1px solid var(--lumo-contrast-10pct)");

        Span category = new Span(event.getCategorie().name());
        category.getElement().getThemeList().add("badge pill small");

        Button btn = new Button("Détails", VaadinIcon.CHEVRON_RIGHT.create());
        btn.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
        btn.addClickListener(e -> getUI().ifPresent(ui -> ui.navigate("event/" + event.getId())));

        footer.add(category, btn);
        return footer;
    }
}