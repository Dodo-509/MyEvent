package com.MyEvent.base.ui;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.server.VaadinServletRequest;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.spring.security.AuthenticationContext;
import com.vaadin.flow.theme.lumo.LumoUtility;

@AnonymousAllowed
public class MainLayout extends AppLayout {
    private final AuthenticationContext authenticationContext;
    public MainLayout(AuthenticationContext authenticationContext) {
            this.authenticationContext = authenticationContext;
        setPrimarySection(Section.NAVBAR);
        createHeader();
    }

    private void createHeader() {
        // --- LOGIQUE D'AUTHENTIFICATION ---
        boolean isAuthenticated = VaadinServletRequest.getCurrent().getUserPrincipal() != null;

        // --- LOGO ---
        H1 logo = new H1("MyEvent");
        logo.addClassNames(LumoUtility.FontSize.XLARGE, LumoUtility.TextColor.PRIMARY, LumoUtility.FontWeight.BOLD);
        logo.getStyle().set("cursor", "pointer");
        logo.addClickListener(e -> UI.getCurrent().navigate(""));

        Button backBtn = new Button(VaadinIcon.ARROW_LEFT.create(), e -> {
            String currentPath = UI.getCurrent().getInternals().getActiveViewLocation().getPath();

            // Si on est sur une page de gestion ou dashboard, on définit des parents logiques
            // pour éviter de boucler dans l'historique du navigateur
            if (currentPath.startsWith("admin/")) {
                if (currentPath.equals("admin/dashboard")) UI.getCurrent().navigate("");
                else UI.getCurrent().navigate("admin/dashboard");
            } else if (currentPath.startsWith("organizer/")) {
                if (currentPath.equals("organizer/dashboard")) UI.getCurrent().navigate("");
                else UI.getCurrent().navigate("organizer/dashboard");
            } else {
                // Pour les vues simples, on tente le back JS mais sécurisé
                UI.getCurrent().getPage().executeJs(
                        "if(window.history.length > 1) { window.history.back(); } else { window.location.href='/'; }"
                );
            }
        });
        backBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        // Masqué sur mobile, affiché à partir de Medium
        backBtn.addClassNames(LumoUtility.Display.HIDDEN, LumoUtility.Display.Breakpoint.Medium.FLEX);

        // --- NAVIGATION DESKTOP ---
        HorizontalLayout desktopNav = new HorizontalLayout();
        desktopNav.addClassNames(LumoUtility.Display.HIDDEN, LumoUtility.Display.Breakpoint.Medium.FLEX, LumoUtility.Margin.Left.XLARGE);
        desktopNav.add(new Anchor("/", "Accueil"), new Anchor("/events", "Parcourir"));

        // --- ACTIONS DROITE (Avatar + Logout Desktop) ---
        HorizontalLayout actions = new HorizontalLayout();
        actions.setAlignItems(FlexComponent.Alignment.CENTER);
        actions.addClassName(LumoUtility.Margin.Left.AUTO);

        if (isAuthenticated) {
            Button logoutBtn = new Button("Déconnexion", VaadinIcon.SIGN_OUT.create(), e -> {
                authenticationContext.logout();
            });
            logoutBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR);
            // Masqué sur mobile dans le header
            logoutBtn.addClassNames(LumoUtility.Display.HIDDEN, LumoUtility.Display.Breakpoint.Medium.FLEX);
            actions.add(logoutBtn);
        }

        // --- AVATAR ---
        Avatar avatar = new Avatar();
        Div avatarWrapper = new Div(avatar);
        avatarWrapper.getStyle().set("cursor", "pointer");
        avatarWrapper.addClickListener(e -> handleAvatarClick(isAuthenticated));
        actions.add(avatarWrapper);

        // --- DRAWER TOGGLE (Mobile) ---
        DrawerToggle toggle = new DrawerToggle();
        toggle.addClassNames(LumoUtility.Display.Breakpoint.Medium.HIDDEN);
        setDrawerOpened(false);
        actions.add(toggle);

        // --- ASSEMBLAGE NAVBAR ---
        HorizontalLayout header = new HorizontalLayout(backBtn, logo, desktopNav, actions);
        header.setWidthFull();
        header.setHeight("70px");
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        header.addClassNames(LumoUtility.Padding.Horizontal.LARGE, LumoUtility.BoxShadow.SMALL);
        header.getStyle().set("background-color", "white");

        addToNavbar(header);

        // --- CONFIGURATION DU DRAWER (CONTENU MOBILE) ---
        createDrawer(isAuthenticated);
    }

    private void createDrawer(boolean isAuthenticated) {
        VerticalLayout drawerContent = new VerticalLayout();
        drawerContent.setPadding(true);
        drawerContent.setSpacing(true);

        // 1. Retour pour Mobile
        Button backBtnMobile = new Button("Retour", VaadinIcon.ARROW_LEFT.create(), e -> {
            UI.getCurrent().getPage().executeJs("window.history.back();");
        });
        backBtnMobile.setWidthFull();
        backBtnMobile.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        // 2. Navigation Mobile
        Anchor linkHome = new Anchor("/", "Accueil");
        Anchor linkEvents = new Anchor("/events", "Parcourir");

        drawerContent.add(backBtnMobile, linkHome, linkEvents);

        // 3. Déconnexion Mobile
        if (isAuthenticated) {
            Button logoutBtnMobile = new Button("Déconnexion", VaadinIcon.SIGN_OUT.create(), e -> {
                UI.getCurrent().getPage().setLocation("/logout");
            });
            logoutBtnMobile.addThemeVariants(ButtonVariant.LUMO_ERROR);
            logoutBtnMobile.setWidthFull();
            drawerContent.add(logoutBtnMobile);
        }

        addToDrawer(drawerContent);
    }

    private void handleAvatarClick(boolean isAuthenticated) {
        if (isAuthenticated) {
            var auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
            if (auth != null) {
                boolean isAdmin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
                boolean isOrganizer = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ORGANIZER"));

                if (isAdmin) UI.getCurrent().navigate("admin/dashboard");
                else if (isOrganizer) UI.getCurrent().navigate("organizer/dashboard");
                else UI.getCurrent().navigate("dashboard");
            }
        } else {
            UI.getCurrent().navigate("login");
        }
    }

    @Override
    public void setContent(com.vaadin.flow.component.Component content) {
        // Ce conteneur doit être "invisible" visuellement (0 padding, 0 margin)
        VerticalLayout mainWrapper = new VerticalLayout();
        mainWrapper.setPadding(false);
        mainWrapper.setSpacing(false);
        mainWrapper.setMargin(false);
        mainWrapper.setSizeFull();
        mainWrapper.getStyle()
                .set("min-height", "100vh")
                .set("margin", "0")  // Supprime le margin-top de 40px
                .set("padding", "0"); // Supprime les 16px latéraux

        // Zone de contenu
        Div contentArea = new Div(content);
        contentArea.setWidthFull();
        contentArea.getStyle()
                .set("flex", "1")
                .set("display", "flex")
                .set("flex-direction", "column");

        mainWrapper.add(contentArea, createGlobalFooter());
        super.setContent(mainWrapper);
    }

    private Footer createGlobalFooter() {
        Footer footer = new Footer();
        // Utilisation de Width.FULL et suppression des limites
        footer.setWidthFull();
        footer.addClassNames(
                LumoUtility.Background.CONTRAST_5,
                LumoUtility.Padding.Vertical.XLARGE,
                LumoUtility.Padding.Horizontal.LARGE
        );

        // On centre le contenu interne du footer mais le fond prend 100%
        HorizontalLayout container = new HorizontalLayout();
        container.setWidthFull();
        container.setMaxWidth("1300px"); // Contenu aligné sur la grille du site
        container.addClassNames(LumoUtility.Margin.Horizontal.AUTO, LumoUtility.FlexWrap.WRAP, LumoUtility.JustifyContent.BETWEEN);

        Div brandCol = new Div(new H3("MyEvent"), new Span("La billetterie n°1 au Maroc."));
        brandCol.setWidth("250px");

        Div linkCol = new Div(new H4("Explorer"), new Anchor("/events", "Événements"));
        linkCol.setWidth("250px");

        container.add(brandCol, linkCol);

        // Hr aussi à 100% ou restreint ? Mettons-le dans le container
        footer.add(container, new Hr(), new Span("© 2025 MyEvent. Tous droits réservés."));

        // Style pour forcer la largeur réelle
        footer.getStyle()
                .set("box-sizing", "border-box")
                .set("margin", "0");

        return footer;
    }
}