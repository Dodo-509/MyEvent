package com.MyEvent.User.ui.ClientViews;

import com.MyEvent.User.UserEntity;
import com.MyEvent.User.UserService;
import com.MyEvent.base.ui.MainLayout;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Map;

@Route(value = "profile", layout = MainLayout.class)
@PageTitle("Mon Profil | MyEvent")
@PermitAll
public class ProfileView extends VerticalLayout {

    private final UserService userService;
    private UserEntity currentUser;

    // Champs de saisie
    private final TextField nom = new TextField("Nom");
    private final TextField prenom = new TextField("Prénom");
    private final TextField telephone = new TextField("Téléphone");
    private final EmailField email = new EmailField("Email (Non modifiable)");

    public ProfileView(UserService userService) {
        this.userService = userService;

        setSizeFull();
        setAlignItems(Alignment.CENTER);

        // Récupération via le contexte de sécurité
        String userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        this.currentUser = userService.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        VerticalLayout container = new VerticalLayout();
        container.setMaxWidth("800px");
        container.setPadding(true);

        container.add(
                new H2("Mon Profil"),
                createStatsSection(),
                new Hr(),
                new H3("Informations personnelles"),
                createInfoForm(),
                new Hr(),
                new H3("Sécurité"),
                createPasswordForm(),
                new Hr(),
                createDangerZone()
        );

        add(container);
    }

    // 1. Utilise userService.getUserStats(userId)
    private Component createStatsSection() {
        Map<String, Object> stats = userService.getUserStats(currentUser.getId());

        // Conteneur principal flexible
        HorizontalLayout statsLayout = new HorizontalLayout();
        statsLayout.setWidthFull();

        // --- MAGIE DU RESPONSIVE ---
        statsLayout.getStyle()
                .set("flex-wrap", "wrap") // Permet de passer à la ligne si pas de place
                .set("gap", "10px")
                .set("background", "var(--lumo-contrast-5pct)")
                .set("padding", "20px")
                .set("border-radius", "10px");

        // Création des items
        Component resItem = createStatItem(VaadinIcon.TICKET, "Réservations", stats.get("reservationsCount").toString());
        Component spentItem = createStatItem(VaadinIcon.CASH, "Total dépensé", stats.get("totalSpent").toString() + " MAD");
        Component eventsItem = createStatItem(VaadinIcon.CALENDAR, "Événements créés", stats.get("eventsCount").toString());

        // On s'assure que chaque item prend 100% de largeur sur mobile et se divise sur desktop
        for (Component c : new Component[]{resItem, spentItem, eventsItem}) {
            c.getElement().getStyle().set("flex", "1 1 200px"); // 200px est le seuil de basculement
        }

        statsLayout.add(resItem, spentItem, eventsItem);
        return statsLayout;
    }

    private VerticalLayout createStatItem(VaadinIcon icon, String label, String value) {
        VerticalLayout item = new VerticalLayout(icon.create(), new Span(value), new Span(label));
        item.setAlignItems(Alignment.CENTER);
        item.setSpacing(false);
        return item;
    }

    // 2. Utilise userService.updateProfile(id, updatedInfo)
    private Component createInfoForm() {
        nom.setValue(currentUser.getNom() != null ? currentUser.getNom() : "");
        prenom.setValue(currentUser.getPrenom() != null ? currentUser.getPrenom() : "");
        telephone.setValue(currentUser.getTelephone() != null ? currentUser.getTelephone() : "");
        email.setValue(currentUser.getEmail());
        email.setEnabled(false);

        Button saveBtn = new Button("Enregistrer les modifications", e -> {
            try {
                // Création d'un objet temporaire pour porter les nouvelles infos
                UserEntity infoUpdates = new UserEntity();
                infoUpdates.setNom(nom.getValue());
                infoUpdates.setPrenom(prenom.getValue());
                infoUpdates.setTelephone(telephone.getValue());

                userService.updateProfile(currentUser.getId(), infoUpdates);
                Notification.show("Profil mis à jour avec succès").addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            } catch (Exception ex) {
                Notification.show("Erreur : " + ex.getMessage()).addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });
        saveBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        FormLayout form = new FormLayout(nom, prenom, telephone, email);
        return new VerticalLayout(form, saveBtn);
    }

    // 3. Utilise userService.changePassword(id, old, new)
    private Component createPasswordForm() {
        PasswordField oldPwd = new PasswordField("Mot de passe actuel");
        PasswordField newPwd = new PasswordField("Nouveau mot de passe");
        PasswordField confirmPwd = new PasswordField("Confirmer le mot de passe");

        // Indicateur visuel de critères
        Span helperText = new Span("Min. 8 caractères, une majuscule, un chiffre");
        helperText.getStyle().set("font-size", "var(--lumo-font-size-xs)").set("color", "var(--lumo-secondary-text-color)");

        Button changeBtn = new Button("Mettre à jour le mot de passe", e -> {
            String pwd = newPwd.getValue();

            // Regex : 8 caractères, 1 Majuscule, 1 Chiffre
            String passwordPattern = "^(?=.*[A-Z])(?=.*\\d).{8,}$";

            if (!pwd.matches(passwordPattern)) {
                Notification.show("Le mot de passe ne respecte pas les critères de sécurité.")
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
                return;
            }

            if (!pwd.equals(confirmPwd.getValue())) {
                Notification.show("Les mots de passe ne correspondent pas").addThemeVariants(NotificationVariant.LUMO_ERROR);
                return;
            }

            try {
                userService.changePassword(currentUser.getId(), oldPwd.getValue(), pwd);
                Notification.show("Mot de passe changé !").addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                oldPwd.clear(); newPwd.clear(); confirmPwd.clear();
            } catch (Exception ex) {
                Notification.show(ex.getMessage()).addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });

        FormLayout form = new FormLayout(oldPwd, newPwd, confirmPwd);
        // On force l'affichage sur une seule colonne pour le mobile, deux sur desktop
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1), new FormLayout.ResponsiveStep("600px", 2));

        return new VerticalLayout(form, helperText, changeBtn);
    }

    // 4. Utilise userService.toggleUserStatus(id)
    private Component createDangerZone() {
        Button deactivateBtn = new Button("Désactiver mon compte");
        deactivateBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);

        deactivateBtn.addClickListener(e -> {
            ConfirmDialog dialog = new ConfirmDialog();
            dialog.setHeader("Confirmation de désactivation");
            dialog.setText("Voulez-vous vraiment désactiver votre compte ? Vous serez déconnecté.");
            dialog.setConfirmText("Désactiver");
            dialog.setConfirmButtonTheme("error primary");
            dialog.setCancelable(true);

            dialog.addConfirmListener(event -> {
                userService.toggleUserStatus(currentUser.getId());
                SecurityContextHolder.clearContext();
                UI.getCurrent().navigate("login");
            });
            dialog.open();
        });

        VerticalLayout layout = new VerticalLayout(
                new Span("Zone de danger"),
                new Span("La désactivation de votre compte empêchera toute connexion future."),
                deactivateBtn
        );
        layout.getStyle().set("border", "1px solid var(--lumo-error-color-50pct)").set("border-radius", "8px").set("padding", "15px");
        return layout;
    }
}