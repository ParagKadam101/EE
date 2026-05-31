package com.equalexperts.ecom;

public record CartItem(Product product, int quantity) {
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CartItem other)) return false;
        return product.equals(other.product);
    }

    @Override
    public int hashCode() {
        return product.hashCode();
    }
}
