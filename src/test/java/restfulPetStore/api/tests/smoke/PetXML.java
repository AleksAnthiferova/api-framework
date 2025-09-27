package restfulPetStore.api.tests.smoke;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import org.testng.annotations.Test;
import restfulPetStore.api.clients.PetClient;
import restfulPetStore.api.factories.PetFactory;
import restfulPetStore.api.models.Category;
import restfulPetStore.api.models.Pet;
import restfulPetStore.api.models.Tag;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.*;

public class PetXML {

	private final PetClient pet = new PetClient();
	private static final String APPLICATION_TYPE_XML = "application/xml";

	@Test
	public void getPetAsXmlShouldContainCorrectName() throws JsonProcessingException {
		Pet petEntity = PetFactory.randomAvailablePet();
		XmlMapper xmlMapper = new XmlMapper();
		String xmlBody = xmlMapper.writeValueAsString(petEntity);
		pet.postRaw(xmlBody, APPLICATION_TYPE_XML )
				.then()
				.statusCode(200);
		pet.get(petEntity.getId(), APPLICATION_TYPE_XML)
				.then()
				.statusCode(200)
				.body(hasXPath("/Pet/name", equalTo("Barsik1")))
				.body(hasXPath("/Pet/status", equalTo("available")));
	}

	@Test
	public void createPetWithTags() throws JsonProcessingException {
		long id = Math.abs(System.nanoTime());
		Pet petEntity = new Pet(
				id,
				"NovaCat",
				"available",
				new Category(1, "Cat"),
				List.of("https://example.com/photo.jpg"),
				List.of(new Tag(10, "friendly"), new Tag(11, "gentle")));

		XmlMapper xmlMapper = new XmlMapper();
		String xmlBody = xmlMapper.writeValueAsString(petEntity);

		pet.postRaw(xmlBody, APPLICATION_TYPE_XML)
				.then()
				.statusCode(200);

		await().pollDelay(java.time.Duration.ofMillis(200))
				.pollInterval(java.time.Duration.ofMillis(300))
				.atMost(java.time.Duration.ofSeconds(5)).untilAsserted(() -> assertThat(pet.get(id, APPLICATION_TYPE_XML).then().extract().statusCode()).isEqualTo(404));

		pet.get(id, APPLICATION_TYPE_XML)
				.then()
				.statusCode(200)
				.body(hasXPath("/Pet/name", equalTo("NovaCat")))
				.body(hasXPath("/Pet/status", equalTo("available")))
				.body(hasXPath("Pet/category/name",equalTo("Cat")))
				.body(hasXPath("Pet/tags"), not(empty()))
				.body(hasXPath("/Pet/tags/tag[10]/name", equalTo("friendly")))
				.body(hasXPath("/Pet/tags/tag[11]/name", equalTo("gentle")));
	}
}
