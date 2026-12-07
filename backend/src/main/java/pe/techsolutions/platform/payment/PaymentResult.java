package pe.techsolutions.platform.payment;

public record PaymentResult(boolean success, String gateway, String transactionId, String message) {

    public static PaymentResult approved(String gateway, String transactionId) {
        return new PaymentResult(true, gateway, transactionId, "Pago aprobado");
    }

    public static PaymentResult declined(String gateway, String reason) {
        return new PaymentResult(false, gateway, null, reason);
    }
}