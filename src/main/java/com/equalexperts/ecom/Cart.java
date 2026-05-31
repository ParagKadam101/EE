package com.equalexperts.ecom;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.math.RoundingMode;

public class Cart {
	private final Set<CartItem> cartItems = new HashSet<>();
	private final BigDecimal taxPercent;
	private CartState cartState;

	{
		BigDecimal zero = new BigDecimal("0.00");
		cartState = new CartState(zero, zero, zero);
	}

	public Cart(BigDecimal taxPercent) {
		this.taxPercent = taxPercent;
	}

	public void addCartItem(Product product, int quantity) {
		if(quantity < 1) return;
		CartItem existing = cartItems.stream()
				.filter(ci -> ci.product().equals(product))
				.findFirst()
				.orElse(null);
		if (existing != null) {
			cartItems.remove(existing);
			cartItems.add(new CartItem(product, existing.quantity() + quantity));
		} else {
			cartItems.add(new CartItem(product, quantity));
		}
		calculateCartState();
	}

	private void calculateCartState() {
		BigDecimal subTotal = new BigDecimal("0");
		for(var cartItem: cartItems) {
			subTotal = subTotal.add(cartItem.product().price().multiply(BigDecimal.valueOf(cartItem.quantity())));
		}

		BigDecimal tax = subTotal.multiply(taxPercent).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

		BigDecimal total = subTotal.add(tax).setScale(2, RoundingMode.HALF_UP);
		cartState = new CartState(subTotal, tax, total);
	}

	public List<CartItem> getCartItems() {
		return new ArrayList<>(cartItems);
	}

	public CartState getCartState() {
		return new CartState(cartState.subTotal(), cartState.tax(), cartState.total());
	}
}
