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
import busticket.util.TimeFormat;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Locale;

// Administrator dashboard for registering buses/drivers, scheduling/cancelling trips, and exporting sales.
public class AdminView extends BorderPane {
    private App app;
    private Administrator admin;

    private TableView<Bus> busTable;
    private Label busStatusLabel;
    private ComboBox<String> tripBusCombo;
    private TableView<Trip> tripTable;
    private Label tripStatusLabel;
    private TableView<ReportGenerator.SalesRow> salesTable;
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
        String code = Trip.cleanText(rawCode).toUpperCase(Locale.ENGLISH);
        String plate = Trip.cleanText(rawPlate);
        String capacityText = Trip.cleanText(rawCapacity);
        String driverName = Trip.cleanText(rawDriverName);
        String phone = Trip.cleanText(rawPhone);
        String telebirr = Trip.cleanText(rawTelebirr);
        String username = Trip.cleanText(rawUsername);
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

    private ComboBox<Integer> createHourCombo(String prompt) {
        ComboBox<Integer> combo = new ComboBox<>();
        for (int h = 1; h <= 12; h++) {
            combo.getItems().add(h);
        }
        combo.setPromptText(prompt);
        return combo;
    }

    private ComboBox<String> createMinuteCombo() {
        ComboBox<String> combo = new ComboBox<>();
        for (int m = 0; m < 60; m += 5) {
            combo.getItems().add(String.format("%02d", m));
        }
        combo.setPromptText("Min");
        return combo;
    }

    private ComboBox<String> createAmPmCombo() {
        ComboBox<String> combo = new ComboBox<>();
        combo.getItems().addAll("AM", "PM");
        combo.setPromptText("AM/PM");
        return combo;
    }

    private VBox createTripTab() {
        // Station admin operates out of Addis Ababa, so Origin is fixed and read-only.
        TextField originField = new TextField("Addis Ababa");
        originField.setDisable(true);
        TextField destinationField = new TextField();
        destinationField.setPromptText("Destination city");
        DatePicker datePicker = new DatePicker(TimeFormat.nowEat().toLocalDate().plusDays(1));

        ComboBox<Integer> depHourCombo = createHourCombo("Choose departure time");
        ComboBox<String> depMinCombo = createMinuteCombo();
        ComboBox<String> depAmPmCombo = createAmPmCombo();
        HBox departureBox = new HBox(6, depHourCombo, depMinCombo, depAmPmCombo);
        departureBox.setAlignment(Pos.CENTER_LEFT);

        ComboBox<Integer> arrHourCombo = createHourCombo("Choose arrival time");
        ComboBox<String> arrMinCombo = createMinuteCombo();
        ComboBox<String> arrAmPmCombo = createAmPmCombo();
        HBox arrivalBox = new HBox(6, arrHourCombo, arrMinCombo, arrAmPmCombo);
        arrivalBox.setAlignment(Pos.CENTER_LEFT);

        CheckBox nextDayCheck = new CheckBox("Arrives next day");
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
        form.add(new Label("Departure (GMT+3):"), 0, 2);
        form.add(departureBox, 1, 2);
        form.add(new Label("Expected Arrival:"), 2, 2);
        form.add(arrivalBox, 3, 2);
        form.add(new Label("Fare:"), 0, 3);
        form.add(fareField, 1, 3);
        form.add(nextDayCheck, 3, 3);

        Button scheduleButton = new Button("Schedule Trip");
        scheduleButton.setOnAction(e -> {
            try {
                scheduleTrip(
                        tripBusCombo.getValue(),
                        originField.getText(),
                        destinationField.getText(),
                        datePicker.getValue(),
                        depHourCombo.getValue(),
                        depMinCombo.getValue(),
                        depAmPmCombo.getValue(),
                        arrHourCombo.getValue(),
                        arrMinCombo.getValue(),
                        arrAmPmCombo.getValue(),
                        nextDayCheck.isSelected(),
                        fareField.getText());
                destinationField.clear();
                depHourCombo.setValue(null);
                depMinCombo.setValue(null);
                depAmPmCombo.setValue(null);
                arrHourCombo.setValue(null);
                arrMinCombo.setValue(null);
                arrAmPmCombo.setValue(null);
                nextDayCheck.setSelected(false);
                fareField.clear();
                setStatus(tripStatusLabel, "Success: Trip scheduled.", false);
                refreshAll();
            } catch (InvalidInputException | DuplicateException ex) {
                setStatus(tripStatusLabel, "Error: " + ex.getMessage(), true);
            }
        });

        Button cancelButton = new Button("Cancel trip");
        cancelButton.getStyleClass().add("secondary-button");
        cancelButton.setOnAction(e -> handleCancelTrip());

        HBox actionRow = new HBox(12, scheduleButton, cancelButton, tripStatusLabel);
        actionRow.setAlignment(Pos.CENTER_LEFT);

        setupTripTable();
        VBox box = new VBox(12, form, actionRow, tripTable);
        box.setPadding(new Insets(12));
        VBox.setVgrow(tripTable, Priority.ALWAYS);
        return box;
    }

    private void handleCancelTrip() {
        Trip selected = tripTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            setStatus(tripStatusLabel, "Error: Please select a trip to cancel.", true);
            return;
        }
        try {
            selected.cancel();
            FileManager.saveTrips(app.getTrips());
            setStatus(tripStatusLabel, "Success: Trip cancelled.", false);
            refreshAll();
        } catch (InvalidInputException ex) {
            setStatus(tripStatusLabel, "Error: " + ex.getMessage(), true);
        }
    }

    private void scheduleTrip(String busCode, String rawOrigin, String rawDestination, LocalDate date,
                              Integer depHour, String depMin, String depAmPm,
                              Integer arrHour, String arrMin, String arrAmPm,
                              boolean arrivesNextDay, String rawFare)
            throws InvalidInputException, DuplicateException {
        String origin = Trip.cleanCity(rawOrigin);
        String destination = Trip.cleanCity(rawDestination);
        String fareText = Trip.cleanText(rawFare);

        if (busCode == null || busCode.isEmpty() || date == null || origin.isEmpty()
                || destination.isEmpty() || fareText.isEmpty()) {
            throw new InvalidInputException("All trip fields are required.");
        }
        if (depHour == null || depMin == null || depAmPm == null) {
            throw new InvalidInputException("Please choose departure time.");
        }
        if (arrHour == null || arrMin == null || arrAmPm == null) {
            throw new InvalidInputException("Please choose arrival time.");
        }
        if (hasComma(origin, destination)) {
            throw new InvalidInputException("Fields cannot contain commas.");
        }

        Bus bus = app.getBuses().get(busCode);
        if (bus == null) {
            throw new InvalidInputException("Selected bus was not found.");
        }

        LocalTime departure = TimeFormat.toTime24(depHour, Integer.parseInt(depMin), "PM".equals(depAmPm));
        LocalTime arrival = TimeFormat.toTime24(arrHour, Integer.parseInt(arrMin), "PM".equals(arrAmPm));
        Trip.validateSchedule(departure, arrival, arrivesNextDay);

        double fare;
        try {
            fare = Double.parseDouble(fareText);
        } catch (NumberFormatException ex) {
            throw new InvalidInputException("Fare must be a valid number.");
        }
        if (fare <= 0) {
            throw new InvalidInputException("Fare must be greater than 0.");
        }

        if (Trip.hasOverlap(app.getTrips().values(), busCode, date, departure, arrival, arrivesNextDay)) {
            throw new DuplicateException("Trip overlaps with an existing trip for bus " + busCode);
        }

        Trip trip = new Trip(busCode, origin, destination, date, departure, arrival,
                arrivesNextDay, fare, bus.getCapacity());
        if (app.getTrips().containsKey(trip.getId())) {
            throw new DuplicateException("Trip " + trip.getId() + " already exists.");
        }
        app.getTrips().put(trip.getId(), trip);
        FileManager.saveTrips(app.getTrips());
    }

    private void setupTripTable() {
        TableColumn<Trip, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(cell -> new SimpleStringProperty(TimeFormat.date(cell.getValue().getDate())));

        TableColumn<Trip, String> routeCol = new TableColumn<>("Route");
        routeCol.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getOrigin() + " - " + cell.getValue().getDestination()));

        TableColumn<Trip, String> departsCol = new TableColumn<>("Departs");
        departsCol.setCellValueFactory(cell ->
                new SimpleStringProperty(TimeFormat.time(cell.getValue().getDeparture())));

        TableColumn<Trip, String> arrivalCol = new TableColumn<>("Expected Arrival");
        arrivalCol.setCellValueFactory(cell -> new SimpleStringProperty(
                TimeFormat.arrival(cell.getValue().getExpectedArrival(), cell.getValue().isArrivesNextDay())));

        TableColumn<Trip, String> busCol = new TableColumn<>("Bus");
        busCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getBusCode()));

        TableColumn<Trip, String> bookedCol = new TableColumn<>("Booked / Capacity");
        bookedCol.setCellValueFactory(cell -> {
            Trip t = cell.getValue();
            return new SimpleStringProperty(t.getTickets().size() + " / " + t.getCapacity());
        });

        TableColumn<Trip, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getStatus()));

        tripTable.getColumns().setAll(dateCol, routeCol, departsCol, arrivalCol, busCol, bookedCol, statusCol);
        tripTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private VBox createSalesTab() {
        setupSalesTable();

        Button exportButton = new Button("Export report");
        exportButton.setOnAction(e -> handleExportReport());

        HBox controls = new HBox(12, exportButton, salesStatusLabel);
        controls.setAlignment(Pos.CENTER_LEFT);
        salesStatusLabel.setWrapText(true);

        VBox box = new VBox(12, salesTable, controls);
        box.setPadding(new Insets(12));
        VBox.setVgrow(salesTable, Priority.ALWAYS);
        return box;
    }

    private void setupSalesTable() {
        TableColumn<ReportGenerator.SalesRow, String> tripCol = new TableColumn<>("Trip");
        tripCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getLabel()));

        TableColumn<ReportGenerator.SalesRow, String> bookedCol = new TableColumn<>("Booked");
        bookedCol.setCellValueFactory(cell ->
                new SimpleStringProperty(String.valueOf(cell.getValue().getBooked())));

        TableColumn<ReportGenerator.SalesRow, String> boardedCol = new TableColumn<>("Boarded");
        boardedCol.setCellValueFactory(cell ->
                new SimpleStringProperty(String.valueOf(cell.getValue().getBoarded())));

        TableColumn<ReportGenerator.SalesRow, String> revenueCol = new TableColumn<>("Revenue");
        revenueCol.setCellValueFactory(cell ->
                new SimpleStringProperty(String.format(Locale.US, "%.2f", cell.getValue().getRevenue())));

        salesTable.getColumns().setAll(tripCol, bookedCol, boardedCol, revenueCol);
        salesTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        salesTable.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(ReportGenerator.SalesRow item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || !item.isTotal()) {
                    setStyle("");
                } else {
                    setStyle("-fx-font-weight: bold; -fx-background-color: #e2e8f0;");
                }
            }
        });
    }

    private void handleExportReport() {
        String fileName = "report_" + TimeFormat.nowEat().toLocalDate() + ".csv";
        ReportGenerator generator = new ReportGenerator(app.getTrips());
        try {
            generator.exportToCSV(fileName);
            String folderPath = new File("reports").getAbsolutePath();
            setStatus(salesStatusLabel,
                    "Success: Saved " + fileName + " in folder " + folderPath, false);
        } catch (IOException ex) {
            setStatus(salesStatusLabel, "Error: Failed to export report (" + ex.getMessage() + ")", true);
        }
    }

    public void refreshAll() {
        busTable.getItems().setAll(app.getBuses().values());
        tripBusCombo.getItems().setAll(app.getBuses().keySet());
        tripTable.getItems().setAll(app.getTrips().values());
        salesTable.getItems().setAll(new ReportGenerator(app.getTrips()).buildSalesRows());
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

    public TableView<ReportGenerator.SalesRow> getSalesTable() {
        return salesTable;
    }
}
