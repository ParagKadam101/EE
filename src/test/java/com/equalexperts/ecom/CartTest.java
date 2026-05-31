package com.equalexperts.ecom;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CartTest {
	
	private Cart cart = new Cart(new BigDecimal("12.50"));

	@Test
	void shouldAddProductWithQuantityOneToCart() {
		Product cornflakes = new Product("cornflakes", new BigDecimal("3.45"));

		cart.addCartItem(cornflakes, 2);

		assertEquals(1, cart.getCartItems().size());
		CartItem actualCartItem = cart.getCartItems().get(0);
		assertEquals(2, actualCartItem.quantity());
		assertEquals("cornflakes", actualCartItem.product().name());
		assertEquals(new BigDecimal("3.45"), actualCartItem.product().price());
	}

	@Test
	void shouldBeAbleToAddProductWithQuantityGreaterThanOne() {
		Product cornflakes = new Product("cornflakes", new BigDecimal("3.45"));
		cart.addCartItem(cornflakes, 3);

		assertEquals(1, cart.getCartItems().size());
		assertEquals(3, cart.getCartItems().get(0).quantity());
	}

	@Test
	void shouldBeAbleToAddDifferentProductToNonEmptyCart() {
		Product product1 = new Product("cornflakes", new BigDecimal("2.52"));
		cart.addCartItem(product1, 1);
		Product product2 = new Product("cheerios", new BigDecimal("8.43"));
		cart.addCartItem(product2, 1);

		List<CartItem> cartItems = cart.getCartItems();

		assertEquals(2, cartItems.size());

		assertEquals(2, cartItems.size());
		assertTrue(cartItems.stream().anyMatch(ci -> ci.product().name().equals("cornflakes") && ci.quantity() == 1));
		assertTrue(cartItems.stream().anyMatch(ci -> ci.product().name().equals("cheerios") && ci.quantity() == 1));
	}

	@Test
	void shouldSumQuantityIfSameProductAddedTwiceAndMergeIntoSingleCartItem() {
		Product frosties = new Product("frosties", new BigDecimal("4.50"));
		cart.addCartItem(frosties, 2);

		cart.addCartItem(frosties, 3);

		assertEquals(1, cart.getCartItems().size());
		CartItem actualCartItem = cart.getCartItems().get(0);
		assertEquals(5, actualCartItem.quantity());
		assertEquals("frosties", actualCartItem.product().name());
		assertEquals(new BigDecimal("4.50"), actualCartItem.product().price());
	}

	@Test
	void shouldNotAddItemWithQuantityZero() {
		Product cornflakes = new Product("cornflakes", new BigDecimal("3.45"));
		cart.addCartItem(cornflakes, 0);

		assertEquals(0, cart.getCartItems().size());
	}

	@Test
	void shouldNotAddItemWithNegativeQuantity() {
		Product cornflakes = new Product("cornflakes", new BigDecimal("3.45"));
		cart.addCartItem(cornflakes, -5);

		assertEquals(0, cart.getCartItems().size());
	}

	@Test
	void shouldNotReduceOrAlterExistingItemWhenAddingInvalidQuantityForExistingProduct() {
		Product cornflakes = new Product("cornflakes", new BigDecimal("3.45"));
		cart.addCartItem(cornflakes, 2);
		cart.addCartItem(cornflakes, -1);

		assertEquals(1, cart.getCartItems().size());
		assertEquals(2, cart.getCartItems().get(0).quantity());
	}

	@Test
	void shouldReturnCopyFromGetCartItemsSoExternalModificationDoesNotAffectInternalState() {
		Product cornflakes = new Product("cornflakes", new BigDecimal("3.45"));
		cart.addCartItem(cornflakes, 2);

		List<CartItem> items = cart.getCartItems();
		items.clear();

		assertEquals(1, cart.getCartItems().size());
	}

	@Test
	void shouldUseProductEqualsToIdentifyDuplicateProducts() {
		Product p1 = new Product("cornflakes", new BigDecimal("3.45"));
		Product p2 = new Product("cornflakes", new BigDecimal("3.45"));

		cart.addCartItem(p1, 1);
		cart.addCartItem(p2, 1);

		assertEquals(1, cart.getCartItems().size());
		assertEquals(2, cart.getCartItems().get(0).quantity());
	}

	@Test
	void shouldCalculateSubtotalForSingleProductType() {
		cart.addCartItem(new Product("cornflakes", new BigDecimal("2.52")), 2);

		assertEquals(new BigDecimal("5.04"), cart.getCartState().subTotal());
	}

	@Test
	void shouldCalculateSubtotalForMultipleProductTypes() {
		cart.addCartItem(new Product("cornflakes", new BigDecimal("2.52")), 2);
		cart.addCartItem(new Product("weetabix", new BigDecimal("9.98")), 1);

		assertEquals(new BigDecimal("15.02"), cart.getCartState().subTotal());
	}

	@Test
	void shouldReturnZeroSubtotalForEmptyCart() {
		assertEquals(new BigDecimal("0.00"), cart.getCartState().subTotal());
	}

	@Test
	void shouldCalculateSubtotalForSingleItem() {
		cart.addCartItem(new Product("frosties", new BigDecimal("3.71")), 1);

		assertEquals(new BigDecimal("3.71"), cart.getCartState().subTotal());
	}

	@Test
	void shouldCalculateTaxAs12Point5PercentOfSubtotal() {
		cart.addCartItem(new Product("cornflakes", new BigDecimal("2.52")), 2);
		cart.addCartItem(new Product("weetabix", new BigDecimal("9.98")), 1);

		assertEquals(new BigDecimal("1.88"), cart.getCartState().tax());
	}

	@Test
	void shouldReturnZeroTaxForEmptyCart() {
		assertEquals(new BigDecimal("0.00"), cart.getCartState().tax());
	}

	@Test
	void shouldRoundTaxUpToTwoDecimalPlaces() {
		cart.addCartItem(new Product("cheerios", new BigDecimal("8.43")), 1);

		assertEquals(new BigDecimal("1.05"), cart.getCartState().tax());
	}

	@Test
	void shouldNotRoundTaxWhenAlreadyExactToTwoDecimalPlaces() {
		cart.addCartItem(new Product("item", new BigDecimal("16.00")), 1);

		assertEquals(new BigDecimal("2.00"), cart.getCartState().tax());
	}

	@Test
	void shouldCalculateTotalAsSubtotalPlusTax() {
		cart.addCartItem(new Product("cornflakes", new BigDecimal("2.52")), 2);
		cart.addCartItem(new Product("weetabix", new BigDecimal("9.98")), 1);

		assertEquals(new BigDecimal("16.90"), cart.getCartState().total());
	}

	@Test
	void shouldReturnZeroTotalForEmptyCart() {
		assertEquals(new BigDecimal("0.00"), cart.getCartState().total());
	}

	@Test
	void shouldCalculateTotalCorrectlyWithRoundedTax() {
		cart.addCartItem(new Product("cheerios", new BigDecimal("8.43")), 1);

		CartState state = cart.getCartState();
		assertEquals(new BigDecimal("8.43"), state.subTotal());
		assertEquals(new BigDecimal("1.05"), state.tax());
		assertEquals(new BigDecimal("9.48"), state.total());
	}
}