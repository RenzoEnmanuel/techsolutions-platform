package pe.techsolutions.platform.catalog;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

@Service
public class CatalogService {

    private static final int MAX_PAGE_SIZE = 50;

    private final ProductRepository repository;

    public CatalogService(ProductRepository repository) {
        this.repository = repository;
    }

    public ProductPage search(ProductFilter filter, int page, int size) {
        if (page < 1) {
            throw new IllegalArgumentException("La página debe ser 1 o mayor");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new IllegalArgumentException("El tamaño de página debe estar entre 1 y " + MAX_PAGE_SIZE);
        }

        Iterator<Product> iterator = new ProductCatalog(repository.findAll()).iterator(filter);
        int skip = (page - 1) * size;
        List<Product> items = new ArrayList<>();
        int totalItems = 0;

        while (iterator.hasNext()) {
            Product product = iterator.next();
            if (totalItems >= skip && items.size() < size) {
                items.add(product);
            }
            totalItems++;
        }

        int totalPages = (int) Math.ceil((double) totalItems / size);
        return new ProductPage(items, page, size, totalItems, totalPages);
    }

    public List<String> categories() {
        Set<String> categories = new TreeSet<>();
        for (Product product : new ProductCatalog(repository.findAll())) {
            categories.add(product.getCategory());
        }
        return List.copyOf(categories);
    }
}