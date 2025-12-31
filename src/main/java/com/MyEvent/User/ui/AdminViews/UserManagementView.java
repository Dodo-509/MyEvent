package com.MyEvent.User.ui.AdminViews;

import com.MyEvent.User.UserEntity;
import com.MyEvent.User.UserRepository;
import com.MyEvent.base.ui.MainLayout;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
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
import java.util.stream.Collectors;

@Route(value = "admin/users", layout = MainLayout.class)
@PageTitle("Gestion Utilisateurs | MyEvent")
@RolesAllowed("ADMIN")
public class UserManagementView extends VerticalLayout {

    private final UserRepository userRepository;
    private Grid<UserEntity> grid = new Grid<>(UserEntity.class, false);
    private TextField searchField = new TextField();
    private ComboBox<UserEntity.Role> roleFilter = new ComboBox<>();
    private ComboBox<Boolean> statusFilter = new ComboBox<>();

    public UserManagementView(UserRepository userRepository) {
        this.userRepository = userRepository;
        setSizeFull();
        setPadding(true);

        add(new H2("Gestion des Utilisateurs"), createFilterBar(), grid);
        configureGrid();
        updateList();
    }

    private Component createFilterBar() {
        searchField.setPlaceholder("Nom ou email...");
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> updateList());
        searchField.getStyle().set("flex", "2 1 300px");

        roleFilter.setPlaceholder("Rôle");
        roleFilter.setItems(UserEntity.Role.values());
        roleFilter.setClearButtonVisible(true);
        roleFilter.addValueChangeListener(e -> updateList());

        statusFilter.setPlaceholder("Statut");
        statusFilter.setItems(true, false);
        statusFilter.setItemLabelGenerator(actif -> actif ? "Actif" : "Inactif");
        statusFilter.setClearButtonVisible(true);
        statusFilter.addValueChangeListener(e -> updateList());

        HorizontalLayout filterBar = new HorizontalLayout(searchField, roleFilter, statusFilter);
        filterBar.setWidthFull();
        filterBar.getStyle().set("flex-wrap", "wrap");
        filterBar.setAlignItems(Alignment.BASELINE);
        return filterBar;
    }

    private void configureGrid() {
        grid.setSizeFull();
        grid.addColumn(u -> u.getNom() + " " + u.getPrenom()).setHeader("Utilisateur").setSortable(true);
        grid.addColumn(UserEntity::getEmail).setHeader("Email").setAutoWidth(true);

        // Colonne Rôle avec Select pour changement direct
        grid.addComponentColumn(this::createRoleSelector).setHeader("Rôle").setAutoWidth(true);

        grid.addColumn(u -> u.getDateInscription() != null ?
                        u.getDateInscription().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "-")
                .setHeader("Inscription");

        // Colonne Statut avec Badge coloré
        grid.addComponentColumn(this::createStatusBadge).setHeader("Statut").setAutoWidth(true);

        // Colonne Actions (Activer/Désactiver)
        grid.addComponentColumn(this::createActionButtons).setHeader("Actions").setFrozenToEnd(true);
    }

    private Component createRoleSelector(UserEntity user) {
        Select<UserEntity.Role> roleSelect = new Select<>();
        roleSelect.setItems(UserEntity.Role.values());
        roleSelect.setValue(user.getRole());
        roleSelect.addThemeVariants(SelectVariant.LUMO_SMALL);

        roleSelect.addValueChangeListener(e -> {
            if (e.getValue() != null && !e.getValue().equals(user.getRole())) {
                user.setRole(e.getValue());
                userRepository.save(user);
                Notification.show("Rôle mis à jour pour " + user.getNom());
                updateList();
            }
        });
        return roleSelect;
    }

    private Component createStatusBadge(UserEntity user) {
        boolean actif = user.getActif();
        Span badge = new Span(actif ? "Actif" : "Inactif");
        badge.getElement().getThemeList().add("badge");
        if (actif) badge.getElement().getThemeList().add("success");
        else badge.getElement().getThemeList().add("contrast");
        return badge;
    }

    private Component createActionButtons(UserEntity user) {
        boolean isCurrentlyActif = user.getActif();

        Button toggleStatusBtn = new Button(
                isCurrentlyActif ? "Désactiver" : "Activer",
                isCurrentlyActif ? VaadinIcon.BAN.create() : VaadinIcon.CHECK_CIRCLE.create()
        );

        toggleStatusBtn.addThemeVariants(ButtonVariant.LUMO_SMALL);
        if (isCurrentlyActif) {
            toggleStatusBtn.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);
        } else {
            toggleStatusBtn.addThemeVariants(ButtonVariant.LUMO_SUCCESS);
        }

        toggleStatusBtn.addClickListener(e -> {
            user.setActif(!isCurrentlyActif);
            userRepository.save(user);
            updateList();
            Notification.show(user.getNom() + (user.getActif() ? " activé" : " désactivé"));
        });

        HorizontalLayout actions = new HorizontalLayout(toggleStatusBtn);
        return actions;
    }

    private void updateList() {
        grid.setItems(userRepository.findAll().stream()
                .filter(u -> searchField.getValue().isEmpty() ||
                        u.getNom().toLowerCase().contains(searchField.getValue().toLowerCase()) ||
                        u.getEmail().toLowerCase().contains(searchField.getValue().toLowerCase()))
                .filter(u -> roleFilter.getValue() == null || u.getRole() == roleFilter.getValue())
                .filter(u -> statusFilter.getValue() == null || u.getActif() == statusFilter.getValue())
                .collect(Collectors.toList()));
    }
}