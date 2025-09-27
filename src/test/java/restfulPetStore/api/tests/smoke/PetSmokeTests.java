package restfulPetStore.api.tests.smoke;

import io.restassured.response.Response;
import org.testng.annotations.Test;
import restfulPetStore.api.clients.PetClient;
import restfulPetStore.api.factories.PetFactory;
import restfulPetStore.api.models.Pet;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

public class PetSmokeTests {

	private final PetClient pet = new PetClient();

	@Test(groups = { "smoke" })
	public void healthCheckShouldReturn404ForNonExistingPet() {
		pet.get(0L).then().statusCode(404);
	}

	@Test(groups = { "smoke" })
	public void createPetShouldWork() {
		Pet petEntity = PetFactory.randomAvailablePet();
		var createdId = pet.post(petEntity)
				.then()
				.statusCode(200)
				.extract()
				.path("id");
		assertThat(((Number) createdId).longValue()).isEqualTo(petEntity.getId());
	}

	@Test(groups = { "smoke" })
	public void createPetShouldWorkAndReturnCorrectNameAndID() {
		Pet petEntity = PetFactory.randomAvailablePet();
		Response response = pet.post(petEntity)
				.then()
				.statusCode(200)
				.extract()
				.response();
		long id = response.jsonPath().getLong("id");
		String name = response.jsonPath().getString("name");
		assertThat(id).isEqualTo(petEntity.getId());
		assertThat(name).isEqualTo(petEntity.getName());
	}

	@Test(groups = { "smoke" })
	public void createdPetShouldBeAvailable() {
		Pet petEntity = PetFactory.randomAvailablePet();
		Response createPet = pet.post(petEntity)
				.then()
				.statusCode(200)
				.extract()
				.response();
		long createdPetId = createPet.jsonPath().getLong("id");
		Response response = pet.get(createdPetId)
				.then()
				.statusCode(200)
				.extract()
				.response();
		assertThat(response.jsonPath().getString("name")).isEqualTo("Nova1");
		assertThat(response.jsonPath().getString("status")).isEqualTo("available");
	}

	@Test(groups = { "smoke" })
	public void updatePetShouldChangeNameAndStatus() {
		Pet petEntity = PetFactory.randomAvailablePet();
		Response createPet = pet.post(petEntity)
				.then()
				.statusCode(200)
				.extract()
				.response();
		long createdPetId = createPet.jsonPath().getLong("id");
		pet.update(new Pet(createdPetId, "Tuzik5", "sold")).then().statusCode(200).extract().response();
		Response getUpdatedPet = pet.get(createdPetId)
				.then().statusCode(200)
				.extract()
				.response();
		assertThat(getUpdatedPet.jsonPath().getLong("id")).isEqualTo(createdPetId);
		assertThat(getUpdatedPet.jsonPath().getString("name")).isEqualTo("Tuzik5");
		assertThat(getUpdatedPet.jsonPath().getString("status")).isEqualTo("sold");
	}

	@Test(groups = { "smoke" })
	public void deletePetShouldRemovePet() {
		Pet petEntity = PetFactory.randomAvailablePet();
		long createdId = pet.post(petEntity)
				.then()
				.statusCode(200)
				.extract()
				.jsonPath()
				.getLong("id");
		assertThat(createdId).isEqualTo(petEntity.getId());
		int delCode = pet.delete(createdId)
				.then()
				.extract()
				.statusCode();
		assertThat(delCode).isIn(200, 404);
		await().pollDelay(java.time.Duration.ofMillis(200))
				.pollInterval(java.time.Duration.ofMillis(300))
				.atMost(java.time.Duration.ofSeconds(5))
				.untilAsserted(() -> assertThat(pet.get(createdId).then().extract().statusCode()).isEqualTo(404));
	}

	@Test(groups = { "smoke" })
	public void getNonExistingPetShouldReturn404() {
		long notValidId = Long.MAX_VALUE;
		pet.get(notValidId)
				.then()
				.statusCode(404);
	}

	@Test(groups = { "smoke" })
	public void postWithEmptyBodyShouldReturn500() {
		pet.postRaw("{}")
				.then().statusCode(org.hamcrest.Matchers.anyOf(
						org.hamcrest.Matchers.is(400),
						org.hamcrest.Matchers.is(405),
						org.hamcrest.Matchers.is(500)
				));
	}
}
