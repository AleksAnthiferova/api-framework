package restfulPetStore.api.tests.smoke;

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import restfulPetStore.api.models.Pet;
import restfulPetStore.api.tests.baseTest.BaseWireMockTest;
import restfulPetStore.api.utils.XmlUtils;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasXPath;

public class WireMockSimpleTestXML extends BaseWireMockTest {

	private static final String URL_MOCK = "http://localhost:8089";
	private static final String APPLICATION_TYPE_XML = "application/xml";

	@BeforeMethod
	public void setup() {
		Pet petEntity = new Pet(123, "MockedPet", "available");
		String xmlBody = XmlUtils.toXml(petEntity);
		Pet updatedPet = new Pet(123, "UpdatedPet", "sold");
		wireMockServer.stubFor(post(urlEqualTo("/pet"))
				.willReturn(aResponse()
						.withHeader("Content-Type", APPLICATION_TYPE_XML)
						.withStatus(201)
						.withBody(xmlBody)));
		wireMockServer.stubFor(get(urlEqualTo("/pet/123"))
				.willReturn(aResponse()
						.withHeader("Content-Type", APPLICATION_TYPE_XML)
						.withStatus(200)
						.withBody(xmlBody)));
		wireMockServer.stubFor(get(urlEqualTo("/pet/999"))
				.willReturn(aResponse()
						.withHeader("Content-Type", APPLICATION_TYPE_XML)
						.withStatus(404)
						.withBody("<error><code>404</code><message>Pet not found</message></error>")));
		wireMockServer.stubFor(put(urlEqualTo("/pet/123"))
				.willReturn(aResponse()
						.withHeader("Content-Type", APPLICATION_TYPE_XML)
						.withStatus(200)
						.withBody(XmlUtils.toXml(updatedPet))));
	}

	@Test
	public void shouldReturnMockedPet() {
		given()
				.baseUri(URL_MOCK)
				.when()
				.get("/pet/123")
				.then()
				.statusCode(200)
				.body(hasXPath("/Pet/name", equalTo("MockedPet")))
				.body(hasXPath("/Pet/status", equalTo("available")));
	}

	@Test
	public void shouldReturnMockedPetByID() {
		Pet petEntity = new Pet(123, "MockedPet", "available");
		String xmlBody = XmlUtils.toXml(petEntity);

		given()
				.baseUri(URL_MOCK)
				.contentType(APPLICATION_TYPE_XML)
				.body(xmlBody)
				.when()
				.post("/pet")
				.then()
				.statusCode(201)
				.body(hasXPath("/Pet/name", equalTo("MockedPet")));

		given()
				.baseUri(URL_MOCK)
				.when()
				.get("/pet/123")
				.then()
				.statusCode(200)
				.body(hasXPath("/Pet/status", equalTo("available")));
	}

	@Test
	public void petNotFound() {
		given()
				.baseUri(URL_MOCK)
				.when()
				.get("/pet/999")
				.then()
				.statusCode(404)
				.body(hasXPath("/error/code", equalTo("404")))
				.body(hasXPath("/error/message", equalTo("Pet not found")));
	}

	@Test
	public void updatePetShouldReturnUpdatedXml() {
		given()
				.baseUri(URL_MOCK)
				.when()
				.put("/pet/123")
				.then()
				.statusCode(200)
				.body(hasXPath("/Pet/name", equalTo("UpdatedPet")))
				.body(hasXPath("/Pet/status", equalTo("sold")));
	}
}
