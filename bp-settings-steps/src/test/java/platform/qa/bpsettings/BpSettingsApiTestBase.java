package platform.qa.bpsettings;

import static com.github.tomakehurst.wiremock.client.WireMock.configureFor;

import com.github.tomakehurst.wiremock.WireMockServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

abstract class BpSettingsApiTestBase {

  protected static final String TOKEN = "TEST_TOKEN";

  protected WireMockServer wireMock;
  protected BpSettingsBaseApi api;

  protected abstract String basePath();

  protected abstract BpSettingsBaseApi createApi(String baseUrl);

  @BeforeEach
  void setUpServer() {
    wireMock = new WireMockServer(0);
    wireMock.start();
    configureFor("localhost", wireMock.port());
    api = createApi("http://localhost:" + wireMock.port() + "/");
  }

  @AfterEach
  void tearDownServer() {
    wireMock.stop();
  }
}
