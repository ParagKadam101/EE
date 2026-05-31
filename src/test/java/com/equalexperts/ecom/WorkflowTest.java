package com.equalexperts.ecom;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class WorkflowTest {

	private final BigDecimal taxPercent = new BigDecimal("12.50");
	private final ProductPriceService productPriceService = new ProductPriceService();

	@Test
	void endToEndTest() throws IOException {
		Cart cart = new Cart(taxPercent);

		Product cornFlakes = new Product("cornflakes", productPriceService.getProductPrice("cornflakes")); // 2.52
		Product shreddies = new Product("shreddies", productPriceService.getProductPrice("shreddies")); // 4.68
		Product weetabix = new Product("weetabix", productPriceService.getProductPrice("weetabix")); // 9.98

		cart.addCartItem(cornFlakes, 2);
		cart.addCartItem(shreddies, 5);
		cart.addCartItem(weetabix, 4);

		CartState cartState = cart.getCartState();

		assertEquals("68.36", cartState.subTotal().toPlainString());
		assertEquals("8.55", cartState.tax().toPlainString());
		assertEquals("76.91", cartState.total().toPlainString());
	}
}
