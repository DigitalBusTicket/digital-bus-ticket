package busticket.payment;

import java.util.Random;

// Simulated Telebirr payment processor validating 10-digit 09/07 phone numbers.
public class TelebirrPayment implements PaymentMethod {
    private String transactionId;

    @Override
    public boolean pay(double amount, String payerPhone, String receiverTelebirrNumber) {
        if (amount <= 0 || payerPhone == null || !payerPhone.matches("(09|07)\\d{8}")) {
            return false;
        }
        int digits = new Random().nextInt(1000000);
        this.transactionId = String.format("TB%06d", digits);
        return true;
    }

    @Override
    public String getTransactionId() {
        return transactionId;
    }
}
