package pe.techsolutions.platform.order;

import java.math.BigDecimal;

class ApplyDiscountCommand implements OrderCommand {

    private final Order order;
    private final BigDecimal percent;

    ApplyDiscountCommand(Order order, BigDecimal percent) {
        this.order = order;
        this.percent = percent;
    }

    @Override
    public String description() {
        return "Descuento del " + percent.stripTrailingZeros().toPlainString() + "% aplicado";
    }

    @Override
    public void execute() {
        order.applyDiscount(percent);
    }
}