package restfulPetStore.api.tests.smoke;

import com.github.tomakehurst.wiremock.WireMockServer;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import org.xmlunit.validation.Languages;
import org.xmlunit.validation.ValidationProblem;
import org.xmlunit.validation.ValidationResult;
import org.xmlunit.validation.Validator;
import restfulPetStore.api.models.Category;
import restfulPetStore.api.models.Pet;
import restfulPetStore.api.models.Tag;
import restfulPetStore.api.utils.XmlUtils;

import javax.xml.transform.stream.StreamSource;
import java.io.StringReader;
import java.util.List;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class XMLSchemaValidationTests {

	private WireMockServer wireMockServer;
	private static final String URL_MOCK = "http://localhost:8089";
	private static final String APPLICATION_TYPE_XML = "application/xml";
	private static final String XSD_PATH_FULL = "src/test/resources/schemas/PetFull.xsd";
	private static final String XSD_PATH_SIMPLE = "src/test/resources/schemas/PetSimple.xsd";

	@BeforeMethod
	public void setup() {
		wireMockServer = new WireMockServer(8089);
		wireMockServer.start();
		configureFor("localhost", 8089);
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

	@AfterMethod
	public void teardown() {
		if (wireMockServer != null) {
			wireMockServer.stop();
		}
	}

	@Test
	public void createPetShouldMatchSchema() {
		Pet petEntity = new Pet(Math.abs(System.nanoTime()), "Boris", "available");
		given()
				.baseUri(URL_MOCK)
				.header("Content-Type", APPLICATION_TYPE_XML)
				.body(XmlUtils.toXml(petEntity))
				.when()
				.post("/pet")
				.then()
				.statusCode(201)
				.extract()
				.response();
		ValidationResult result = validateXMLAgainstXSD(XmlUtils.toXml(petEntity), XSD_PATH_SIMPLE);
		assertThat(result.isValid())
				.as("XML must comply with XSD")
				.isTrue();
	}

	@Test
	public void validateCategoryAndTag() {
		long id = Math.abs(System.nanoTime());
		Pet petEntity = new Pet(
				id,
				"Lucky",
				"available",
				new Category(1, "Dogs"),
				List.of("https://example.com/photo.jpg"),
				List.of(new Tag(10, "friendly"), new Tag(11, "playful")));
		given()
				.baseUri(URL_MOCK)
				.header("Content-Type", APPLICATION_TYPE_XML)
				.body(XmlUtils.toXml(petEntity))
				.when()
				.post("/pet")
				.then()
				.statusCode(201)
				.extract()
				.response();
		ValidationResult result = validateXMLAgainstXSD(XmlUtils.toXml(petEntity), XSD_PATH_FULL);
		assertThat(result.isValid())
				.as("XML must comply with XSD")
				.isTrue();
	}

	private ValidationResult validateXMLAgainstXSD(String xml, String xsdPath) {
		Validator validator = Validator.forLanguage(Languages.W3C_XML_SCHEMA_NS_URI);
		validator.setSchemaSource(new StreamSource(xsdPath));
		return validator.validateInstance(new StreamSource(new StringReader(xml)));
	}

	private void printValidationProblems(ValidationResult result) {
		if (!result.isValid()) {
			for (ValidationProblem problem : result.getProblems()) {
				System.out.println("Validation Problem: " + problem.getMessage());
			}
		}
	}
}
