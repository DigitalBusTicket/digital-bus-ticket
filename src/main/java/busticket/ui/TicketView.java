package busticket.ui;

import busticket.model.Bus;
import busticket.model.Driver;
import busticket.model.Ticket;
import busticket.model.Trip;
import busticket.model.User;
import busticket.util.QrUtil;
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
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

// Boarding-pass style ticket view with QR code and PNG image export.
public class TicketView extends BorderPane {
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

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

        Label refLabel = new Label("Reference: " + ticket.getReference());
        refLabel.getStyleClass().add("subtitle-label");

        GridPane details = new GridPane();
        details.setHgap(18);
        details.setVgap(8);

        details.add(new Label("Passenger:"), 0, 0);
        details.add(new Label(ticket.getPassengerName()), 1, 0);
        details.add(new Label("Route:"), 0, 1);
        details.add(new Label(trip.getOrigin() + " -> " + trip.getDestination()), 1, 1);
        details.add(new Label("Date:"), 0, 2);
        details.add(new Label(trip.getDate().toString()), 1, 2);
        details.add(new Label("Departure:"), 0, 3);
        details.add(new Label(trip.getDeparture().format(TIME_FMT)), 1, 3);
        details.add(new Label("Expected arrival:"), 0, 4);
        details.add(new Label(trip.getExpectedArrival().format(TIME_FMT)), 1, 4);
        details.add(new Label("Seat:"), 0, 5);
        details.add(new Label(String.valueOf(ticket.getSeatNumber())), 1, 5);
        details.add(new Label("Bus Plate:"), 0, 6);
        details.add(new Label(plate), 1, 6);
        details.add(new Label("Driver:"), 0, 7);
        details.add(new Label(driverName + " (" + driverPhone + ")"), 1, 7);
        details.add(new Label("Amount:"), 0, 8);
        details.add(new Label(String.format(Locale.US, "%.2f", ticket.getAmount())), 1, 8);
        details.add(new Label("Transaction ID:"), 0, 9);
        details.add(new Label(ticket.getPaymentTxnId()), 1, 9);
        details.add(new Label("Status:"), 0, 10);
        details.add(new Label(ticket.getStatus()), 1, 10);

        Image qrImage = QrUtil.makeQr(ticket.getReference(), 180);
        ImageView qrView = new ImageView(qrImage);
        qrView.setFitWidth(180);
        qrView.setFitHeight(180);
        qrView.setPreserveRatio(true);

        VBox qrBox = new VBox(8, qrView, new Label("Scan at boarding"));
        qrBox.setAlignment(Pos.CENTER);

        HBox body = new HBox(28, details, qrBox);
        body.setAlignment(Pos.CENTER_LEFT);

        boardingPassCard.getChildren().addAll(passHeader, refLabel, body);
        boardingPassCard.getStyleClass().add("card");
        boardingPassCard.setPadding(new Insets(24));
        boardingPassCard.setMaxWidth(760);

        Button saveImageButton = new Button("Save as image");
        saveImageButton.setOnAction(e -> handleSaveImage());

        Button backButton = new Button("Back to start");
        backButton.getStyleClass().add("secondary-button");
        backButton.setOnAction(e -> app.showWelcome());

        HBox actions = new HBox(14, saveImageButton, backButton, statusLabel);
        actions.setAlignment(Pos.CENTER_LEFT);

        VBox wrapper = new VBox(16, boardingPassCard, actions);
        wrapper.setAlignment(Pos.CENTER);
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
