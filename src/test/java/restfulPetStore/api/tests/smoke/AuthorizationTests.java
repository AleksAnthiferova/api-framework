package restfulPetStore.api.tests.smoke;

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import restfulPetStore.api.factories.PetFactory;
import restfulPetStore.api.models.Pet;
import restfulPetStore.api.tests.baseTest.BaseWireMockTest;
import restfulPetStore.api.utils.JsonUtils;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.hamcrest.Matchers.equalTo;
import static io.restassured.RestAssured.given;

public class AuthorizationTests extends BaseWireMockTest {

	private static final String URL_MOCK = "http://localhost:8089";

	@BeforeMethod
	public void setup() {
		Pet petEntity = PetFactory.randomAvailablePet();
		wireMockServer.stubFor(post(urlEqualTo("/auth/token"))
				.willReturn(aResponse()
						.withHeader("Content-Type", "application/json")
						.withStatus(200)
						.withBody("{\"token\": \"abc123\"}")));

		wireMockServer.stubFor(get(urlEqualTo("/pet/123"))
				.withHeader("Authorization", absent())
				.willReturn(aResponse()
						.withStatus(401)
						.withBody("{\"error\":\"Unauthorized\"}")));

		wireMockServer.stubFor(get(urlEqualTo("/pet/123"))
				.withHeader("Authorization", com.github.tomakehurst.wiremock.client.WireMock.equalTo("Bearer abc123"))
				.willReturn(aResponse()
						.withStatus(200)
						.withHeader("Content-Type", "application/json")
						.withBody(JsonUtils.toJson(petEntity))));

		wireMockServer.stubFor(get(urlEqualTo("/pet/123"))
				.withHeader("Authorization", com.github.tomakehurst.wiremock.client.WireMock.equalTo("Bearer wrongtoken"))
				.willReturn(aResponse()
						.withHeader("Content-Type", "application/json")
						.withStatus(403)
						.withBody("{\"error\":\"Forbidden\"}")));

	}

	@Test
	public void shouldReturnUnauthorizedWithoutToken() {
		given().baseUri(URL_MOCK)
				.when()
				.get("/pet/123")
				.then()
				.statusCode(401);
	}

	@Test
	public void shouldReturnForbiddenWithWrongToken() {
		given().baseUri(URL_MOCK)
				.when()
				.header("Authorization", "Bearer wrongtoken")
				.get("/pet/123")
				.then()
				.statusCode(403)
				.body("error", equalTo("Forbidden"));

	}

	@Test
	public void shouldReturnPetWithValidToken() {

		String token = given().baseUri(URL_MOCK)
				.when()
				.post("/auth/token")
				.then()
				.statusCode(200)
				.extract()
				.path("token");

		given().baseUri(URL_MOCK)
				.when()
				.header("Authorization", "Bearer " + token)
				.get("/pet/123")
				.then()
				.statusCode(200)
				.body("id", equalTo(123))
				.body("name", equalTo("MockedPet"))
				.body("status", equalTo("available"));
	}
}
