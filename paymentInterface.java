import java.util.List;

interface Payable {
    double amount();
    default String currency() { return "USD"; }
}

interface Refundable {
    void refund(double amount);
}

// Interface segregation: class implements only what it needs
class CreditCardPayment implements Payable, Refundable {
    private final double amount;
    private double refunded = 0;
    private final String last4;

    public CreditCardPayment(double amount, String last4) {
        this.amount = amount;
        this.last4 = last4;
    }
    @Override public double amount() { return amount - refunded; }
    @Override public void refund(double amt) {
        if (amt > amount() || amt < 0) throw new IllegalArgumentException("Bad refund amount");
        refunded += amt;
        System.out.printf("Refunded $%.2f to card ****%s%n", amt, last4);
    }
}

class BankTransfer implements Payable {
    private final double amount;
    public BankTransfer(double amount) { this.amount = amount; }
    @Override public double amount() { return amount; }
}

class PaymentProcessor {
    public static void processAll(List<Payable> payments) {
        double total = 0;
        for (Payable p : payments) {
            total += p.amount();
            // instanceof pattern matching
            if (p instanceof Refundable r) {
                System.out.println("  (refundable) " + p.getClass().getSimpleName());
            }
            System.out.printf("  Processed %s: $%.2f %s%n",
                    p.getClass().getSimpleName(), p.amount(), p.currency());
        }
        System.out.printf("TOTAL: $%.2f%n", total);
    }
}

public class PaymentDemo {
    public static void main(String[] args) {
        List<Payable> payments = List.of(
                new CreditCardPayment(120.50, "4242"),
                new BankTransfer(300.00),
                new CreditCardPayment(75.25, "1111")
        );
        PaymentProcessor.processAll(payments);

        System.out.println("\n-- Refunds --");
        for (Payable p : payments) {
            if (p instanceof Refundable r) r.refund(10.00);
        }
    }
}