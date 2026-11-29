package gui;

import model.Bus;
import model.Route;
import util.FileManager;
import util.ReportGenerator;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.IOException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

// Administrator screen for adding buses, viewing fleet stats, and exporting reports.
public class AdminPanel extends JPanel {
    private MainFrame frame;
    private HashMap<String, Bus> buses;

    private JTextField codeField;
    private JTextField plateField;
    private JTextField originField;
    private JTextField destinationField;
    private JTextField fareField;
    private JTextField capacityField;
    private DefaultTableModel tableModel;
    private JTable busTable;

    public AdminPanel(MainFrame frame, HashMap<String, Bus> buses) {
        this.frame = frame;
        this.buses = buses;

        this.codeField = new JTextField(10);
        this.plateField = new JTextField(10);
        this.originField = new JTextField(10);
        this.destinationField = new JTextField(10);
        this.fareField = new JTextField(10);
        this.capacityField = new JTextField(10);

        String[] columns = {"Code", "Route", "Fare", "Capacity", "Tickets Sold", "Revenue", "Seats in Use"};
        this.tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        this.busTable = new JTable(tableModel);

        initUI();
        refreshTable();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel("Administrator Dashboard");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> frame.showLogin());
        topPanel.add(titleLabel, BorderLayout.WEST);
        topPanel.add(logoutButton, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(3, 4, 8, 6));
        formPanel.setBorder(BorderFactory.createTitledBorder("Add New Bus"));
        formPanel.add(new JLabel("Code:"));
        formPanel.add(codeField);
        formPanel.add(new JLabel("Plate:"));
        formPanel.add(plateField);
        formPanel.add(new JLabel("Origin:"));
        formPanel.add(originField);
        formPanel.add(new JLabel("Destination:"));
        formPanel.add(destinationField);
        formPanel.add(new JLabel("Fare:"));
        formPanel.add(fareField);
        formPanel.add(new JLabel("Capacity:"));
        formPanel.add(capacityField);

        JPanel centerPanel = new JPanel(new BorderLayout(8, 8));
        centerPanel.add(formPanel, BorderLayout.NORTH);
        centerPanel.add(new JScrollPane(busTable), BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton addBusButton = new JButton("Add Bus");
        addBusButton.addActionListener(e -> handleAddBus());
        JButton exportButton = new JButton("Export report");
        exportButton.addActionListener(e -> handleExportReport());
        buttonPanel.add(addBusButton);
        buttonPanel.add(exportButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void handleAddBus() {
        String code = codeField.getText().trim().toUpperCase();
        String plate = plateField.getText().trim();
        String origin = originField.getText().trim();
        String destination = destinationField.getText().trim();
        String fareText = fareField.getText().trim();
        String capacityText = capacityField.getText().trim();

        if (code.isEmpty() || plate.isEmpty() || origin.isEmpty() || destination.isEmpty()
                || fareText.isEmpty() || capacityText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.");
            return;
        }
        if (code.contains(",") || plate.contains(",") || origin.contains(",") || destination.contains(",")) {
            JOptionPane.showMessageDialog(this, "Fields cannot contain commas.");
            return;
        }
        if (buses.containsKey(code)) {
            JOptionPane.showMessageDialog(this, "Bus code " + code + " already exists.");
            return;
        }

        double fare;
        int capacity;
        try {
            fare = Double.parseDouble(fareText);
            capacity = Integer.parseInt(capacityText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Fare and capacity must be valid numbers.");
            return;
        }

        if (fare <= 0 || capacity <= 0) {
            JOptionPane.showMessageDialog(this, "Fare and capacity must be greater than 0.");
            return;
        }

        Bus bus = new Bus(code, plate, new Route(origin, destination), fare, capacity);
        buses.put(bus.getCode(), bus);
        FileManager.saveBuses(buses);

        codeField.setText("");
        plateField.setText("");
        originField.setText("");
        destinationField.setText("");
        fareField.setText("");
        capacityField.setText("");
        refreshTable();
    }

    private void handleExportReport() {
        String fileName = "report_" + LocalDate.now() + ".csv";
        ReportGenerator generator = new ReportGenerator(buses);
        try {
            generator.exportToCSV(fileName);
            JOptionPane.showMessageDialog(this, "Report exported to reports/" + fileName);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Failed to export report: " + ex.getMessage());
        }
    }

    public void refreshTable() {
        tableModel.setRowCount(0);
        ReportGenerator generator = new ReportGenerator(buses);
        Map<String, Integer> soldMap = generator.ticketsPerBus();
        Map<String, Double> revenueMap = generator.revenuePerBus();
        Map<String, Integer> usageMap = generator.seatUsage();

        for (Bus bus : buses.values()) {
            String code = bus.getCode();
            tableModel.addRow(new Object[]{
                    code,
                    bus.getRoute().toString(),
                    String.format("%.2f", bus.getFare()),
                    bus.getCapacity(),
                    soldMap.getOrDefault(code, 0),
                    String.format("%.2f", revenueMap.getOrDefault(code, 0.0)),
                    usageMap.getOrDefault(code, 0)
            });
        }
    }

    public MainFrame getFrame() {
        return frame;
    }

    public HashMap<String, Bus> getBuses() {
        return buses;
    }
}
