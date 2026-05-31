package com.equalexperts.ecom;

import java.math.BigDecimal;

public record CartState(BigDecimal subTotal, BigDecimal tax, BigDecimal total) {
}
