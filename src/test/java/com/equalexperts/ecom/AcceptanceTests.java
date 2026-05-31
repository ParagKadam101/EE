package com.equalexperts.ecom;

import okhttp3.Call;
import okhttp3.OkHttpClient;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AcceptanceTests {

	@Mock
	private OkHttpClient okHttpClientMock;

	private Cart cart = new Cart(new BigDecimal("12.50"));

	@Test
	void shouldBeAbleToAddProductToCart() {
		Product product = new Product("cornflakes", new BigDecimal("2.52"));
		cart.addCartItem(product, 1);

		List<CartItem> cartItems = cart.getCartItems();

		assertEquals(1, cartItems.size());
		assertEquals("cornflakes", cartItems.get(0).product().name());
		assertEquals(1, cartItems.get(0).quantity());
	}

	@Test
	void shouldBeAbleToRetrieveProductPriceByProductName() throws IOException {
		Response mockResponse = mock(Response.class);
		ResponseBody mockBody = mock(ResponseBody.class);
		Call mockCall = mock(Call.class);

		when(mockBody.string()).thenReturn("{\"price\":2.52}");
		when(mockResponse.isSuccessful()).thenReturn(true);
		when(mockResponse.body()).thenReturn(mockBody);
		when(mockCall.execute()).thenReturn(mockResponse);
		when(okHttpClientMock.newCall(argThat(request ->
			"https://equalexperts.github.io/backend-take-home-test-data/cornflakes.json".
				equals(request.url().toString())
		))).thenReturn(mockCall);

		ProductPriceService productPriceService = new ProductPriceService(okHttpClientMock);
		BigDecimal cornflakesPrice = productPriceService.getProductPrice("cornflakes");

		Assertions.assertEquals(new BigDecimal("2.52"), cornflakesPrice);
	}

	@Test
	void shouldHaveCartStateAvailable() {

		Product cornflakes = new Product("cornflakes", new BigDecimal("2.52"));
		Product cheerios = new Product("cheerios", new BigDecimal("8.43"));
		Product frosties = new Product("frosties", new BigDecimal("4.99"));

		cart.addCartItem(cornflakes, 2);
		cart.addCartItem(cheerios, 1);
		cart.addCartItem(frosties, 3);

		CartState cartState = cart.getCartState();

		assertEquals("28.44", cartState.subTotal().toPlainString());
		assertEquals("3.56", cartState.tax().toPlainString());
		assertEquals("32.00", cartState.total().toPlainString());
	}
}
