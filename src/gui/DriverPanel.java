package gui;

import exceptions.InvalidBusCodeException;
import exceptions.InvalidTicketException;
import model.Bus;
import model.Driver;
import model.Ticket;
import util.FileManager;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.HashMap;

// Driver screen for verifying boarding tickets and resetting the bus after a trip.
public class DriverPanel extends JPanel {
    private MainFrame frame;
    private HashMap<String, Bus> buses;
    private Driver driver;
    private Bus assignedBus;

    private JLabel busInfoLabel;
    private JTextField ticketRefField;
    private JLabel statusLabel;

    public DriverPanel(MainFrame frame, HashMap<String, Bus> buses, Driver driver) {
        this.frame = frame;
        this.buses = buses;
        this.driver = driver;
        this.busInfoLabel = new JLabel();
        this.ticketRefField = new JTextField(16);
        this.statusLabel = new JLabel(" ");

        try {
            this.assignedBus = Bus.find(buses, driver.getAssignedBusCode());
        } catch (InvalidBusCodeException ex) {
            this.assignedBus = null;
        }

        initUI();
        refreshBusInfo();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel welcomeLabel = new JLabel("Driver: " + driver.getName());
        welcomeLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> frame.showLogin());
        topPanel.add(welcomeLabel, BorderLayout.WEST);
        topPanel.add(logoutButton, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        centerPanel.add(busInfoLabel, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        centerPanel.add(new JLabel("Ticket Reference:"), gbc);

        JPanel verifyRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        verifyRow.add(ticketRefField);
        JButton verifyButton = new JButton("Verify ticket");
        verifyButton.addActionListener(e -> handleVerify());
        verifyRow.add(verifyButton);
        gbc.gridx = 1;
        centerPanel.add(verifyRow, gbc);

        JButton tripFinishedButton = new JButton("Trip finished");
        tripFinishedButton.addActionListener(e -> handleTripFinished());
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        centerPanel.add(tripFinishedButton, gbc);

        gbc.gridy = 3;
        centerPanel.add(statusLabel, gbc);

        add(centerPanel, BorderLayout.CENTER);
    }

    private void handleVerify() {
        if (assignedBus == null) {
            statusLabel.setText("Assigned bus " + driver.getAssignedBusCode() + " not found.");
            return;
        }
        try {
            Ticket ticket = assignedBus.verifyTicket(ticketRefField.getText());
            FileManager.saveTickets(buses);
            statusLabel.setText("Valid. Seat " + ticket.getSeatNumber());
            ticketRefField.setText("");
            refreshBusInfo();
        } catch (InvalidTicketException ex) {
            statusLabel.setText(ex.getMessage());
        }
    }

    private void handleTripFinished() {
        if (assignedBus == null) {
            statusLabel.setText("Assigned bus " + driver.getAssignedBusCode() + " not found.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Finish trip and free all seats on bus " + assignedBus.getCode() + "?",
                "Confirm Trip Finished",
                JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            assignedBus.resetTrip();
            FileManager.saveTickets(buses);
            statusLabel.setText("Trip finished. All seats are now free.");
            refreshBusInfo();
        }
    }

    private void refreshBusInfo() {
        if (assignedBus == null) {
            busInfoLabel.setText("Assigned Bus: " + driver.getAssignedBusCode() + " (not found)");
        } else {
            int seatsInUse = assignedBus.getCapacity() - assignedBus.getFreeSeats();
            busInfoLabel.setText("Bus: " + assignedBus.getCode()
                    + " | Route: " + assignedBus.getRoute()
                    + " | Seats in use: " + seatsInUse + " / " + assignedBus.getCapacity());
        }
    }

    public MainFrame getFrame() {
        return frame;
    }

    public HashMap<String, Bus> getBuses() {
        return buses;
    }

    public Driver getDriver() {
        return driver;
    }

    public Bus getAssignedBus() {
        return assignedBus;
    }
}
