package busticket.ui;

import busticket.exceptions.DuplicateException;
import busticket.exceptions.InvalidInputException;
import busticket.model.Administrator;
import busticket.model.Bus;
import busticket.model.Driver;
import busticket.model.Trip;
import busticket.model.User;
import busticket.util.FileManager;
import busticket.util.PasswordUtil;
import busticket.util.ReportGenerator;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.Map;

// Administrator dashboard for registering buses/drivers, scheduling trips, and exporting sales.
public class AdminView extends BorderPane {
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private App app;
    private Administrator admin;

    private TableView<Bus> busTable;
    private Label busStatusLabel;
    private ComboBox<String> tripBusCombo;
    private TableView<Trip> tripTable;
    private Label tripStatusLabel;
    private TableView<Trip> salesTable;
    private Label salesStatusLabel;

    public AdminView(App app, Administrator admin) {
        this.app = app;
        this.admin = admin;
        this.busTable = new TableView<>();
        this.busStatusLabel = new Label();
        this.tripBusCombo = new ComboBox<>();
        this.tripTable = new TableView<>();
        this.tripStatusLabel = new Label();
        this.salesTable = new TableView<>();
        this.salesStatusLabel = new Label();

        buildUI();
        refreshAll();
    }

    private void buildUI() {
        setPadding(new Insets(16));

        Label headerLabel = new Label("Admin Dashboard (" + admin.getName() + ")");
        headerLabel.getStyleClass().add("title-label");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button logoutButton = new Button("Logout");
        logoutButton.getStyleClass().add("secondary-button");
        logoutButton.setOnAction(e -> app.showLogin());

        HBox topBar = new HBox(12, headerLabel, spacer, logoutButton);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(0, 0, 12, 0));
        setTop(topBar);

        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab busTab = new Tab("Buses and Drivers", createBusTab());
        Tab tripTab = new Tab("Trips", createTripTab());
        Tab salesTab = new Tab("Sales", createSalesTab());

        tabs.getTabs().addAll(busTab, tripTab, salesTab);
        setCenter(tabs);
    }

    private VBox createBusTab() {
        TextField codeField = new TextField();
        codeField.setPromptText("e.g. B102");
        TextField plateField = new TextField();
        plateField.setPromptText("e.g. AA-12345");
        TextField capacityField = new TextField();
        capacityField.setPromptText("e.g. 30");
        TextField driverNameField = new TextField();
        driverNameField.setPromptText("Driver full name");
        TextField phoneField = new TextField();
        phoneField.setPromptText("09xxxxxxxx");
        TextField telebirrField = new TextField();
        telebirrField.setPromptText("09xxxxxxxx");
        TextField usernameField = new TextField();
        usernameField.setPromptText("Driver username");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Driver password");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);
        form.add(new Label("Bus Code:"), 0, 0);
        form.add(codeField, 1, 0);
        form.add(new Label("Plate:"), 2, 0);
        form.add(plateField, 3, 0);
        form.add(new Label("Capacity:"), 0, 1);
        form.add(capacityField, 1, 1);
        form.add(new Label("Driver Name:"), 2, 1);
        form.add(driverNameField, 3, 1);
        form.add(new Label("Driver Phone:"), 0, 2);
        form.add(phoneField, 1, 2);
        form.add(new Label("Telebirr No:"), 2, 2);
        form.add(telebirrField, 3, 2);
        form.add(new Label("Username:"), 0, 3);
        form.add(usernameField, 1, 3);
        form.add(new Label("Password:"), 2, 3);
        form.add(passwordField, 3, 3);

        Button addButton = new Button("Register Bus & Driver");
        addButton.setOnAction(e -> {
            try {
                registerBusAndDriver(
                        codeField.getText(),
                        plateField.getText(),
                        capacityField.getText(),
                        driverNameField.getText(),
                        phoneField.getText(),
                        telebirrField.getText(),
                        usernameField.getText(),
                        passwordField.getText());
                codeField.clear();
                plateField.clear();
                capacityField.clear();
                driverNameField.clear();
                phoneField.clear();
                telebirrField.clear();
                usernameField.clear();
                passwordField.clear();
                setStatus(busStatusLabel, "Success: Bus and driver registered.", false);
                refreshAll();
            } catch (DuplicateException | InvalidInputException ex) {
                setStatus(busStatusLabel, "Error: " + ex.getMessage(), true);
            }
        });

        setupBusTable();
        VBox box = new VBox(12, form, addButton, busStatusLabel, busTable);
        box.setPadding(new Insets(12));
        VBox.setVgrow(busTable, Priority.ALWAYS);
        return box;
    }

    private void registerBusAndDriver(String rawCode, String rawPlate, String rawCapacity,
                                      String rawDriverName, String rawPhone, String rawTelebirr,
                                      String rawUsername, String rawPassword)
            throws DuplicateException, InvalidInputException {
        String code = trim(rawCode).toUpperCase();
        String plate = trim(rawPlate);
        String capacityText = trim(rawCapacity);
        String driverName = trim(rawDriverName);
        String phone = trim(rawPhone);
        String telebirr = trim(rawTelebirr);
        String username = trim(rawUsername);
        String password = (rawPassword == null) ? "" : rawPassword;

        if (code.isEmpty() || plate.isEmpty() || capacityText.isEmpty() || driverName.isEmpty()
                || phone.isEmpty() || telebirr.isEmpty() || username.isEmpty() || password.isEmpty()) {
            throw new InvalidInputException("All fields are required.");
        }
        if (hasComma(code, plate, driverName, phone, telebirr, username)) {
            throw new InvalidInputException("Fields cannot contain commas.");
        }
        if (app.getBuses().containsKey(code)) {
            throw new DuplicateException("Bus code " + code + " already exists.");
        }
        if (app.getUsers().containsKey(username)) {
            throw new DuplicateException("Username " + username + " already exists.");
        }

        int capacity;
        try {
            capacity = Integer.parseInt(capacityText);
        } catch (NumberFormatException ex) {
            throw new InvalidInputException("Capacity must be a whole number.");
        }
        if (capacity <= 0) {
            throw new InvalidInputException("Capacity must be greater than 0.");
        }
        if (!isValidPhone(phone)) {
            throw new InvalidInputException("Driver phone must be 10 digits starting with 09 or 07.");
        }
        if (!isValidPhone(telebirr)) {
            throw new InvalidInputException("Telebirr number must be 10 digits starting with 09 or 07.");
        }

        Driver driver = new Driver(username, PasswordUtil.hash(password), driverName, phone, telebirr, code);
        Bus bus = new Bus(code, plate, capacity, username);

        app.getUsers().put(username, driver);
        app.getBuses().put(code, bus);
        FileManager.saveUsers(app.getUsers());
        FileManager.saveBuses(app.getBuses());
    }

    private void setupBusTable() {
        TableColumn<Bus, String> codeCol = new TableColumn<>("Code");
        codeCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCode()));

        TableColumn<Bus, String> plateCol = new TableColumn<>("Plate");
        plateCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getPlate()));

        TableColumn<Bus, String> seatsCol = new TableColumn<>("Seats");
        seatsCol.setCellValueFactory(cell -> new SimpleStringProperty(String.valueOf(cell.getValue().getCapacity())));

        TableColumn<Bus, String> driverCol = new TableColumn<>("Driver");
        driverCol.setCellValueFactory(cell -> {
            User user = app.getUsers().get(cell.getValue().getDriverUsername());
            String name = (user == null) ? cell.getValue().getDriverUsername() : user.getName();
            return new SimpleStringProperty(name);
        });

        TableColumn<Bus, String> phoneCol = new TableColumn<>("Driver Phone");
        phoneCol.setCellValueFactory(cell -> {
            User user = app.getUsers().get(cell.getValue().getDriverUsername());
            String phone = (user == null) ? "-" : user.getPhone();
            return new SimpleStringProperty(phone);
        });

        busTable.getColumns().setAll(codeCol, plateCol, seatsCol, driverCol, phoneCol);
        busTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private VBox createTripTab() {
        TextField originField = new TextField();
        originField.setPromptText("Origin city");
        TextField destinationField = new TextField();
        destinationField.setPromptText("Destination city");
        DatePicker datePicker = new DatePicker(LocalDate.now().plusDays(1));
        TextField departureField = new TextField();
        departureField.setPromptText("HH:mm (e.g. 08:00)");
        TextField arrivalField = new TextField();
        arrivalField.setPromptText("HH:mm (e.g. 11:30)");
        TextField fareField = new TextField();
        fareField.setPromptText("e.g. 300");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);
        form.add(new Label("Bus:"), 0, 0);
        form.add(tripBusCombo, 1, 0);
        form.add(new Label("Date:"), 2, 0);
        form.add(datePicker, 3, 0);
        form.add(new Label("Origin:"), 0, 1);
        form.add(originField, 1, 1);
        form.add(new Label("Destination:"), 2, 1);
        form.add(destinationField, 3, 1);
        form.add(new Label("Departure:"), 0, 2);
        form.add(departureField, 1, 2);
        form.add(new Label("Expected Arrival:"), 2, 2);
        form.add(arrivalField, 3, 2);
        form.add(new Label("Fare:"), 0, 3);
        form.add(fareField, 1, 3);

        Button scheduleButton = new Button("Schedule Trip");
        scheduleButton.setOnAction(e -> {
            try {
                scheduleTrip(
                        tripBusCombo.getValue(),
                        originField.getText(),
                        destinationField.getText(),
                        datePicker.getValue(),
                        departureField.getText(),
                        arrivalField.getText(),
                        fareField.getText());
                originField.clear();
                destinationField.clear();
                departureField.clear();
                arrivalField.clear();
                fareField.clear();
                setStatus(tripStatusLabel, "Success: Trip scheduled.", false);
                refreshAll();
            } catch (InvalidInputException | DuplicateException ex) {
                setStatus(tripStatusLabel, "Error: " + ex.getMessage(), true);
            }
        });

        setupTripTable();
        VBox box = new VBox(12, form, scheduleButton, tripStatusLabel, tripTable);
        box.setPadding(new Insets(12));
        VBox.setVgrow(tripTable, Priority.ALWAYS);
        return box;
    }

    private void scheduleTrip(String busCode, String rawOrigin, String rawDestination, LocalDate date,
                              String rawDeparture, String rawArrival, String rawFare)
            throws InvalidInputException, DuplicateException {
        String origin = trim(rawOrigin);
        String destination = trim(rawDestination);
        String depText = trim(rawDeparture);
        String arrText = trim(rawArrival);
        String fareText = trim(rawFare);

        if (busCode == null || busCode.isEmpty() || date == null || origin.isEmpty()
                || destination.isEmpty() || depText.isEmpty() || arrText.isEmpty() || fareText.isEmpty()) {
            throw new InvalidInputException("All trip fields are required.");
        }
        if (hasComma(origin, destination)) {
            throw new InvalidInputException("Fields cannot contain commas.");
        }

        Bus bus = app.getBuses().get(busCode);
        if (bus == null) {
            throw new InvalidInputException("Selected bus was not found.");
        }

        LocalTime departure;
        LocalTime arrival;
        try {
            departure = LocalTime.parse(depText, TIME_FMT);
            arrival = LocalTime.parse(arrText, TIME_FMT);
        } catch (DateTimeParseException ex) {
            throw new InvalidInputException("Times must be formatted as HH:mm (e.g. 08:30).");
        }
        if (!arrival.isAfter(departure)) {
            throw new InvalidInputException("Expected arrival must be after departure time.");
        }

        double fare;
        try {
            fare = Double.parseDouble(fareText);
        } catch (NumberFormatException ex) {
            throw new InvalidInputException("Fare must be a valid number.");
        }
        if (fare <= 0) {
            throw new InvalidInputException("Fare must be greater than 0.");
        }

        // Prevent overlapping trips on the same bus and date.
        for (Trip existing : app.getTrips().values()) {
            if (existing.getBusCode().equals(busCode) && existing.getDate().equals(date)) {
                boolean overlaps = departure.isBefore(existing.getExpectedArrival())
                        && existing.getDeparture().isBefore(arrival);
                if (overlaps) {
                    throw new DuplicateException("Trip overlaps with an existing trip for bus " + busCode);
                }
            }
        }

        Trip trip = new Trip(busCode, origin, destination, date, departure, arrival, fare, bus.getCapacity());
        if (app.getTrips().containsKey(trip.getId())) {
            throw new DuplicateException("Trip " + trip.getId() + " already exists.");
        }
        app.getTrips().put(trip.getId(), trip);
        FileManager.saveTrips(app.getTrips());
    }

    private void setupTripTable() {
        TableColumn<Trip, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDate().toString()));

        TableColumn<Trip, String> routeCol = new TableColumn<>("Route");
        routeCol.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getOrigin() + " - " + cell.getValue().getDestination()));

        TableColumn<Trip, String> departsCol = new TableColumn<>("Departs");
        departsCol.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getDeparture().format(TIME_FMT)));

        TableColumn<Trip, String> busCol = new TableColumn<>("Bus");
        busCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getBusCode()));

        TableColumn<Trip, String> bookedCol = new TableColumn<>("Booked / Capacity");
        bookedCol.setCellValueFactory(cell -> {
            Trip t = cell.getValue();
            return new SimpleStringProperty(t.getTickets().size() + " / " + t.getCapacity());
        });

        tripTable.getColumns().setAll(dateCol, routeCol, departsCol, busCol, bookedCol);
        tripTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private VBox createSalesTab() {
        setupSalesTable();

        Button exportButton = new Button("Export report");
        exportButton.setOnAction(e -> handleExportReport());

        HBox controls = new HBox(12, exportButton, salesStatusLabel);
        controls.setAlignment(Pos.CENTER_LEFT);

        VBox box = new VBox(12, salesTable, controls);
        box.setPadding(new Insets(12));
        VBox.setVgrow(salesTable, Priority.ALWAYS);
        return box;
    }

    private void setupSalesTable() {
        TableColumn<Trip, String> tripCol = new TableColumn<>("Trip");
        tripCol.setCellValueFactory(cell -> {
            Trip t = cell.getValue();
            return new SimpleStringProperty(t.getId() + " (" + t.getOrigin() + " - " + t.getDestination() + ")");
        });

        TableColumn<Trip, String> bookedCol = new TableColumn<>("Booked");
        bookedCol.setCellValueFactory(cell ->
                new SimpleStringProperty(String.valueOf(cell.getValue().getTickets().size())));

        TableColumn<Trip, String> boardedCol = new TableColumn<>("Boarded");
        boardedCol.setCellValueFactory(cell ->
                new SimpleStringProperty(String.valueOf(cell.getValue().getBoardedCount())));

        TableColumn<Trip, String> revenueCol = new TableColumn<>("Revenue");
        revenueCol.setCellValueFactory(cell -> {
            ReportGenerator generator = new ReportGenerator(app.getTrips());
            Map<String, Double> revenueMap = generator.revenuePerTrip();
            double rev = revenueMap.getOrDefault(cell.getValue().getId(), 0.0);
            return new SimpleStringProperty(String.format(Locale.US, "%.2f", rev));
        });

        salesTable.getColumns().setAll(tripCol, bookedCol, boardedCol, revenueCol);
        salesTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private void handleExportReport() {
        String fileName = "report_" + LocalDate.now() + ".csv";
        ReportGenerator generator = new ReportGenerator(app.getTrips());
        try {
            generator.exportToCSV(fileName);
            setStatus(salesStatusLabel, "Success: Report exported to reports/" + fileName, false);
        } catch (IOException ex) {
            setStatus(salesStatusLabel, "Error: Failed to export report (" + ex.getMessage() + ")", true);
        }
    }

    public void refreshAll() {
        busTable.getItems().setAll(app.getBuses().values());
        tripBusCombo.getItems().setAll(app.getBuses().keySet());
        tripTable.getItems().setAll(app.getTrips().values());
        salesTable.getItems().setAll(app.getTrips().values());
        busTable.refresh();
        tripTable.refresh();
        salesTable.refresh();
    }

    private void setStatus(Label label, String text, boolean isError) {
        label.getStyleClass().removeAll("error-label", "success-label");
        label.getStyleClass().add(isError ? "error-label" : "success-label");
        label.setText(text);
    }

    private boolean isValidPhone(String phone) {
        return phone != null && phone.matches("(09|07)\\d{8}");
    }

    private boolean hasComma(String... values) {
        for (String val : values) {
            if (val != null && val.contains(",")) {
                return true;
            }
        }
        return false;
    }

    private String trim(String text) {
        return (text == null) ? "" : text.trim();
    }

    public App getApp() {
        return app;
    }

    public Administrator getAdmin() {
        return admin;
    }

    public TableView<Bus> getBusTable() {
        return busTable;
    }

    public TableView<Trip> getTripTable() {
        return tripTable;
    }

    public TableView<Trip> getSalesTable() {
        return salesTable;
    }
}
