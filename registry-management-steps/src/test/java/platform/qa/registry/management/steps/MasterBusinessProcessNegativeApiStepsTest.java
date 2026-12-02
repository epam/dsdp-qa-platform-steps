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

class MasterBusinessProcessNegativeApiStepsTest {

  private static final ObjectMapper mapper = new ObjectMapper();
  private static WireMockServer wireMock;
  private MasterBusinessProcessNegativeApiSteps steps;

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
  void init() {
    wireMock.resetAll();
    Service service =
        new Service("http://localhost:" + wireMock.port(), new User("usr", "token123"));
    steps = new MasterBusinessProcessNegativeApiSteps(service);
  }

  private ValidationErrorResponse buildError(String message, String code) {
    ValidationErrorResponse error = new ValidationErrorResponse();
    error.setMessage(message);
    error.setCode(code);
    error.setTraceId("123");
    return error;
  }

  @Test
  void testGetBusinessProcessContentUnauthorized() throws Exception {
    stubFor(
        get(urlEqualTo("/versions/master/business-processes/bp1"))
            .willReturn(
                aResponse()
                    .withStatus(HttpStatus.SC_UNAUTHORIZED)
                    .withHeader("Content-Type", "application/json")
                    .withBody(mapper.writeValueAsString(buildError("unauthorized", "ERR")))));

    ValidationErrorResponse resp = steps.getBusinessProcessContentUnauthorized("bp1");

    assertThat(resp.getMessage()).isEqualTo("unauthorized");
    assertThat(resp.getCode()).isEqualTo("ERR");
  }

  @Test
  void testGetBusinessProcessContentNotFound() throws Exception {
    stubFor(
        get(urlEqualTo("/versions/master/business-processes/bp1"))
            .willReturn(
                aResponse()
                    .withStatus(HttpStatus.SC_NOT_FOUND)
                    .withHeader("Content-Type", "application/json")
                    .withBody(mapper.writeValueAsString(buildError("not found", "NOT_FOUND")))));

    ValidationErrorResponse resp = steps.getBusinessProcessContentNotFound("bp1");

    assertThat(resp.getMessage()).isEqualTo("not found");
    assertThat(resp.getCode()).isEqualTo("NOT_FOUND");
  }

  @Test
  void testGetListBusinessProcessContentUnauthorized() throws Exception {
    stubFor(
        get(urlEqualTo("/versions/master/business-processes"))
            .willReturn(
                aResponse()
                    .withStatus(HttpStatus.SC_UNAUTHORIZED)
                    .withHeader("Content-Type", "application/json")
                    .withBody(mapper.writeValueAsString(buildError("unauthorized list", "ERR")))));

    ValidationErrorResponse resp = steps.getListBusinessProcessContentUnauthorized();

    assertThat(resp.getMessage()).isEqualTo("unauthorized list");
    assertThat(resp.getCode()).isEqualTo("ERR");
  }
}
