package busticket.ui;

import busticket.model.Trip;
import busticket.util.TicketFinder;
import busticket.util.TimeFormat;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.List;

// Screen for passengers to recover tickets using full name, phone number, and travel date.
public class FindTicketView extends VBox {
    private App app;
    private TextField nameField;
    private TextField phoneField;
    private DatePicker datePicker;
    private Label errorLabel;
    private VBox matchesBox;
    private ScrollPane matchesScroll;

    public FindTicketView(App app) {
        this.app = app;
        this.nameField = new TextField();
        this.phoneField = new TextField();
        this.datePicker = new DatePicker();
        this.errorLabel = new Label();
        this.matchesBox = new VBox(8);
        this.matchesScroll = new ScrollPane(matchesBox);
        buildUI();
    }

    private void buildUI() {
        setAlignment(Pos.CENTER);
        setSpacing(18);
        setPadding(new Insets(30));

        Label titleLabel = new Label("Find My Ticket");
        titleLabel.getStyleClass().add("title-label");

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(12);
        form.setAlignment(Pos.CENTER);

        nameField.setPromptText("Passenger full name");
        nameField.setPrefWidth(280);
        phoneField.setPromptText("09xxxxxxxx or 07xxxxxxxx");
        phoneField.setPrefWidth(280);
        datePicker.setPromptText("Choose travel date");
        datePicker.setPrefWidth(280);

        form.add(new Label("Full name:"), 0, 0);
        form.add(nameField, 1, 0);
        form.add(new Label("Phone number:"), 0, 1);
        form.add(phoneField, 1, 1);
        form.add(new Label("Travel date:"), 0, 2);
        form.add(datePicker, 1, 2);

        Button findButton = new Button("Find");
        findButton.setOnAction(e -> handleFind());

        Button backButton = new Button("Back");
        backButton.getStyleClass().add("secondary-button");
        backButton.setOnAction(e -> app.showWelcome());

        HBox buttons = new HBox(12, backButton, findButton);
        buttons.setAlignment(Pos.CENTER);

        errorLabel.getStyleClass().add("error-label");
        errorLabel.setWrapText(true);

        matchesBox.setPadding(new Insets(4));
        matchesScroll.setFitToWidth(true);
        matchesScroll.setPrefHeight(180);
        matchesScroll.setVisible(false);
        matchesScroll.setManaged(false);

        VBox card = new VBox(16, titleLabel, form, buttons, errorLabel, matchesScroll);
        card.getStyleClass().add("card");
        card.setMaxWidth(640);
        card.setAlignment(Pos.CENTER);

        getChildren().add(card);
    }

    private void handleFind() {
        String name = Trip.cleanText(nameField.getText());
        String phone = Trip.cleanText(phoneField.getText());
        LocalDate travelDate = datePicker.getValue();

        clearMatches();

        if (name.isEmpty()) {
            errorLabel.setText("Enter your full name");
            return;
        }
        if (!phone.matches("(09|07)\\d{8}")) {
            errorLabel.setText("Enter a valid 10-digit phone number starting with 09 or 07");
            return;
        }
        if (travelDate == null) {
            errorLabel.setText("Choose a travel date");
            return;
        }

        List<TicketFinder.Result> matches = TicketFinder.find(app.getTrips(), name, phone, travelDate);
        if (matches.isEmpty()) {
            errorLabel.setText("No ticket found with these details");
            return;
        }

        errorLabel.setText("");
        if (matches.size() == 1) {
            TicketFinder.Result single = matches.get(0);
            app.showTicket(single.getTicket(), single.getTrip());
            return;
        }

        showMatchesList(matches);
    }

    private void clearMatches() {
        matchesBox.getChildren().clear();
        matchesScroll.setVisible(false);
        matchesScroll.setManaged(false);
    }

    private void showMatchesList(List<TicketFinder.Result> matches) {
        Label heading = new Label("Multiple tickets found. Select one:");
        heading.getStyleClass().add("subtitle-label");
        matchesBox.getChildren().add(heading);

        for (TicketFinder.Result match : matches) {
            Trip trip = match.getTrip();
            String summary = trip.getOrigin() + " -> " + trip.getDestination()
                    + "   |   " + TimeFormat.time(trip.getDeparture())
                    + "   |   Seat " + match.getTicket().getSeatNumber();

            Label infoLabel = new Label(summary);
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Button openButton = new Button("Select");
            openButton.setOnAction(e -> app.showTicket(match.getTicket(), trip));

            HBox row = new HBox(12, infoLabel, spacer, openButton);
            row.getStyleClass().add("card");
            row.setAlignment(Pos.CENTER_LEFT);
            matchesBox.getChildren().add(row);
        }

        matchesScroll.setVisible(true);
        matchesScroll.setManaged(true);
    }

    public App getApp() {
        return app;
    }

    public TextField getNameField() {
        return nameField;
    }

    public TextField getPhoneField() {
        return phoneField;
    }

    public DatePicker getDatePicker() {
        return datePicker;
    }

    public Label getErrorLabel() {
        return errorLabel;
    }
}
