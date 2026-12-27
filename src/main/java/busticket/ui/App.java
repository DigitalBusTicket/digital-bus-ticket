package busticket.ui;

import busticket.model.Administrator;
import busticket.model.Bus;
import busticket.model.Driver;
import busticket.model.Ticket;
import busticket.model.Trip;
import busticket.model.User;
import busticket.util.FileManager;
import busticket.util.SampleData;
import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.net.URL;
import java.util.HashMap;

// Main JavaFX entry point managing shared state and screen navigation.
public class App extends Application {
    private Stage primaryStage;
    private Scene scene;
    private HashMap<String, Bus> buses;
    private HashMap<String, User> users;
    private HashMap<String, Trip> trips;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        SampleData.seedIfEmpty();
        this.buses = FileManager.loadBuses();
        this.users = FileManager.loadUsers();
        this.trips = FileManager.loadTrips(buses);
        FileManager.loadTickets(trips);

        this.scene = new Scene(new VBox(), 1000, 650);
        URL css = getClass().getResource("/style.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }

        stage.setTitle("Intercity Digital Bus Ticket System");
        stage.setScene(scene);
        stage.setOnCloseRequest(e -> saveAll());

        showWelcome();
        stage.show();
    }

    public void setRoot(Parent root) {
        scene.setRoot(root);
    }

    public void showWelcome() {
        setRoot(new WelcomeView(this));
    }

    public void showSearch() {
        setRoot(new SearchView(this));
    }

    public void showFindTicket() {
        setRoot(new FindTicketView(this));
    }

    public void showBooking(Trip trip) {
        setRoot(new BookingView(this, trip));
    }

    public void showTicket(Ticket ticket, Trip trip) {
        setRoot(new TicketView(this, ticket, trip));
    }

    public void showLogin() {
        setRoot(new LoginView(this));
    }

    public void showAdmin(Administrator admin) {
        setRoot(new AdminView(this, admin));
    }

    public void showDriver(Driver driver) {
        setRoot(new DriverView(this, driver));
    }

    public void saveAll() {
        FileManager.saveBuses(buses);
        FileManager.saveUsers(users);
        FileManager.saveTrips(trips);
        FileManager.saveTickets(trips);
    }

    public Stage getPrimaryStage() {
        return primaryStage;
    }

    public HashMap<String, Bus> getBuses() {
        return buses;
    }

    public HashMap<String, User> getUsers() {
        return users;
    }

    public HashMap<String, Trip> getTrips() {
        return trips;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
