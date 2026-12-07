package pe.techsolutions.platform.catalog;

import java.util.Iterator;
import java.util.List;

public class ProductCatalog implements Iterable<Product> {

    private final List<Product> products;

    public ProductCatalog(List<Product> products) {
        this.products = List.copyOf(products);
    }

    @Override
    public Iterator<Product> iterator() {
        return iterator(ProductFilter.none());
    }

    public Iterator<Product> iterator(ProductFilter filter) {
        return new FilteredProductIterator(products, filter);
    }
}