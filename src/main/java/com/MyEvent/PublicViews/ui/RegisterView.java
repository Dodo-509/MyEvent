package com.MyEvent.PublicViews.ui;

import com.MyEvent.User.UserEntity;
import com.MyEvent.User.UserService;
import com.MyEvent.base.ui.MainLayout;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.dom.Style;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@Route(value = "register", layout = MainLayout.class)
@PageTitle("Sign up")
@AnonymousAllowed
public class RegisterView extends VerticalLayout {

    private final UserService userService;
    private final Binder<UserEntity> binder = new BeanValidationBinder<>(UserEntity.class);

    //Champ du formulaire
    private final PasswordField password = new PasswordField("Password");
    private final PasswordField confirmPassword = new PasswordField("Confirm the password");
    private final Span passwordStrengthText = new Span();

    public RegisterView(UserService userService) {
        this.userService = userService;

        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);

        // Composants du formulaire
        TextField nom = new TextField("Last Name");
        TextField prenom = new TextField("First name");
        TextField phone = new TextField("Phone number");
        EmailField email = new EmailField("Email");

        Button submitButton = new Button("Sign up", e -> register());
        submitButton.getStyle().setMarginTop("20px");
        submitButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        var signinLink = new RouterLink("Sign in", LoginView.class);

        // Configuration de la validation en temps réel
        setupValidation(nom, prenom, email);
        setupPasswordStrength();

        // Layout du formulaire
        FormLayout formLayout = new FormLayout(nom, prenom, email,phone, password, confirmPassword, passwordStrengthText, submitButton);
        formLayout.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1, FormLayout.ResponsiveStep.LabelsPosition.ASIDE));
        formLayout.setMaxWidth("400px");
        formLayout.getStyle().setAlignSelf(Style.AlignSelf.CENTER);

        add(new H2("Sign up"), formLayout, signinLink);
    }

    private void setupValidation(TextField nom, TextField prenom, EmailField email) {
        // Liaison des champs simples
        binder.forField(nom)
                .asRequired("The first name is required")
                .bind(UserEntity::getNom, UserEntity::setNom);

        binder.forField(prenom)
                .asRequired("The last name is required")
                .bind(UserEntity::getPrenom, UserEntity::setPrenom);

        binder.forField(email)
                .asRequired("Email is required")
                .withValidator(e -> e.contains("@"), "Invalid email")
                .bind(UserEntity::getEmail, UserEntity::setEmail);

        // Liaison du mot de passe avec validation de force
        binder.forField(password)
                .asRequired("Password is required")
                .withValidator(p -> p.length() >= 8, "At leat 8 characters")
                .bind(UserEntity::getPassword, UserEntity::setPassword);

        // Validation de la confirmation (ne se lie pas à l'entité directement)
        confirmPassword.setValueChangeMode(ValueChangeMode.EAGER);
        confirmPassword.addValueChangeListener(e -> {
            if (!confirmPassword.getValue().equals(password.getValue())) {
                confirmPassword.setErrorMessage("Different passwords");
                confirmPassword.setInvalid(true);
            } else {
                confirmPassword.setInvalid(false);
            }
        });
    }

    private void setupPasswordStrength() {
        password.setValueChangeMode(ValueChangeMode.EAGER);
        password.addValueChangeListener(e -> {
            String p = e.getValue();
            if (p.length() < 5) {
                passwordStrengthText.setText("Weak");
                passwordStrengthText.getStyle().set("color", "red");
            } else if (p.length() < 10) {
                passwordStrengthText.setText("Medium");
                passwordStrengthText.getStyle().set("color", "orange");
            } else {
                passwordStrengthText.setText("Strong");
                passwordStrengthText.getStyle().set("color", "green");
            }
        });
    }

    private void register() {
        if (binder.validate().isOk() && !confirmPassword.isInvalid()) {
            try {
                UserEntity newUser = new UserEntity();
                binder.writeBean(newUser);

                // On délègue au service (hachage, rôle par défaut, etc.)
                userService.register(newUser);

                Notification.show("Compte créé avec succès !", 3000, Notification.Position.TOP_CENTER)
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);

                // Redirection vers le login
                UI.getCurrent().navigate(LoginView.class);

            } catch (Exception e) {
                Notification.show("Erreur lors de l'inscription : " + e.getMessage(), 5000, Notification.Position.TOP_CENTER)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        }
    }
}