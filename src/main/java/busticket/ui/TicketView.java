package busticket.ui;

import busticket.model.Bus;
import busticket.model.Driver;
import busticket.model.Ticket;
import busticket.model.Trip;
import busticket.model.User;
import busticket.util.QrUtil;
import busticket.util.TimeFormat;
import javafx.embed.swing.SwingFXUtils;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;
import java.util.Locale;

// Two-part boarding-pass style ticket view with QR stub and PNG image export.
public class TicketView extends BorderPane {
    private App app;
    private Ticket ticket;
    private Trip trip;
    private VBox boardingPassCard;
    private Label statusLabel;

    public TicketView(App app, Ticket ticket, Trip trip) {
        this.app = app;
        this.ticket = ticket;
        this.trip = trip;
        this.boardingPassCard = new VBox(14);
        this.statusLabel = new Label();
        buildUI();
    }

    private void buildUI() {
        setPadding(new Insets(20));

        Bus bus = app.getBuses().get(trip.getBusCode());
        User user = (bus == null) ? null : app.getUsers().get(bus.getDriverUsername());
        Driver driver = (user instanceof Driver) ? (Driver) user : null;

        String plate = (bus == null) ? "-" : bus.getPlate();
        String driverName = (driver == null) ? "-" : driver.getName();
        String driverPhone = (driver == null) ? "-" : driver.getPhone();

        Label passHeader = new Label("INTERCITY BUS BOARDING PASS");
        passHeader.getStyleClass().add("title-label");

        GridPane details = new GridPane();
        details.setHgap(18);
        details.setVgap(8);

        details.add(new Label("Passenger:"), 0, 0);
        details.add(new Label(ticket.getPassengerName()), 1, 0);
        details.add(new Label("Route:"), 0, 1);
        details.add(new Label(trip.getOrigin() + " -> " + trip.getDestination()), 1, 1);
        details.add(new Label("Date:"), 0, 2);
        details.add(new Label(TimeFormat.date(trip.getDate())), 1, 2);
        details.add(new Label("Departure:"), 0, 3);
        details.add(new Label(TimeFormat.time(trip.getDeparture())), 1, 3);
        details.add(new Label("Expected arrival:"), 0, 4);
        details.add(new Label(TimeFormat.arrival(trip.getExpectedArrival(), trip.isArrivesNextDay())), 1, 4);
        details.add(new Label("Bus Plate:"), 0, 5);
        details.add(new Label(plate), 1, 5);
        details.add(new Label("Driver:"), 0, 6);
        details.add(new Label(driverName + " (" + driverPhone + ")"), 1, 6);
        details.add(new Label("Amount:"), 0, 7);
        details.add(new Label(String.format(Locale.US, "%.2f ETB", ticket.getAmount())), 1, 7);
        details.add(new Label("Transaction ID:"), 0, 8);
        details.add(new Label(ticket.getPaymentTxnId()), 1, 8);

        Label timezoneNote = new Label("All times are East Africa Time (GMT+3)");

        VBox leftPart = new VBox(14, passHeader, details, timezoneNote);
        HBox.setHgrow(leftPart, Priority.ALWAYS);

        Region dashedDivider = new Region();
        dashedDivider.setPrefWidth(2);
        dashedDivider.setMinWidth(2);
        dashedDivider.setMaxHeight(Double.MAX_VALUE);
        dashedDivider.setStyle("-fx-border-color: #64748b; -fx-border-width: 0 2 0 0; -fx-border-style: dashed;");

        Label seatLabel = new Label("SEAT " + ticket.getSeatNumber());
        seatLabel.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #1d4ed8;");

        Image qrImage = QrUtil.makeQr(ticket.getReference(), 170);
        ImageView qrView = new ImageView(qrImage);
        qrView.setFitWidth(170);
        qrView.setFitHeight(170);
        qrView.setPreserveRatio(true);

        Label refLabel = new Label(ticket.getReference());
        refLabel.getStyleClass().add("subtitle-label");

        Label ticketStatusLabel = new Label("Status: " + ticket.getStatus());
        ticketStatusLabel.getStyleClass().add(ticket.isBoarded() ? "subtitle-label" : "success-label");

        VBox rightStub = new VBox(10, seatLabel, qrView, refLabel, ticketStatusLabel);
        rightStub.setAlignment(Pos.CENTER);
        rightStub.setMinWidth(220);

        HBox cardBody = new HBox(24, leftPart, dashedDivider, rightStub);
        cardBody.setAlignment(Pos.CENTER_LEFT);

        boardingPassCard.getChildren().add(cardBody);
        boardingPassCard.getStyleClass().add("card");
        boardingPassCard.setPadding(new Insets(24));
        boardingPassCard.setMaxWidth(820);

        Button saveImageButton = new Button("Save as image");
        saveImageButton.setOnAction(e -> handleSaveImage());

        Button backButton = new Button("Back to start");
        backButton.getStyleClass().add("secondary-button");
        backButton.setOnAction(e -> app.showWelcome());

        Label reminderLabel = new Label(
                "Save this ticket as an image. You can find it again with your name, phone number and travel date.");
        reminderLabel.setWrapText(true);

        HBox actions = new HBox(14, saveImageButton, backButton, statusLabel);
        actions.setAlignment(Pos.CENTER_LEFT);

        VBox wrapper = new VBox(14, boardingPassCard, reminderLabel, actions);
        wrapper.setAlignment(Pos.CENTER);
        wrapper.setMaxWidth(820);
        setCenter(wrapper);
    }

    private void handleSaveImage() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Save Boarding Pass");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PNG Image", "*.png"));
        chooser.setInitialFileName(ticket.getReference() + ".png");

        File file = chooser.showSaveDialog(app.getPrimaryStage());
        if (file == null) {
            return;
        }
        if (!file.getName().toLowerCase().endsWith(".png")) {
            file = new File(file.getParentFile(), file.getName() + ".png");
        }

        WritableImage snapshot = boardingPassCard.snapshot(new SnapshotParameters(), null);
        try {
            ImageIO.write(SwingFXUtils.fromFXImage(snapshot, null), "png", file);
            statusLabel.getStyleClass().removeAll("error-label", "success-label");
            statusLabel.getStyleClass().add("success-label");
            statusLabel.setText("Success: Saved to " + file.getName());
        } catch (IOException ex) {
            statusLabel.getStyleClass().removeAll("error-label", "success-label");
            statusLabel.getStyleClass().add("error-label");
            statusLabel.setText("Error: Could not save image (" + ex.getMessage() + ")");
        }
    }

    public App getApp() {
        return app;
    }

    public Ticket getTicket() {
        return ticket;
    }

    public Trip getTrip() {
        return trip;
    }

    public VBox getBoardingPassCard() {
        return boardingPassCard;
    }
}
