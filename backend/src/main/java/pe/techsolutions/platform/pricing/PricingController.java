package pe.techsolutions.platform.pricing;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.techsolutions.platform.auth.AccessGuard;
import pe.techsolutions.platform.user.Role;

import java.util.List;

@RestController
@RequestMapping("/api/pricing")
public class PricingController {

    public record SelectRequest(String strategy) {
    }

    public record StrategyInfo(String code, String label, String description) {
    }

    public record PricingConfig(StrategyInfo current, List<StrategyInfo> available) {
    }

    private final PricingService pricingService;
    private final AccessGuard accessGuard;

    public PricingController(PricingService pricingService, AccessGuard accessGuard) {
        this.pricingService = pricingService;
        this.accessGuard = accessGuard;
    }

    @GetMapping
    public PricingConfig get() {
        return config();
    }

    @PutMapping
    public PricingConfig select(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestBody SelectRequest request) {
        accessGuard.require(authorization, Role.ADMINISTRADOR);
        pricingService.select(request.strategy());
        return config();
    }

    private PricingConfig config() {
        return new PricingConfig(
                toInfo(pricingService.current()),
                pricingService.available().stream().map(this::toInfo).toList());
    }

    private StrategyInfo toInfo(PricingStrategy strategy) {
        return new StrategyInfo(strategy.code(), strategy.label(), strategy.description());
    }
}