package platform.qa.registry.management.steps;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import org.apache.http.HttpStatus;
import org.junit.jupiter.api.*;
import platform.qa.entities.Service;
import platform.qa.entities.User;
import platform.qa.registry.management.dto.response.ValidationErrorResponse;

class MasterFormNegativeApiStepsTest {

  private static final ObjectMapper mapper = new ObjectMapper();
  private static WireMockServer wireMock;
  private MasterFormNegativeApiSteps steps;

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
    wireMock.resetAll();
    Service service =
        new Service("http://localhost:" + wireMock.port(), new User("usr", "token123"));
    steps = new MasterFormNegativeApiSteps(service);
  }

  private ValidationErrorResponse buildError(String message, String code) {
    ValidationErrorResponse error = new ValidationErrorResponse();
    error.setMessage(message);
    error.setCode(code);
    error.setTraceId("123");
    return error;
  }

  @Test
  void testGetMasterFormUnauthorized() throws Exception {
    stubFor(
        get(urlEqualTo("/versions/master/forms/formA"))
            .willReturn(
                aResponse()
                    .withStatus(HttpStatus.SC_UNAUTHORIZED)
                    .withHeader("Content-Type", "application/json")
                    .withBody(mapper.writeValueAsString(buildError("unauthorized", "ERR")))));

    ValidationErrorResponse resp = steps.getMasterFormUnauthorized("formA");

    assertThat(resp.getMessage()).isEqualTo("unauthorized");
    assertThat(resp.getCode()).isEqualTo("ERR");
  }

  @Test
  void testGetMasterFormNotFound() throws Exception {
    stubFor(
        get(urlEqualTo("/versions/master/forms/form404"))
            .willReturn(
                aResponse()
                    .withStatus(HttpStatus.SC_NOT_FOUND)
                    .withHeader("Content-Type", "application/json")
                    .withBody(mapper.writeValueAsString(buildError("not found", "NOT_FOUND")))));

    ValidationErrorResponse resp = steps.getMasterFormNotFound("form404");

    assertThat(resp.getMessage()).isEqualTo("not found");
    assertThat(resp.getCode()).isEqualTo("NOT_FOUND");
  }

  @Test
  void testGetMasterFormsUnauthorized() throws Exception {
    stubFor(
        get(urlEqualTo("/versions/master/forms"))
            .willReturn(
                aResponse()
                    .withStatus(HttpStatus.SC_UNAUTHORIZED)
                    .withHeader("Content-Type", "application/json")
                    .withBody(mapper.writeValueAsString(buildError("unauthorized list", "ERR")))));

    ValidationErrorResponse resp = steps.getMasterFormsUnauthorized();

    assertThat(resp.getMessage()).isEqualTo("unauthorized list");
    assertThat(resp.getCode()).isEqualTo("ERR");
  }

  @Test
  void testPostMasterFormUnauthorized() throws Exception {
    stubFor(
        post(urlEqualTo("/versions/master/forms/formA"))
            .willReturn(
                aResponse()
                    .withStatus(HttpStatus.SC_UNAUTHORIZED)
                    .withHeader("Content-Type", "application/json")
                    .withBody(
                        mapper.writeValueAsString(buildError("unauthorized create", "ERR")))));

    ValidationErrorResponse resp = steps.postMasterFormUnauthorized("formA");

    assertThat(resp.getMessage()).isEqualTo("unauthorized create");
    assertThat(resp.getCode()).isEqualTo("ERR");
    wireMock.verify(postRequestedFor(urlEqualTo("/versions/master/forms/formA")));
  }
}
