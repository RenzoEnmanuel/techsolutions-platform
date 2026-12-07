package pe.techsolutions.platform.payment;

public interface PaymentGateway {

    String code();

    String label();

    PaymentResult pay(PaymentRequest request);
}