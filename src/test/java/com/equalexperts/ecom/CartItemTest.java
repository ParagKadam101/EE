package com.equalexperts.ecom;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class CartItemTest {

	@Test
	void twoCartItemsShouldBeSameIfProductsAreSameAndQuantityIsSame() {
		Product product = new Product("cornflakes", new BigDecimal("2.52"));
		CartItem item1 = new CartItem(product, 5);
		CartItem item2 = new CartItem(product, 5);
		assertEquals(item1, item2);
	}

	@Test
	void twoCartItemsShouldBeSameIfProductsAreSameAndQuantityIsDifferent() {
		Product product = new Product("cornflakes", new BigDecimal("2.52"));
		CartItem item1 = new CartItem(product, 5);
		CartItem item2 = new CartItem(product, 10);
		assertEquals(item1, item2);
	}

	@Test
	void twoCartItemsShouldNotBeSameIfProductsAreDifferentButQuantityIsSame() {
		Product product1 = new Product("cornflakes", new BigDecimal("2.52"));
		Product product2 = new Product("cheerios", new BigDecimal("8.43"));
		CartItem item1 = new CartItem(product1, 5);
		CartItem item2 = new CartItem(product2, 5);
		assertNotEquals(item1, item2);
	}

	@Test
	void twoCartItemsShouldNotBeSameIfProductsAreDifferentAndQuantityIsDifferent() {
		Product product1 = new Product("cornflakes", new BigDecimal("2.52"));
		Product product2 = new Product("cheerios", new BigDecimal("8.43"));
		CartItem item1 = new CartItem(product1, 5);
		CartItem item2 = new CartItem(product2, 10);
		assertNotEquals(item1, item2);
	}

	@Test
	void equalsWithNullCartItemMustReturnFalse() {
		Product product = new Product("cornflakes", new BigDecimal("2.52"));
		CartItem item = new CartItem(product, 5);
		assertNotEquals(item, null);
	}

	@Test
	void equalsWithSameCartItemMustReturnTrue() {
		Product product = new Product("cornflakes", new BigDecimal("2.52"));
		CartItem item = new CartItem(product, 5);
		assertEquals(item, item);
	}
}