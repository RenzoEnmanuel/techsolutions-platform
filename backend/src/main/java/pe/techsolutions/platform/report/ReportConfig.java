package pe.techsolutions.platform.report;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import pe.techsolutions.platform.auth.AuthService;
import pe.techsolutions.platform.catalog.ProductRepository;
import pe.techsolutions.platform.pricing.PricingService;

import java.time.Clock;

@Configuration
public class ReportConfig {

    @Bean
    public ReportService reportService(ProductRepository products,
                                       PricingService pricing,
                                       Clock clock,
                                       AuthService authService) {
        ReportService real = new RealReportService(products, pricing, clock);
        return new ReportServiceProxy(real, authService);
    }
}