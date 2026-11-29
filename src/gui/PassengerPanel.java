package gui;

import exceptions.BusFullException;
import exceptions.InvalidBusCodeException;
import model.Bus;
import model.Passenger;
import model.Ticket;
import payment.TelebirrPayment;
import util.FileManager;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.HashMap;

// Passenger screen for searching a bus and buying a ticket via Telebirr.
public class PassengerPanel extends JPanel {
    private MainFrame frame;
    private HashMap<String, Bus> buses;
    private Passenger passenger;
    private Bus selectedBus;

    private JTextField busCodeField;
    private JTextField phoneField;
    private JLabel routeLabel;
    private JLabel fareLabel;
    private JLabel seatsLabel;
    private JTextArea outputArea;

    public PassengerPanel(MainFrame frame, HashMap<String, Bus> buses, Passenger passenger) {
        this.frame = frame;
        this.buses = buses;
        this.passenger = passenger;

        this.busCodeField = new JTextField(12);
        this.phoneField = new JTextField(12);
        this.routeLabel = new JLabel("-");
        this.fareLabel = new JLabel("-");
        this.seatsLabel = new JLabel("-");
        this.outputArea = new JTextArea(6, 40);

        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel welcomeLabel = new JLabel("Passenger: " + passenger.getName());
        welcomeLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> frame.showLogin());
        topPanel.add(welcomeLabel, BorderLayout.WEST);
        topPanel.add(logoutButton, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        centerPanel.add(new JLabel("Bus Code:"), gbc);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        searchPanel.add(busCodeField);
        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> handleSearch());
        searchPanel.add(searchButton);
        gbc.gridx = 1;
        centerPanel.add(searchPanel, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        centerPanel.add(new JLabel("Route:"), gbc);
        gbc.gridx = 1;
        centerPanel.add(routeLabel, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        centerPanel.add(new JLabel("Fare:"), gbc);
        gbc.gridx = 1;
        centerPanel.add(fareLabel, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        centerPanel.add(new JLabel("Free Seats:"), gbc);
        gbc.gridx = 1;
        centerPanel.add(seatsLabel, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        centerPanel.add(new JLabel("Phone (09/07...):"), gbc);

        JPanel payPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        payPanel.add(phoneField);
        JButton payButton = new JButton("Pay");
        payButton.addActionListener(e -> handlePay());
        payPanel.add(payButton);
        gbc.gridx = 1;
        centerPanel.add(payPanel, gbc);

        add(centerPanel, BorderLayout.CENTER);

        outputArea.setEditable(false);
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);
        add(new JScrollPane(outputArea), BorderLayout.SOUTH);
    }

    private void handleSearch() {
        try {
            selectedBus = Bus.find(buses, busCodeField.getText());
            refreshBusInfo();
            outputArea.setText("Bus found: " + selectedBus.getCode());
        } catch (InvalidBusCodeException ex) {
            selectedBus = null;
            routeLabel.setText("-");
            fareLabel.setText("-");
            seatsLabel.setText("-");
            outputArea.setText(ex.getMessage());
        }
    }

    private void handlePay() {
        if (selectedBus == null) {
            outputArea.setText("Please search for a valid bus first.");
            return;
        }
        String phone = phoneField.getText().trim();
        TelebirrPayment payment = new TelebirrPayment();
        try {
            Ticket ticket = selectedBus.sellTicket(passenger.getId(), phone, payment);
            if (ticket == null) {
                outputArea.setText("Payment failed");
                return;
            }
            FileManager.saveTickets(buses);
            refreshBusInfo();
            outputArea.setText(ticket.toString() + "\n" + payment.getReceipt());
        } catch (BusFullException ex) {
            outputArea.setText(ex.getMessage());
        }
    }

    private void refreshBusInfo() {
        if (selectedBus != null) {
            routeLabel.setText(selectedBus.getRoute().toString());
            fareLabel.setText(String.format("%.2f", selectedBus.getFare()));
            seatsLabel.setText(selectedBus.getFreeSeats() + " / " + selectedBus.getCapacity());
        }
    }

    public MainFrame getFrame() {
        return frame;
    }

    public HashMap<String, Bus> getBuses() {
        return buses;
    }

    public Passenger getPassenger() {
        return passenger;
    }

    public Bus getSelectedBus() {
        return selectedBus;
    }
}
