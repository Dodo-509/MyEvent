package com.MyEvent.PublicViews.ui.HomeView;

import com.MyEvent.Event.EventEntity;
import com.MyEvent.Event.EventService;
import com.MyEvent.base.ui.MainLayout;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.theme.lumo.LumoUtility;


@PageTitle("Accueil | MyEvent")
@Route(value = "", layout = MainLayout.class)
@RouteAlias(value = "home", layout = MainLayout.class)
@AnonymousAllowed
public class HomeView extends VerticalLayout {

    private final EventService eventService;
    private final Div eventGrid = new Div();
    private TextField mainSearch;

    private ComboBox<EventEntity.Categorie> catFilter = new ComboBox<>("Catégorie");
    private TextField villeFilter = new TextField("Ville");
    private DatePicker dateFilter = new DatePicker("Date");

    public HomeView(EventService eventService) {
        this.eventService = eventService;

        // 1. NETTOYAGE RADICAL DES MARGES
        setSpacing(false);
        setPadding(false);
        setMargin(false);
        setWidthFull();

        // Empêche tout débordement horizontal sur le conteneur racine
        setAlignItems(Alignment.START);

        add(createHeroSection());

        // 2. CONTENEUR PRINCIPAL SÉCURISÉ
        FlexLayout mainContent = new FlexLayout();
        mainContent.setWidthFull();
        // On laisse de l'espace sur les côtés mais on limite la largeur max
        mainContent.getStyle()
                .set("max-width", "100%")
                .set("padding", "var(--lumo-space-l)")
                .set("box-sizing", "border-box")
                .set("display", "flex")
                .set("flex-wrap", "wrap") // Important pour la responsivité
                .set("gap", "20px");

        mainContent.add(createFilterPanel(), createEventDisplay());

        add(mainContent);
        updateList();
    }

    private Component createHeroSection() {
        VerticalLayout hero = new VerticalLayout();
        hero.setWidthFull();
        hero.setHeight("500px");
        hero.setPadding(false);
        hero.setSpacing(false);
        hero.setMargin(false); // Force la suppression des marges
        hero.setJustifyContentMode(JustifyContentMode.CENTER);
        hero.setAlignItems(Alignment.CENTER);

        // Suppression des espacements par défaut de Vaadin
        hero.addClassNames(LumoUtility.Margin.NONE, LumoUtility.Padding.NONE);

        hero.getStyle()
                .set("background", "linear-gradient(rgba(0,0,0,0.6), rgba(0,0,0,0.6)), url('https://images.unsplash.com/photo-1501281668745-f7f57925c3b4?auto=format&fit=crop&w=1470&q=80')")
                .set("background-size", "cover")
                .set("background-position", "center")
                .set("margin-top", "0") // Double sécurité
                .set("border-radius", "0");

        H2 title = new H2("Découvrez les meilleurs événements au Maroc");
        title.getStyle().set("color", "white").set("text-align", "center").set("padding", "0 20px");

        // Barre de recherche centrée
        HorizontalLayout searchBar = new HorizontalLayout();
        searchBar.setWidth("90%");
        searchBar.setMaxWidth("600px");
        searchBar.addClassNames(LumoUtility.Background.BASE, LumoUtility.Padding.XSMALL, LumoUtility.BorderRadius.LARGE);

        mainSearch = new TextField();
        mainSearch.setPlaceholder("Rechercher un événement...");
        mainSearch.setPrefixComponent(VaadinIcon.SEARCH.create());
        mainSearch.setWidthFull();
        mainSearch.getStyle().set("border", "none");

        Button searchBtn = new Button("Chercher");
        searchBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        searchBar.add(mainSearch, searchBtn);
        searchBar.setFlexGrow(1, mainSearch);
        searchBar.setAlignItems(Alignment.CENTER);

        hero.add(title, searchBar);
        return hero;
    }

    private Component createFilterPanel() {
        VerticalLayout filters = new VerticalLayout();
        filters.addClassNames(LumoUtility.Background.BASE, LumoUtility.BoxShadow.SMALL, LumoUtility.BorderRadius.MEDIUM);

        filters.getStyle()
                .set("flex", "1 1 280px")
                .set("max-width", "100%");

        filters.add(new H4("Filtres"));

        // Configuration dynamique de la catégorie (Enum)
        catFilter.setItems(EventEntity.Categorie.values());
        catFilter.setItemLabelGenerator(categorie -> {
            String name = categorie.name().toLowerCase().replace("_", " ");
            return name.substring(0, 1).toUpperCase() + name.substring(1);
        });
        catFilter.setClearButtonVisible(true);
        catFilter.addValueChangeListener(e -> updateList()); // Déclenche la mise à jour
        catFilter.setWidthFull();

        // Configuration Ville
        villeFilter.setPlaceholder("Ex: Casablanca...");
        villeFilter.setClearButtonVisible(true);
        villeFilter.setValueChangeMode(ValueChangeMode.LAZY); // Évite de requêter à chaque touche
        villeFilter.addValueChangeListener(e -> updateList());
        villeFilter.setWidthFull();

        // Configuration Date
        dateFilter.setClearButtonVisible(true);
        dateFilter.addValueChangeListener(e -> updateList());
        dateFilter.setWidthFull();

        filters.add(catFilter, villeFilter, dateFilter);
        return filters;
    }

    private void updateList() {
        eventGrid.removeAll();

        // Filtrage côté serveur (Stream)
        eventService.findAll().stream()
                .filter(event -> {
                    // Filtre Statut : On ne montre que les événements PUBLIÉS sur l'accueil
                    boolean isPublie = event.getStatut() == EventEntity.StatusEvent.PUBLIE;

                    // Filtre Catégorie
                    boolean matchesCat = catFilter.isEmpty() ||
                            event.getCategorie() == catFilter.getValue();

                    // Filtre Ville (Insensible à la casse)
                    boolean matchesVille = villeFilter.isEmpty() ||
                            (event.getVille() != null &&
                                    event.getVille().toLowerCase().contains(villeFilter.getValue().toLowerCase()));

                    // Filtre Date (Compare uniquement le jour)
                    boolean matchesDate = dateFilter.isEmpty() ||
                            (event.getDateDebut() != null &&
                                    event.getDateDebut().toLocalDate().equals(dateFilter.getValue()));

                    return isPublie && matchesCat && matchesVille && matchesDate;
                })
                .forEach(e -> eventGrid.add(new EventCard(e)));
    }

    private Component createEventDisplay() {
        VerticalLayout container = new VerticalLayout();
        container.setPadding(false);
        // Prend le reste de la place
        container.getStyle()
                .set("flex", "3 1 600px")
                .set("max-width", "100%")
                .set("box-sizing", "border-box");

        eventGrid.addClassNames(LumoUtility.Display.GRID, LumoUtility.Gap.MEDIUM);
        eventGrid.setWidthFull();
        // Grille fluide qui évite le débordement
        eventGrid.getStyle()
                .set("grid-template-columns", "repeat(auto-fill, minmax(280px, 1fr))")
                .set("width", "100%");

        container.add(new H3("Populaires"), eventGrid);
        return container;
    }

}