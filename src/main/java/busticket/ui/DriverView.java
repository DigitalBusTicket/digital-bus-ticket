package busticket.ui;

import busticket.exceptions.InvalidTicketException;
import busticket.model.Bus;
import busticket.model.Driver;
import busticket.model.Ticket;
import busticket.model.Trip;
import busticket.util.FileManager;
import busticket.util.TimeFormat;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Optional;

// Driver boarding screen for scanning QR ticket references and finishing trips.
public class DriverView extends BorderPane {
    private App app;
    private Driver driver;
    private Trip selectedTrip;

    private TableView<Trip> tripTable;
    private VBox boardingBox;
    private Label boardingHeaderLabel;
    private TextField refField;
    private Button checkButton;
    private Label resultBanner;
    private TableView<Ticket> passengerTable;
    private Button finishButton;

    public DriverView(App app, Driver driver) {
        this.app = app;
        this.driver = driver;
        this.tripTable = new TableView<>();
        this.boardingBox = new VBox(12);
        this.boardingHeaderLabel = new Label("Select a trip above to start boarding.");
        this.refField = new TextField();
        this.checkButton = new Button("Check");
        this.resultBanner = new Label("Ready to scan ticket.");
        this.passengerTable = new TableView<>();
        this.finishButton = new Button("Finish trip");

        buildUI();
        refreshTrips();
    }

    private void buildUI() {
        setPadding(new Insets(16));

        Label titleLabel = new Label("Driver Boarding: " + driver.getName()
                + " (Bus " + driver.getBusCode() + ")");
        titleLabel.getStyleClass().add("title-label");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button logoutButton = new Button("Logout");
        logoutButton.getStyleClass().add("secondary-button");
        logoutButton.setOnAction(e -> app.showLogin());

        HBox topBar = new HBox(12, titleLabel, spacer, logoutButton);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(0, 0, 12, 0));
        setTop(topBar);

        setupTripTable();
        tripTable.setPrefHeight(225);
        tripTable.setMinHeight(200);
        tripTable.getSelectionModel().selectedItemProperty().addListener((obs, oldTrip, newTrip) -> {
            if (newTrip != null) {
                openTrip(newTrip);
            }
        });

        setupBoardingSection();

        VBox content = new VBox(14, tripTable, boardingBox);
        VBox.setVgrow(boardingBox, Priority.ALWAYS);
        setCenter(content);
    }

    private void setupTripTable() {
        TableColumn<Trip, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(cell -> new SimpleStringProperty(TimeFormat.date(cell.getValue().getDate())));

        TableColumn<Trip, String> routeCol = new TableColumn<>("Route");
        routeCol.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getOrigin() + " -> " + cell.getValue().getDestination()));

        TableColumn<Trip, String> departsCol = new TableColumn<>("Departs");
        departsCol.setCellValueFactory(cell ->
                new SimpleStringProperty(TimeFormat.time(cell.getValue().getDeparture())));

        TableColumn<Trip, String> bookedCol = new TableColumn<>("Booked / Capacity");
        bookedCol.setCellValueFactory(cell -> {
            Trip t = cell.getValue();
            return new SimpleStringProperty(t.getTickets().size() + " / " + t.getCapacity());
        });

        TableColumn<Trip, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getStatus()));

        tripTable.getColumns().setAll(dateCol, routeCol, departsCol, bookedCol, statusCol);
        tripTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tripTable.setPlaceholder(new Label("No trips scheduled for bus " + driver.getBusCode()));
    }

    private void setupBoardingSection() {
        boardingHeaderLabel.getStyleClass().add("subtitle-label");

        refField.setPromptText("Scan QR or type ticket reference and press Enter");
        refField.setPrefWidth(380);
        refField.setOnAction(e -> handleCheckIn());

        checkButton.setOnAction(e -> handleCheckIn());

        finishButton.getStyleClass().add("secondary-button");
        finishButton.setOnAction(e -> handleFinishTrip());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox scanBar = new HBox(10, refField, checkButton, spacer, finishButton);
        scanBar.setAlignment(Pos.CENTER_LEFT);

        resultBanner.setMaxWidth(Double.MAX_VALUE);
        resultBanner.getStyleClass().add("card");

        setupPassengerTable();

        boardingBox.getChildren().addAll(boardingHeaderLabel, scanBar, resultBanner, passengerTable);
        boardingBox.getStyleClass().add("card");
        VBox.setVgrow(passengerTable, Priority.ALWAYS);
        boardingBox.setVisible(false);
    }

    private void setupPassengerTable() {
        TableColumn<Ticket, String> seatCol = new TableColumn<>("Seat");
        seatCol.setCellValueFactory(cell -> new SimpleStringProperty(String.valueOf(cell.getValue().getSeatNumber())));

        TableColumn<Ticket, String> nameCol = new TableColumn<>("Passenger Name");
        nameCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getPassengerName()));

        TableColumn<Ticket, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().isBoarded() ? "Boarded" : "Waiting"));

        passengerTable.getColumns().setAll(seatCol, nameCol, statusCol);
        passengerTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private void refreshTrips() {
        ArrayList<Trip> driverTrips = new ArrayList<>();
        for (Trip trip : app.getTrips().values()) {
            if ("CANCELLED".equals(trip.getStatus())) {
                continue;
            }
            if (trip.getBusCode().equals(driver.getBusCode())) {
                driverTrips.add(trip);
            }
        }
        // Keep SCHEDULED trips first and FINISHED trips at the bottom.
        driverTrips.sort(Comparator
                .comparing((Trip t) -> "FINISHED".equals(t.getStatus()) ? 1 : 0)
                .thenComparing(Trip::getDate)
                .thenComparing(Trip::getDeparture));
        tripTable.getItems().setAll(driverTrips);

        if (!driverTrips.isEmpty() && selectedTrip == null) {
            tripTable.getSelectionModel().selectFirst();
        }
    }

    private void openTrip(Trip trip) {
        this.selectedTrip = trip;
        boardingBox.setVisible(true);
        if ("FINISHED".equals(trip.getStatus())) {
            resetBanner("This trip is finished");
        } else {
            resetBanner("Ready to scan ticket.");
        }
        refreshBoardingDetails();
        if (!"FINISHED".equals(trip.getStatus())) {
            Platform.runLater(() -> refField.requestFocus());
        }
    }

    private void refreshBoardingDetails() {
        if (selectedTrip == null) {
            return;
        }
        Bus bus = app.getBuses().get(selectedTrip.getBusCode());
        String plate = (bus == null) ? "-" : bus.getPlate();
        int booked = selectedTrip.getTickets().size();
        int boarded = selectedTrip.getBoardedCount();

        boardingHeaderLabel.setText(selectedTrip.getOrigin() + " -> " + selectedTrip.getDestination()
                + "   |   " + TimeFormat.date(selectedTrip.getDate())
                + " " + TimeFormat.time(selectedTrip.getDeparture())
                + "   |   Arrival: " + TimeFormat.arrival(selectedTrip.getExpectedArrival(), selectedTrip.isArrivesNextDay())
                + "   |   Plate: " + plate
                + "   |   Boarded " + boarded + " / " + booked
                + "   [" + selectedTrip.getStatus() + "]");

        ArrayList<Ticket> list = new ArrayList<>(selectedTrip.getTickets().values());
        list.sort(Comparator.comparingInt(Ticket::getSeatNumber));
        passengerTable.getItems().setAll(list);
        passengerTable.refresh();
        tripTable.refresh();

        boolean finished = "FINISHED".equals(selectedTrip.getStatus());
        checkButton.setDisable(finished);
        finishButton.setDisable(finished);
        refField.setDisable(finished);
    }

    private void handleCheckIn() {
        if (selectedTrip == null) {
            return;
        }
        if ("FINISHED".equals(selectedTrip.getStatus())) {
            showBanner("This trip is finished", false);
            return;
        }

        try {
            Ticket ticket = selectedTrip.checkIn(refField.getText());
            FileManager.saveTickets(app.getTrips());
            showBanner("VALID: " + ticket.getPassengerName() + ", Seat " + ticket.getSeatNumber(), true);
            refreshBoardingDetails();
        } catch (InvalidTicketException ex) {
            showBanner(ex.getMessage(), false);
        } finally {
            refField.clear();
            if (!"FINISHED".equals(selectedTrip.getStatus())) {
                Platform.runLater(() -> refField.requestFocus());
            }
        }
    }

    private void handleFinishTrip() {
        if (selectedTrip == null || "FINISHED".equals(selectedTrip.getStatus())) {
            return;
        }

        int notBoarded = selectedTrip.getTickets().size() - selectedTrip.getBoardedCount();
        String message;
        if (notBoarded == 0) {
            message = "All booked passengers have boarded. Finish the trip?";
        } else if (notBoarded == 1) {
            message = "1 passenger has not boarded. Finish the trip anyway?";
        } else {
            message = notBoarded + " passengers have not boarded. Finish the trip anyway?";
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Finish Trip");
        alert.setHeaderText(message);
        alert.setContentText("Once finished, no more passengers can board this trip.");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            selectedTrip.finish();
            FileManager.saveTrips(app.getTrips());
            FileManager.saveTickets(app.getTrips());
            resetBanner("This trip is finished");
            refreshTrips();
            refreshBoardingDetails();
        }
    }

    private void showBanner(String message, boolean valid) {
        resultBanner.getStyleClass().removeAll("card", "banner-valid", "banner-error");
        resultBanner.getStyleClass().add(valid ? "banner-valid" : "banner-error");
        resultBanner.setText(message);
    }

    private void resetBanner(String message) {
        resultBanner.getStyleClass().removeAll("banner-valid", "banner-error");
        if (!resultBanner.getStyleClass().contains("card")) {
            resultBanner.getStyleClass().add("card");
        }
        resultBanner.setText(message);
    }

    public App getApp() {
        return app;
    }

    public Driver getDriver() {
        return driver;
    }

    public Trip getSelectedTrip() {
        return selectedTrip;
    }

    public TableView<Trip> getTripTable() {
        return tripTable;
    }

    public TableView<Ticket> getPassengerTable() {
        return passengerTable;
    }
}
