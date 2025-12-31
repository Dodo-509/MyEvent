package com.MyEvent.PublicViews.ui.EventList;

import com.MyEvent.Event.EventEntity;
import com.MyEvent.Event.EventService;
import com.MyEvent.PublicViews.ui.HomeView.EventCard;
import com.MyEvent.base.ui.MainLayout;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.theme.lumo.LumoUtility;

import java.util.List;

@PageTitle("Explorer les événements | MyEvent")
@Route(value = "events", layout = MainLayout.class)
@AnonymousAllowed
public class EventListView extends VerticalLayout {

    private final EventService eventService;
    private final Div eventGrid = new Div();

    // Filtres
    private TextField searchField;
    private ComboBox<EventEntity.Categorie> categoryFilter;
    private DatePicker dateDebut;
    private DatePicker dateFin;
    private TextField villeFilter;
    private NumberField prixMin;
    private NumberField prixMax;
    private ComboBox<String> sortCombo;

    public EventListView(EventService eventService) {
        this.eventService = eventService;

        setSpacing(false);
        setPadding(false);
        setWidthFull();
        this.getStyle().setMarginBottom(LumoUtility.Margin.Bottom.XSMALL);
        getElement().getStyle().set("overflow-x", "hidden");

        add(createPageHeader());

        // Conteneur principal flexible
        FlexLayout content = new FlexLayout();
        content.setWidthFull();
        content.getStyle().set("flex-wrap", "wrap");
        content.setAlignItems(FlexComponent.Alignment.START);

        content.add(createFilterSidebar(), createMainContentArea());

        add(content);
        updateList();
    }

    private Component createPageHeader() {
        HorizontalLayout header = new HorizontalLayout();
        header.setWidthFull();
        header.addClassNames(LumoUtility.Padding.Vertical.MEDIUM, LumoUtility.Padding.Horizontal.LARGE,
                LumoUtility.Background.CONTRAST_5, LumoUtility.Border.BOTTOM);
        header.setAlignItems(Alignment.CENTER);
        header.setJustifyContentMode(JustifyContentMode.BETWEEN);

        H2 title = new H2("Tous les événements");
        title.addClassNames(LumoUtility.Margin.NONE, LumoUtility.FontSize.XLARGE);

        // CORRECTION 2 : Bouton de tri qui se rétrécit
        sortCombo = new ComboBox<>();
        sortCombo.setPlaceholder("Trier par");
        sortCombo.setItems("Date", "Prix croissant", "Prix décroissant");
        sortCombo.getStyle()
                .set("max-width", "180px") // Limite la largeur sur Desktop
                .set("min-width", "120px") // Permet de rétrécir sur Mobile
                .set("flex-shrink", "1");

        header.add(title, sortCombo);
        return header;
    }

    private Component createFilterSidebar() {
        VerticalLayout sidebar = new VerticalLayout();
        sidebar.addClassNames(LumoUtility.Padding.LARGE, LumoUtility.Border.RIGHT);
        sidebar.setSpacing(true);

        // Responsivité Sidebar
        sidebar.getStyle()
                .set("flex", "1 1 280px")
                .set("max-width", "350px")
                .set("box-sizing", "border-box");

        sidebar.add(new H4("Filtres"));

        searchField = new TextField("Mot-clé");
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setValueChangeMode(ValueChangeMode.LAZY);

        categoryFilter = new ComboBox<>("Catégorie");
        categoryFilter.setItems(EventEntity.Categorie.values());

        villeFilter = new TextField("Ville");
        villeFilter.setPrefixComponent(VaadinIcon.MAP_MARKER.create());

        dateDebut = new DatePicker("À partir du");
        dateFin = new DatePicker("Jusqu'au");

        // CORRECTION 1 : Plage de prix responsive (un après l'autre si pas de place)
        FlexLayout priceWrapper = new FlexLayout();
        priceWrapper.getStyle().set("flex-wrap", "wrap").set("gap", "10px");
        priceWrapper.setWidthFull();

        prixMin = new NumberField("Prix Min");
        prixMax = new NumberField("Prix Max");

        // On force les champs prix à prendre 100% quand ils wrappent
        prixMin.getStyle().set("flex", "1 1 120px");
        prixMax.getStyle().set("flex", "1 1 120px");

        priceWrapper.add(prixMin, prixMax);

        Button resetBtn = new Button("Réinitialiser", VaadinIcon.REFRESH.create(), e -> clearFilters());
        resetBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        sidebar.add(searchField, categoryFilter, villeFilter, dateDebut, dateFin, priceWrapper, resetBtn);

        // Appliquer FullWidth à tous les composants directs de la sidebar
        sidebar.getChildren().forEach(c -> {
            if(c instanceof com.vaadin.flow.component.HasSize) ((com.vaadin.flow.component.HasSize) c).setWidthFull();
        });

        return sidebar;
    }

    private Component createMainContentArea() {
        VerticalLayout main = new VerticalLayout();
        main.setPadding(true);
        main.getStyle().set("flex", "3 1 500px");

        eventGrid.addClassNames(LumoUtility.Display.GRID, LumoUtility.Gap.MEDIUM);
        eventGrid.setWidthFull();
        eventGrid.getStyle().set("grid-template-columns", "repeat(auto-fill, minmax(280px, 1fr))");

        main.add(eventGrid);
        return main;
    }

    private void updateList() {
        eventGrid.removeAll();
        List<EventEntity> events = eventService.findAll();
        if (events != null) {
            events.forEach(event -> eventGrid.add(new EventCard(event)));
        }
    }

    private void clearFilters() {
        searchField.clear();
        categoryFilter.clear();
        villeFilter.clear();
        dateDebut.clear();
        dateFin.clear();
        prixMin.clear();
        prixMax.clear();
        updateList();
    }
}