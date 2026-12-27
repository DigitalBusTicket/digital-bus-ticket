package busticket.ui;

import busticket.model.Bus;
import busticket.model.Trip;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Locale;

// Passenger search screen displaying matching available scheduled trips as cards.
public class SearchView extends BorderPane {
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private App app;
    private TextField fromField;
    private TextField toField;
    private DatePicker datePicker;
    private VBox resultsBox;

    public SearchView(App app) {
        this.app = app;
        this.fromField = new TextField();
        this.toField = new TextField();
        this.datePicker = new DatePicker();
        this.resultsBox = new VBox(12);

        buildUI();
        performSearch();
    }

    private void buildUI() {
        setPadding(new Insets(16));

        Label titleLabel = new Label("Search Intercity Trips");
        titleLabel.getStyleClass().add("title-label");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button backButton = new Button("Back");
        backButton.getStyleClass().add("secondary-button");
        backButton.setOnAction(e -> app.showWelcome());

        HBox topBar = new HBox(12, titleLabel, spacer, backButton);
        topBar.setAlignment(Pos.CENTER_LEFT);

        fromField.setPromptText("From (origin)");
        fromField.setPrefWidth(180);
        toField.setPromptText("To (destination)");
        toField.setPrefWidth(180);
        datePicker.setPromptText("Any upcoming date");
        datePicker.setPrefWidth(180);

        Button searchButton = new Button("Search");
        searchButton.setOnAction(e -> performSearch());

        Button clearButton = new Button("Show All");
        clearButton.getStyleClass().add("secondary-button");
        clearButton.setOnAction(e -> {
            fromField.clear();
            toField.clear();
            datePicker.setValue(null);
            performSearch();
        });

        HBox searchBar = new HBox(10,
                new Label("From:"), fromField,
                new Label("To:"), toField,
                new Label("Date:"), datePicker,
                searchButton, clearButton);
        searchBar.setAlignment(Pos.CENTER_LEFT);
        searchBar.setPadding(new Insets(12, 0, 12, 0));

        VBox header = new VBox(8, topBar, searchBar);
        setTop(header);

        resultsBox.setPadding(new Insets(4));
        ScrollPane scrollPane = new ScrollPane(resultsBox);
        scrollPane.setFitToWidth(true);
        setCenter(scrollPane);
    }

    private void performSearch() {
        resultsBox.getChildren().clear();

        String fromQuery = fromField.getText().trim().toLowerCase();
        String toQuery = toField.getText().trim().toLowerCase();
        LocalDate selectedDate = datePicker.getValue();
        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();

        ArrayList<Trip> matches = new ArrayList<>();
        for (Trip trip : app.getTrips().values()) {
            if (!"SCHEDULED".equals(trip.getStatus()) || trip.isFull()) {
                continue;
            }
            // Exclude past dates and today's trips that already departed.
            if (trip.getDate().isBefore(today)) {
                continue;
            }
            if (trip.getDate().isEqual(today) && trip.getDeparture().isBefore(now)) {
                continue;
            }
            if (selectedDate != null && !trip.getDate().isEqual(selectedDate)) {
                continue;
            }
            if (!fromQuery.isEmpty() && !trip.getOrigin().toLowerCase().contains(fromQuery)) {
                continue;
            }
            if (!toQuery.isEmpty() && !trip.getDestination().toLowerCase().contains(toQuery)) {
                continue;
            }
            matches.add(trip);
        }

        matches.sort(Comparator.comparing(Trip::getDate).thenComparing(Trip::getDeparture));

        if (matches.isEmpty()) {
            Label emptyLabel = new Label("No matching scheduled trips found.");
            emptyLabel.getStyleClass().add("error-label");
            resultsBox.getChildren().add(emptyLabel);
            return;
        }

        for (Trip trip : matches) {
            resultsBox.getChildren().add(createTripCard(trip));
        }
    }

    private HBox createTripCard(Trip trip) {
        Bus bus = app.getBuses().get(trip.getBusCode());
        String plate = (bus == null) ? "-" : bus.getPlate();

        Label routeLabel = new Label(trip.getOrigin() + " -> " + trip.getDestination());
        routeLabel.getStyleClass().add("subtitle-label");

        Label timeLabel = new Label("Date: " + trip.getDate()
                + "   |   Departure: " + trip.getDeparture().format(TIME_FMT)
                + "   |   Expected arrival: " + trip.getExpectedArrival().format(TIME_FMT));

        Label busLabel = new Label("Bus Plate: " + plate
                + "   |   Fare: " + String.format(Locale.US, "%.2f", trip.getFare())
                + "   |   Free seats: " + trip.getFreeSeats() + " / " + trip.getCapacity());

        VBox info = new VBox(6, routeLabel, timeLabel, busLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button selectButton = new Button("Select");
        selectButton.setOnAction(e -> app.showBooking(trip));

        HBox card = new HBox(16, info, spacer, selectButton);
        card.getStyleClass().add("card");
        card.setAlignment(Pos.CENTER_LEFT);
        return card;
    }

    public App getApp() {
        return app;
    }

    public TextField getFromField() {
        return fromField;
    }

    public TextField getToField() {
        return toField;
    }

    public DatePicker getDatePicker() {
        return datePicker;
    }
}
