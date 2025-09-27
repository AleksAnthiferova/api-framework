package restfulPetStore.api.tests.smoke;

import io.restassured.response.Response;
import org.testng.annotations.Test;
import restfulPetStore.api.clients.PetClient;
import restfulPetStore.api.factories.PetFactory;
import restfulPetStore.api.models.Category;
import restfulPetStore.api.models.Pet;
import restfulPetStore.api.models.Tag;

import java.util.List;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonSchemaValidationTests {

	private final PetClient pet = new PetClient();

	@Test(groups = { "smoke" })
	public void createPetShouldMatchSchema() {
		Pet petEntity = PetFactory.randomAvailablePet();
		pet.post(petEntity)
				.then()
				.statusCode(200)
				.assertThat()
				.body(matchesJsonSchemaInClasspath("schemas/pet.json"));
	}

	@Test(groups = { "smoke" })
	public void deletePet_responseShouldMatchOpResultSchema() {
		Pet createdPet = PetFactory.randomAvailablePet();
		pet.post(createdPet).then().statusCode(200);
		long id = createdPet.getId();
		var del = pet.delete(id)
				.then()
				.statusCode(200)
				.extract()
				.response();
		String ct = del.getHeader("Content-Type");
		if (ct != null && ct.startsWith("application/json")) {
			del.then().body(matchesJsonSchemaInClasspath("schemas/op-result.json"));
			assertThat(del.jsonPath().getString("message")).isEqualTo(String.valueOf(id));
		} else {
			assertThat(del.asString()).isNotBlank();
		}
	}

	@Test(groups = { "smoke" })
	public void findByStatus_shouldMatchArraySchema() {
		pet.findByStatus("available")
				.then()
				.statusCode(200)
				.body(matchesJsonSchemaInClasspath("schemas/pet-list-min.json"));
	}

	@Test(groups = { "smoke" })
	public void createPetAndValidateSchema() {
		pet.post(PetFactory.randomAvailablePet())
				.then()
				.statusCode(200)
				.assertThat()
				.body(matchesJsonSchemaInClasspath("schemas/pet.json"));
	}

	@Test(groups = { "smoke" })
	public void createPetWithCategoryAndTagsShouldMatchSchema() {
		Pet petEntity = PetFactory.petWithCategoryAndTags();
		pet.post(petEntity)
				.then()
				.statusCode(200)
				.assertThat()
				.body(matchesJsonSchemaInClasspath("schemas/pet.json"))
				.body("category.name", equalTo("Dogs"))
				.body("tags", not(empty()))
				.body("tags[0].name", equalTo("friendly"));
	}

	@Test(groups = { "smoke" })
	public void updatePetWithCategoryAndTagsShouldMatchSchema() {
		Pet petEntity = PetFactory.petWithCategoryAndTags();
		Response createPet = pet.post(petEntity)
				.then()
				.statusCode(200)
				.extract()
				.response();
		long createdPetId = createPet.jsonPath().getLong("id");
		pet.update(new Pet(createdPetId,
						"NewUnlucky1",
						"sold",
						new Category(1, "Cat"),
						List.of("https://example.com/photo.jpg"),
						List.of(new Tag(10, "friendly"), new Tag(11, "playful"), new Tag(12, "scotish fold"))))
				.then()
				.statusCode(200)
				.body(matchesJsonSchemaInClasspath("schemas/pet.json"))
				.body("name", equalTo("NewUnlucky1"))
				.body("status", equalTo("sold"))
				.body("tags.name", hasItems("friendly", "playful", "scotish fold"))
				.body("tags", hasSize(3));
	}

	@Test(groups = { "smoke" })
	public void updateCategoryValidateSchema() {
		long id = Math.abs(System.nanoTime());
		Pet petEntity = new Pet(
				id,
				"SomeName2",
				"available",
				new Category(1, "Cat"),
				List.of("https://example.com/photo.jpg"),
				List.of(new Tag(10, "friendly"))
		);
		Response createPet = pet.post(petEntity)
				.then()
				.statusCode(200)
				.extract()
				.response();
		long createdPetId = createPet.jsonPath().getLong("id");
		pet.update(new Pet(createdPetId,
						"SomeName2",
						"available",
						new Category(1, "Dog"),
						List.of("https://example.com/photo.jpg"),
						List.of(new Tag(10, "friendly"))))
				.then()
				.statusCode(200)
				.body(matchesJsonSchemaInClasspath("schemas/pet.json"))
				.body("name", equalTo("SomeName2"))
				.body("status", equalTo("available"))
				.body("category.name", equalTo("Dog"));
	}
}
