package payment;

// Contract for simulated mobile payment methods.
public interface PaymentMethod {
    boolean pay(double amount, String phone);

    String getReceipt();
}
