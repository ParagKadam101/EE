package com.equalexperts.ecom;

import com.google.gson.Gson;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Objects;

public class ProductPriceService {

	private static final String BASE_URL = "https://equalexperts.github.io/backend-take-home-test-data/";
	private static final Gson gson = new Gson();
	private final OkHttpClient client;

	public ProductPriceService() {
		this(new OkHttpClient());
	}

	public ProductPriceService(OkHttpClient client) {
		this.client = client;
	}

	public BigDecimal getProductPrice(String productName) throws IOException {
		validateProductName(productName);
		String url = buildProductUrl(productName);
		Request request = new Request.Builder()
				.url(url)
				.get()
				.build();

		try (Response response = client.newCall(request).execute()) {
			if (!response.isSuccessful()) {
				throw new IOException("Failed to retrieve price for product '" + productName + "': HTTP " + response.code());
			}

			String jsonBody = getResponseBody(response);
			PriceResponse priceResponse = gson.fromJson(jsonBody, PriceResponse.class);

			return priceResponse.price();
		}
	}

	private void validateProductName(String productName) throws IOException {
		if (productName == null || productName.trim().isEmpty()) {
			throw new IOException("Product name cannot be null or empty");
		}
	}

	private String buildProductUrl(String productName) {
		return Objects.requireNonNull(HttpUrl.parse(BASE_URL))
				.newBuilder()
				.addPathSegment(productName + ".json")
				.build()
				.toString();
	}

	private String getResponseBody(Response response) throws IOException {
		if (response.body() == null) {
			throw new IOException("Response body is null");
		}
		return response.body().string();
	}
}
