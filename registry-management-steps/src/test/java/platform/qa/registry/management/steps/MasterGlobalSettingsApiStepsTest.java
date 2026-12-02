package platform.qa.registry.management.steps;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import org.apache.http.HttpStatus;
import org.junit.jupiter.api.*;
import platform.qa.entities.Service;
import platform.qa.entities.User;
import platform.qa.registry.management.dto.response.GlobalSettings;
import platform.qa.registry.management.dto.response.ValidationErrorResponse;

class MasterGlobalSettingsApiStepsTest {

  private static final ObjectMapper mapper = new ObjectMapper();
  private static WireMockServer wireMock;
  private MasterGlobalSettingsApiSteps steps;

  @BeforeAll
  static void start() {
    wireMock = new WireMockServer(WireMockConfiguration.options().dynamicPort());
    wireMock.start();
    configureFor("localhost", wireMock.port());
  }

  @AfterAll
  static void stop() {
    wireMock.stop();
  }

  @BeforeEach
  void setup() {
    Service service =
        new Service("http://localhost:" + wireMock.port(), new User("usr", "token123"));
    steps = new MasterGlobalSettingsApiSteps(service);
  }

  private ValidationErrorResponse buildError() {
    ValidationErrorResponse error = new ValidationErrorResponse();
    error.setMessage("ERR");
    error.setCode("unauthorized");
    error.setTraceId("123");
    return error;
  }

  // =============================================================
  // SUCCESS GET
  // =============================================================
  @Test
  void testGetGlobalSettings_success() throws Exception {
    GlobalSettings settings =
        GlobalSettings.builder()
            .title("MasterTitle")
            .titleFull("MasterFullTitle")
            .theme("dark")
            .supportEmail("help@master.com")
            .supportChannelUrl("https://master.chat")
            .build();

    stubFor(
        get(urlEqualTo("/versions/master/settings"))
            .willReturn(
                aResponse()
                    .withStatus(HttpStatus.SC_OK)
                    .withHeader("Content-Type", "application/json")
                    .withBody(mapper.writeValueAsString(settings))));

    GlobalSettings resp = steps.getGlobalSettings();

    assertThat(resp.getTitle()).isEqualTo("MasterTitle");
    assertThat(resp.getTheme()).isEqualTo("dark");
  }

  // =============================================================
  // UNAUTHORIZED GET
  // =============================================================
  @Test
  void testGetMasterGlobalSettingsUnauthorized() throws Exception {
    stubFor(
        get(urlEqualTo("/versions/master/settings"))
            .willReturn(
                aResponse()
                    .withStatus(HttpStatus.SC_UNAUTHORIZED)
                    .withHeader("Content-Type", "application/json")
                    .withBody(mapper.writeValueAsString(buildError()))));

    ValidationErrorResponse resp = steps.getMasterGlobalSettingsUnauthorized();

    assertThat(resp.getCode()).isEqualTo("unauthorized");
  }

  // =============================================================
  // INVALID JSON
  // =============================================================
  @Test
  void testGetGlobalSettings_invalidJson() {
    stubFor(
        get(urlEqualTo("/versions/master/settings"))
            .willReturn(
                aResponse()
                    .withStatus(HttpStatus.SC_OK)
                    .withHeader("Content-Type", "application/json")
                    .withBody("{ invalid json")));

    assertThrows(Exception.class, steps::getGlobalSettings);
  }

  // =============================================================
  // NOT FOUND → must throw AssertionError
  // =============================================================
  @Test
  void testGetGlobalSettings_notFound() {
    stubFor(
        get(urlEqualTo("/versions/master/settings"))
            .willReturn(aResponse().withStatus(HttpStatus.SC_NOT_FOUND)));

    assertThrows(AssertionError.class, steps::getGlobalSettings);
  }
}
