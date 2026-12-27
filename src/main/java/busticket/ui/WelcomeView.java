package busticket.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

// Landing screen for passengers with booking, ticket lookup, and staff login link.
public class WelcomeView extends VBox {
    private App app;
    private Button bookButton;
    private Button myTicketButton;
    private Hyperlink staffLoginLink;

    public WelcomeView(App app) {
        this.app = app;
        this.bookButton = new Button("Book a ticket");
        this.myTicketButton = new Button("My ticket");
        this.staffLoginLink = new Hyperlink("Staff login");
        buildUI();
    }

    private void buildUI() {
        setAlignment(Pos.CENTER);
        setSpacing(24);
        setPadding(new Insets(40));

        Label titleLabel = new Label("Intercity Digital Bus Ticket System");
        titleLabel.getStyleClass().add("title-label");

        Label subtitleLabel = new Label("Fast intercity seat booking and QR boarding");
        subtitleLabel.getStyleClass().add("subtitle-label");

        bookButton.setPrefWidth(260);
        bookButton.setMinHeight(56);
        bookButton.setStyle("-fx-font-size: 19px;");
        bookButton.setOnAction(e -> app.showSearch());

        myTicketButton.setPrefWidth(260);
        myTicketButton.getStyleClass().add("secondary-button");
        myTicketButton.setOnAction(e -> app.showFindTicket());

        staffLoginLink.setStyle("-fx-font-size: 14px;");
        staffLoginLink.setOnAction(e -> app.showLogin());

        VBox card = new VBox(16, titleLabel, subtitleLabel, bookButton, myTicketButton, staffLoginLink);
        card.getStyleClass().add("card");
        card.setMaxWidth(560);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(36));

        getChildren().add(card);
    }

    public App getApp() {
        return app;
    }

    public Button getBookButton() {
        return bookButton;
    }

    public Button getMyTicketButton() {
        return myTicketButton;
    }

    public Hyperlink getStaffLoginLink() {
        return staffLoginLink;
    }
}
