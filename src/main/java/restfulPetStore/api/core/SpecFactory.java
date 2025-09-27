package restfulPetStore.api.core;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.specification.RequestSpecification;
import restfulPetStore.api.config.Config;

public class SpecFactory {

	/** Default request spec with base URL (depends on env/mock flag) */
	public static RequestSpecification base() {
		return new RequestSpecBuilder()
				.setBaseUri(Config.effectiveBaseUrl())
				.setRelaxedHTTPSValidation()
				.setContentType("application/json")
				.build();
	}
}
