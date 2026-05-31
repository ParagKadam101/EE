package com.equalexperts.ecom;

import okhttp3.Call;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProductPriceServiceTest {

	@ParameterizedTest
	@ValueSource(strings = {"", "   "})
	void shouldThrowIOExceptionForInvalidProductName(String productName) {
		ProductPriceService productPriceService = new ProductPriceService();
		IOException exception = assertThrows(IOException.class, () -> {
			productPriceService.getProductPrice(productName);
		});
		assertTrue(exception.getMessage().contains("Product name cannot be null or empty"));
	}

	@Test
	void shouldThrowIOExceptionForNullProductName() {
		ProductPriceService productPriceService = new ProductPriceService();
		IOException exception = assertThrows(IOException.class, () -> {
			productPriceService.getProductPrice(null);
		});
		assertTrue(exception.getMessage().contains("Product name cannot be null or empty"));
	}

	@ParameterizedTest
	@CsvSource({
		"unknown_product,404,Not Found",
		"cornflakes,503,Service Unavailable"
	})
	void shouldFailWhenPriceApiReturnsErrorStatus(String productName, int statusCode, String statusMessage) throws IOException {

		OkHttpClient mockClient = mock(OkHttpClient.class);
		Call mockCall = mock(Call.class);
		when(mockClient.newCall(any(Request.class))).thenReturn(mockCall);

		Request request = new Request.Builder()
				.url("https://equalexperts.github.io/backend-take-home-test-data/" + productName + ".json")
				.get()
				.build();

		Response mockResponse = new Response.Builder()
				.request(request)
				.protocol(Protocol.HTTP_1_1)
				.code(statusCode)
				.message(statusMessage)
				.body(ResponseBody.create(MediaType.get("application/json"), "{}"))
				.build();

		when(mockCall.execute()).thenReturn(mockResponse);

		ProductPriceService productPriceService = new ProductPriceService(mockClient);

		IOException exception = assertThrows(IOException.class, () -> productPriceService.getProductPrice(productName));

		assertTrue(exception.getMessage().contains(productName));
		assertTrue(exception.getMessage().contains("HTTP " + statusCode));

		verify(mockClient).newCall(any(Request.class));
		verify(mockCall).execute();
	}

}