package pe.techsolutions.platform.catalog;

import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

class FilteredProductIterator implements Iterator<Product> {

    private final List<Product> products;
    private final ProductFilter filter;
    private int position = 0;

    FilteredProductIterator(List<Product> products, ProductFilter filter) {
        this.products = products;
        this.filter = filter;
    }

    @Override
    public boolean hasNext() {
        while (position < products.size()) {
            if (filter.matches(products.get(position))) {
                return true;
            }
            position++;
        }
        return false;
    }

    @Override
    public Product next() {
        if (!hasNext()) {
            throw new NoSuchElementException("No hay más productos");
        }
        return products.get(position++);
    }
}