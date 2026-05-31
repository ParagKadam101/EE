package com.equalexperts.ecom;

import java.math.BigDecimal;

public record Product(String name, BigDecimal price) {
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Product other)) return false;
        return name.equals(other.name);
    }

    @Override
    public int hashCode() {
        return name.hashCode();
    }
}
