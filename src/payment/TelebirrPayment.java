package payment;

import java.util.Random;

// Simulated Telebirr mobile payment processor.
public class TelebirrPayment implements PaymentMethod {
    private String transactionId;

    @Override
    public boolean pay(double amount, String phone) {
        // Require positive amount and a 10-digit Ethiopian mobile number starting with 09 or 07.
        if (amount <= 0 || phone == null || !phone.matches("(09|07)\\d{8}")) {
            return false;
        }
        int digits = new Random().nextInt(1000000);
        this.transactionId = String.format("TB%06d", digits);
        return true;
    }

    @Override
    public String getReceipt() {
        if (transactionId == null) {
            return "No payment made";
        }
        return "Telebirr payment OK, transaction " + transactionId;
    }

    public String getTransactionId() {
        return transactionId;
    }
}
