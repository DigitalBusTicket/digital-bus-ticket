package busticket.ui;

import busticket.exceptions.BusFullException;
import busticket.exceptions.InvalidInputException;
import busticket.model.Bus;
import busticket.model.Driver;
import busticket.model.Ticket;
import busticket.model.Trip;
import busticket.model.User;
import busticket.payment.TelebirrPayment;
import busticket.util.FileManager;
import busticket.util.TimeFormat;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.Locale;
import java.util.Optional;

// Passenger booking screen for entering traveler info and paying the driver via Telebirr.
public class BookingView extends BorderPane {
    private App app;
    private Trip trip;
    private TextField nameField;
    private TextField phoneField;
    private Button payButton;
    private Label statusLabel;
    private boolean payingInProgress;

    public BookingView(App app, Trip trip) {
        this.app = app;
        this.trip = trip;
        this.nameField = new TextField();
        this.phoneField = new TextField();
        this.payButton = new Button("Pay");
        this.statusLabel = new Label();
        this.payingInProgress = false;
        buildUI();
    }

    private void buildUI() {
        setPadding(new Insets(20));

        Label titleLabel = new Label("Book Ticket");
        titleLabel.getStyleClass().add("title-label");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button backButton = new Button("Back");
        backButton.getStyleClass().add("secondary-button");
        backButton.setOnAction(e -> app.showSearch());

        HBox topBar = new HBox(12, titleLabel, spacer, backButton);
        topBar.setAlignment(Pos.CENTER_LEFT);
        setTop(topBar);

        Bus bus = app.getBuses().get(trip.getBusCode());
        User user = (bus == null) ? null : app.getUsers().get(bus.getDriverUsername());
        Driver driver = (user instanceof Driver) ? (Driver) user : null;
        String driverName = (driver == null) ? "Driver" : driver.getName();
        String telebirrNumber = (driver == null) ? "" : driver.getTelebirrNumber();
        String plate = (bus == null) ? "-" : bus.getPlate();

        Label summaryTitle = new Label(trip.getOrigin() + " -> " + trip.getDestination());
        summaryTitle.getStyleClass().add("subtitle-label");
        Label summaryDetails = new Label("Date: " + TimeFormat.date(trip.getDate())
                + "   |   Departure: " + TimeFormat.time(trip.getDeparture())
                + "   |   Expected arrival: " + TimeFormat.arrival(trip.getExpectedArrival(), trip.isArrivesNextDay())
                + "\nBus Plate: " + plate
                + "   |   Free seats: " + trip.getFreeSeats() + " / " + trip.getCapacity());
        summaryDetails.setWrapText(true);

        VBox summaryCard = new VBox(8, summaryTitle, summaryDetails);
        summaryCard.getStyleClass().add("card");

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(12);

        nameField.setPromptText("Passenger full name");
        nameField.setPrefWidth(280);
        phoneField.setPromptText("09xxxxxxxx or 07xxxxxxxx");
        phoneField.setPrefWidth(280);

        Label amountValue = new Label(String.format(Locale.US, "%.2f", trip.getFare()));
        amountValue.getStyleClass().add("subtitle-label");

        form.add(new Label("Full Name:"), 0, 0);
        form.add(nameField, 1, 0);
        form.add(new Label("Phone Number:"), 0, 1);
        form.add(phoneField, 1, 1);
        form.add(new Label("Amount:"), 0, 2);
        form.add(amountValue, 1, 2);

        Label payingLabel = new Label("You are paying: " + driverName
                + ", Telebirr number " + maskPhone(telebirrNumber));
        payingLabel.getStyleClass().add("subtitle-label");

        payButton.setOnAction(e -> handlePay(telebirrNumber));

        statusLabel.getStyleClass().add("error-label");
        statusLabel.setWrapText(true);

        VBox formCard = new VBox(16, form, payingLabel, payButton, statusLabel);
        formCard.getStyleClass().add("card");

        VBox content = new VBox(18, summaryCard, formCard);
        content.setPadding(new Insets(16, 0, 0, 0));
        content.setMaxWidth(680);
        setCenter(content);
    }

    private void handlePay(String receiverTelebirr) {
        if (payingInProgress) {
            return;
        }
        payingInProgress = true;
        payButton.setDisable(true);
        boolean navigated = false;

        try {
            if (!"SCHEDULED".equals(trip.getStatus()) || trip.hasDeparted(TimeFormat.nowEat())) {
                statusLabel.setText("Error: Booking is closed because this trip has already departed.");
                return;
            }

            String name = Trip.cleanText(nameField.getText());
            String phone = Trip.cleanText(phoneField.getText());

            if (name.isEmpty()) {
                statusLabel.setText("Error: Passenger name is required");
                return;
            }
            if (!phone.matches("(09|07)\\d{8}")) {
                statusLabel.setText("Error: Payment failed");
                return;
            }
            if (name.contains(",") || phone.contains(",")) {
                statusLabel.setText("Error: Fields cannot contain commas.");
                return;
            }

            Ticket existing = trip.findTicketByPhone(phone);
            if (existing != null) {
                Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                confirm.setTitle("Duplicate Phone Number");
                confirm.setHeaderText("This phone number already has a ticket on this trip (seat "
                        + existing.getSeatNumber() + "). Buy another?");
                Optional<ButtonType> result = confirm.showAndWait();
                if (result.isEmpty() || result.get() != ButtonType.OK) {
                    return;
                }
            }

            Ticket ticket = trip.sell(name, phone, new TelebirrPayment(), receiverTelebirr);
            FileManager.saveTickets(app.getTrips());
            navigated = true;
            app.showTicket(ticket, trip);
        } catch (BusFullException | InvalidInputException ex) {
            statusLabel.setText("Error: " + ex.getMessage());
        } finally {
            if (!navigated) {
                payingInProgress = false;
                payButton.setDisable(false);
            }
        }
    }

    private String maskPhone(String phone) {
        if (phone == null || phone.length() < 6) {
            return "****";
        }
        return phone.substring(0, 2) + "****" + phone.substring(phone.length() - 4);
    }

    public App getApp() {
        return app;
    }

    public Trip getTrip() {
        return trip;
    }

    public TextField getNameField() {
        return nameField;
    }

    public TextField getPhoneField() {
        return phoneField;
    }
}
