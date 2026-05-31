package com.equalexperts.ecom;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ProductTest {

	@Test
	void twoProductsShouldBeSameIfNamesAreSameAndPriceIsSame() {
		Product product1 = new Product("cornflakes", new BigDecimal("2.52"));
		Product product2 = new Product("cornflakes", new BigDecimal("2.52"));
		assertEquals(product1, product2);
	}

	@Test
	void twoProductsShouldBeSameIfNamesAreSameAndPriceIsDifferent() {
		Product product1 = new Product("cornflakes", new BigDecimal("2.52"));
		Product product2 = new Product("cornflakes", new BigDecimal("3.00"));
		assertEquals(product1, product2);
	}

	@Test
	void twoProductsShouldNotBeSameIfNamesAreDifferentButPriceIsSame() {
		Product product1 = new Product("cornflakes", new BigDecimal("2.52"));
		Product product2 = new Product("cheerios", new BigDecimal("2.52"));
		assertNotEquals(product1, product2);
	}

	@Test
	void twoProductsShouldNotBeSameIfNamesAreDifferentAndPriceIsDifferent() {
		Product product1 = new Product("cornflakes", new BigDecimal("2.52"));
		Product product2 = new Product("cheerios", new BigDecimal("8.43"));
		assertNotEquals(product1, product2);
	}

	@Test
	void equalsWithNullProductMustReturnFalse() {
		Product product = new Product("cornflakes", new BigDecimal("2.52"));
		assertNotEquals(product, null);
	}

	@Test
	void equalsWithSameProductMustReturnTrue() {
		Product product = new Product("cornflakes", new BigDecimal("2.52"));
		assertEquals(product, product);
	}
}