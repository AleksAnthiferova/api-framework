package restfulPetStore.api.clients;

import io.restassured.response.Response;
import restfulPetStore.api.config.Config;
import restfulPetStore.api.core.RestClient;

import java.util.Map;

public class AuthClient {

	private static volatile String token;

	public static synchronized String token() {
		if (token == null)
			token = fetch();
		return token;
	}

	private static String fetch() {
		Response r = RestClient.withBase()
				.body(Map.of("username", Config.username(), "password", Config.password()))
				.post("/auth");
		r.then().statusCode(200);
		return r.jsonPath().getString("token");
	}
}
