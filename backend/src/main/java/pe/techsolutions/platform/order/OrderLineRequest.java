package pe.techsolutions.platform.order;

public record OrderLineRequest(long productId, int quantity) {
}