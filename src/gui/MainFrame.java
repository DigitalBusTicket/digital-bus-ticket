package gui;

import model.Administrator;
import model.Bus;
import model.Driver;
import model.Passenger;
import model.User;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.CardLayout;
import java.util.ArrayList;
import java.util.HashMap;

// Main application window that switches between login and role panels using CardLayout.
public class MainFrame extends JFrame {
    private static final String LOGIN_CARD = "LOGIN";
    private static final String PASSENGER_CARD = "PASSENGER";
    private static final String DRIVER_CARD = "DRIVER";
    private static final String ADMIN_CARD = "ADMIN";

    private HashMap<String, Bus> buses;
    private ArrayList<User> users;
    private CardLayout cardLayout;
    private JPanel container;
    private LoginPanel loginPanel;
    private PassengerPanel passengerPanel;
    private DriverPanel driverPanel;
    private AdminPanel adminPanel;

    public MainFrame(HashMap<String, Bus> buses, ArrayList<User> users) {
        this.buses = buses;
        this.users = users;
        this.cardLayout = new CardLayout();
        this.container = new JPanel(cardLayout);
        this.loginPanel = new LoginPanel(this, users);

        setTitle("Digital Bus Ticket Management System");
        setSize(750, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        container.add(loginPanel, LOGIN_CARD);
        add(container);

        showLogin();
    }

    public HashMap<String, Bus> getBuses() {
        return buses;
    }

    public ArrayList<User> getUsers() {
        return users;
    }

    public void showLogin() {
        loginPanel.clearFields();
        cardLayout.show(container, LOGIN_CARD);
    }

    public void showUser(User user) {
        if (user == null) {
            return;
        }
        if (user instanceof Passenger) {
            if (passengerPanel != null) {
                container.remove(passengerPanel);
            }
            passengerPanel = new PassengerPanel(this, buses, (Passenger) user);
            container.add(passengerPanel, PASSENGER_CARD);
            cardLayout.show(container, PASSENGER_CARD);
        } else if (user instanceof Driver) {
            if (driverPanel != null) {
                container.remove(driverPanel);
            }
            driverPanel = new DriverPanel(this, buses, (Driver) user);
            container.add(driverPanel, DRIVER_CARD);
            cardLayout.show(container, DRIVER_CARD);
        } else if (user instanceof Administrator) {
            if (adminPanel != null) {
                container.remove(adminPanel);
            }
            adminPanel = new AdminPanel(this, buses);
            container.add(adminPanel, ADMIN_CARD);
            cardLayout.show(container, ADMIN_CARD);
        }
    }
}
