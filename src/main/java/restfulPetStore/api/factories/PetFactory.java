package restfulPetStore.api.factories;

import restfulPetStore.api.models.Category;
import restfulPetStore.api.models.Pet;
import restfulPetStore.api.models.Tag;

import java.util.List;

public class PetFactory {

	public static Pet randomAvailablePet() {
		return new Pet(
				Math.abs(System.nanoTime()),
				"Pet_" + System.nanoTime(),
				"available"
		);
	}

	public static Pet randomSoldPet() {
		return new Pet(
				Math.abs(System.nanoTime()),
				"Pet_" + System.nanoTime(),
				"sold"
		);
	}

	public static Pet petWithCategoryAndTags() {
		return new Pet(
				Math.abs(System.nanoTime()),
				"Pet_" + System.nanoTime(),
				"available",
				new Category(1, "Dogs"),
				List.of("https://example.com/photo.jpg"),
				List.of(new Tag(10, "friendly"), new Tag(11, "playful"))
		);
	}
}
