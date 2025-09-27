package restfulPetStore.api.clients;

import io.restassured.response.Response;
import restfulPetStore.api.core.RestClient;

public class PetClient {

	public Response post(Object dto) {
		return RestClient.post("/pet", dto);
	}

	public Response get(long id) {
		return RestClient.get("/pet/" + id);
	}

	public Response update(Object dto) {
		return RestClient.put("/pet", dto);
	}

	public Response delete(long id) {
		return RestClient.delete("/pet/" + id);
	}

	public Response postRaw(String rawJson) {
		return RestClient.withBase()
				.contentType("application/json")
				.body(rawJson)
				.post("/pet");
	}


	public Response get(long id, String contentType) {
		return RestClient.withBase()
				.accept(contentType)
				.get("/pet/" + id);
	}

	public Response postRaw(String body, String contentType) {
		return RestClient.withBase()
				.contentType(contentType)
				.accept(contentType)
				.body(body)
				.post("/pet");
	}

	public Response findByStatus(String status) {
		return RestClient.get("/pet/findByStatus?status=" + status);
	}

}
