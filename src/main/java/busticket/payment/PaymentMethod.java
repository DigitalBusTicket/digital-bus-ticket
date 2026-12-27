package busticket.payment;

// Contract for simulated payment processors.
public interface PaymentMethod {
    boolean pay(double amount, String payerPhone, String receiverTelebirrNumber);

    String getTransactionId();
}
