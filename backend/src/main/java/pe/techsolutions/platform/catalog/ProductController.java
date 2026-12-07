package pe.techsolutions.platform.catalog;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.techsolutions.platform.pricing.PricingService;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final CatalogService catalogService;
    private final PricingService pricingService;

    public ProductController(CatalogService catalogService, PricingService pricingService) {
        this.catalogService = catalogService;
        this.pricingService = pricingService;
    }

    @GetMapping
    public ProductListResponse list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "5") int size) {
        ProductPage result = catalogService.search(new ProductFilter(search, category), page, size);

        List<ProductView> items = result.items().stream()
                .map(product -> ProductView.of(product, pricingService.priceOf(product)))
                .toList();

        return new ProductListResponse(
                items,
                result.page(),
                result.size(),
                result.totalItems(),
                result.totalPages(),
                pricingService.current().label());
    }

    @GetMapping("/categories")
    public List<String> categories() {
        return catalogService.categories();
    }
}