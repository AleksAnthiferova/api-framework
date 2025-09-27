package restfulPetStore.api.core;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;

public final class RestClient {

	private RestClient() {
	}

	public static Response get(String path) {
		return withBase().get(path);
	}

	public static Response delete(String path) {
		return withBase().delete(path);
	}

	public static Response post(String path, Object body) {
		return withBase().body(body).post(path);
	}

	public static Response put(String path, Object body) {
		return withBase().body(body).put(path);
	}

	public static Response patch(String path, Object body) {
		return withBase().body(body).patch(path);
	}

	public static RequestSpecification withBase() {
		return given()
				.spec(SpecFactory.base())
				.filter(new RetryOn5xxFilter(1))
				.log().all();
	}
}
