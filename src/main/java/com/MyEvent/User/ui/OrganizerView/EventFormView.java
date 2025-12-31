package com.MyEvent.User.ui.OrganizerView;

import com.MyEvent.Event.EventEntity;
import com.MyEvent.Event.EventService;
import com.MyEvent.User.UserEntity;
import com.MyEvent.User.UserService;
import com.MyEvent.base.ui.MainLayout;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.router.*;
import jakarta.annotation.security.RolesAllowed;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.Duration;

@Route(value = "organizer/event/new", layout = MainLayout.class) // Route pour Création
@RouteAlias(value = "organizer/event/edit", layout = MainLayout.class) // Base pour Edition
@RouteAlias(value = "admin/event/edit", layout = MainLayout.class)
@PageTitle("Gestion Événement | MyEvent")
@RolesAllowed({"ORGANIZER", "ADMIN"})
public class EventFormView extends VerticalLayout implements HasUrlParameter<Long> {

    private final EventService eventService;
    private final UserEntity currentOrganizer;
    private EventEntity event = new EventEntity();

    private H2 viewTitle = new H2();
    private TextField titre = new TextField("Titre");
    private TextArea description = new TextArea("Description");
    private ComboBox<EventEntity.Categorie> categorie = new ComboBox<>("Catégorie");
    private DateTimePicker dateDebut = new DateTimePicker("Date de début");
    private DateTimePicker dateFin = new DateTimePicker("Date de fin");
    private TextField lieu = new TextField("Lieu");
    private TextField ville = new TextField("Ville");
    private NumberField capaciteMax = new NumberField("Capacité maximum");
    private NumberField prixUnitaire = new NumberField("Prix unitaire (DH)");
    private TextField imageURL = new TextField("URL de l'image");

    private Image previewImage = new Image("https://via.placeholder.com/400x200?text=Aperçu", "Aperçu");
    private Binder<EventEntity> binder = new BeanValidationBinder<>(EventEntity.class);

    public EventFormView(UserService userService, EventService eventService) {
        this.eventService = eventService;

        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        this.currentOrganizer = userService.findByEmail(email).orElseThrow();

        setSizeFull();
        setAlignItems(Alignment.CENTER);

        configureBinder();
        add(createContent());
    }

    /**
     * Gère la récupération de l'ID depuis l'URL (organizer/event/edit/{id})
     */
    @Override
    public void setParameter(BeforeEvent event, @OptionalParameter Long parameter) {
        if (parameter != null) {
            // MODE MODIFICATION
            eventService.findById(parameter).ifPresentOrElse(
                    entity -> {
                        this.event = entity;
                        viewTitle.setText("Modifier l'événement : " + entity.getTitre());
                        binder.readBean(this.event);
                        updatePreview();
                    },
                    () -> Notification.show("Événement introuvable", 3000, Notification.Position.MIDDLE)
            );
        } else {
            // MODE CRÉATION
            this.event = new EventEntity();
            this.event.setOrganisateur(currentOrganizer);
            viewTitle.setText("Nouvel Événement");
            binder.readBean(this.event);
        }
    }

    private void configureBinder() {
        // Sécurisation du convertisseur Integer <-> Double (Capacité)
        binder.forField(capaciteMax)
                .withNullRepresentation(0.0)
                .withConverter(
                        d -> d != null ? d.intValue() : 0,
                        i -> i != null ? i.doubleValue() : 0.0,
                        "Nombre invalide"
                )
                .bind(EventEntity::getCapaciteMax, EventEntity::setCapaciteMax);

        // Sécurisation Prix
        binder.forField(prixUnitaire)
                .withNullRepresentation(0.0)
                .bind(EventEntity::getPrixUnitaire, EventEntity::setPrixUnitaire);

        // Liaison automatique des autres champs par nom
        binder.bindInstanceFields(this);
    }

    private Component createContent() {
        VerticalLayout container = new VerticalLayout();
        container.setMaxWidth("800px");
        container.getStyle().set("background", "white").set("padding", "2rem").set("border-radius", "1rem");

        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1), new FormLayout.ResponsiveStep("600px", 2));

        categorie.setItems(EventEntity.Categorie.values());
        description.setMinHeight("120px");
        imageURL.addValueChangeListener(e -> updatePreview());
        previewImage.getStyle().set("border-radius", "10px").set("object-fit", "cover").set("border", "1px solid #eee");

        form.add(titre, categorie);
        form.add(description, 2);
        form.add(dateDebut, dateFin);
        form.add(lieu, ville);
        form.add(capaciteMax, prixUnitaire);
        form.add(imageURL, 2);
        form.add(previewImage, 2);

        container.add(viewTitle, form, createActionButtons());
        return container;
    }

    private Component createActionButtons() {
        Button saveDraft = new Button("Brouillon", e -> save(EventEntity.StatusEvent.BROUILLON));
        saveDraft.addThemeVariants(ButtonVariant.LUMO_CONTRAST);

        Button publish = new Button("Publier", VaadinIcon.PAPERPLANE.create(), e -> save(EventEntity.StatusEvent.PUBLIE));
        publish.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SUCCESS);

        Button cancel = new Button("Annuler", e -> getUI().ifPresent(ui -> ui.navigate("organizer/events")));
        cancel.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        HorizontalLayout layout = new HorizontalLayout(saveDraft, publish, cancel);
        layout.setWrap(true);
        layout.getStyle().set("margin-top", "20px");
        return layout;
    }

    private void save(EventEntity.StatusEvent status) {
        if (binder.writeBeanIfValid(event)) {
            event.setStatut(status);
            // Assurer que l'organisateur est mis si c'est une création
            if(event.getOrganisateur() == null) event.setOrganisateur(currentOrganizer);

            eventService.saveEvent(event);
            Notification.show("Événement enregistré avec succès (" + status.name() + ")")
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            getUI().ifPresent(ui -> ui.navigate("organizer/events"));
        } else {
            Notification.show("Veuillez vérifier les champs du formulaire")
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private void updatePreview() {
        String url = imageURL.getValue();
        previewImage.setSrc((url != null && !url.isEmpty()) ? url : "https://via.placeholder.com/400x200?text=Aperçu+de+l'événement");
    }
}