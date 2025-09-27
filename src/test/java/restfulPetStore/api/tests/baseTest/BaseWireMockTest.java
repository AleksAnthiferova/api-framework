package restfulPetStore.api.tests.baseTest;

import com.github.tomakehurst.wiremock.WireMockServer;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;

import static com.github.tomakehurst.wiremock.client.WireMock.configureFor;

public class BaseWireMockTest {

	protected static WireMockServer wireMockServer;

	@BeforeClass
	public void globalSetup() {
		wireMockServer = new WireMockServer(8089);
		wireMockServer.start();
		configureFor("localhost", 8089);
	}


	@AfterClass
	public void globalTeardown() {
		if (wireMockServer != null) {
			wireMockServer.stop();
		}
	}
}
