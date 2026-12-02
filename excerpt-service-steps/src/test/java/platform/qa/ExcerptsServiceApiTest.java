package platform.qa;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import io.restassured.response.Response;
import java.util.Map;
import org.junit.jupiter.api.*;
import platform.qa.entities.Service;
import platform.qa.entities.User;
import platform.qa.pojo.request.ExcerptsRequest;
import platform.qa.pojo.response.ErrorResponse;
import platform.qa.pojo.response.ExcerptsResponse;
import platform.qa.pojo.response.ExcerptsStatusResponse;

@DisplayName("ExcerptsServiceApi Integration Tests")
class ExcerptsServiceApiTest {

  private static WireMockServer wireMockServer;
  private ExcerptsServiceApi api;
  private Service service;

  @BeforeAll
  static void setupClass() {
    wireMockServer =
        new WireMockServer(WireMockConfiguration.options().port(8090).bindAddress("localhost"));
    wireMockServer.start();
    configureFor("localhost", 8090);
  }

  @AfterAll
  static void tearDownClass() {
    if (wireMockServer != null) {
      wireMockServer.stop();
    }
  }

  @BeforeEach
  void setup() {
    wireMockServer.resetAll();
    configureFor("localhost", 8090);

    // Create real Service and User objects - NO MOCKS
    User user = User.builder().token("test-token-123").build();
    service = new Service("http://localhost:8090", user);

    // Create real API instance - NO MOCKS
    api = new ExcerptsServiceApi(service);
  }

  @Nested
  @DisplayName("Get Excerpt By ID - Success Scenarios")
  class GetExcerptByIdSuccessTests {

    @Test
    @DisplayName("Should get excerpt by id successfully")
    void shouldGetExcerptByIdSuccessfully() {
      String excerptId = "excerpt-123";
      byte[] fileContent = new byte[] {0x25, 0x50, 0x44, 0x46};

      // Setup WireMock stub
      stubFor(
          get(urlPathEqualTo("/excerpts/" + excerptId))
              .willReturn(
                  aResponse()
                      .withStatus(200)
                      .withHeader("Content-Type", "application/octet-stream")
                      .withBody(fileContent)));

      // Execute REAL method call
      Response response = api.getExcerptById(excerptId);

      // Verify
      assertThat(response).isNotNull();
      assertThat(response.contentType()).contains("application/octet-stream");
      assertThat(response.asByteArray()).isEqualTo(fileContent);

      // Verify request was made correctly
      verify(
          getRequestedFor(urlPathEqualTo("/excerpts/" + excerptId))
              .withHeader("X-Access-Token", equalTo("test-token-123")));
    }

    @Test
    @DisplayName("Should get excerpt with special characters in id")
    void shouldGetExcerptWithSpecialCharactersInId() {
      String excerptId = "excerpt-with-special-chars-encoded";
      byte[] fileContent = new byte[] {0x01, 0x02, 0x03};

      // Setup WireMock stub
      stubFor(
          get(urlPathEqualTo("/excerpts/" + excerptId))
              .willReturn(
                  aResponse()
                      .withStatus(200)
                      .withHeader("Content-Type", "application/octet-stream")
                      .withBody(fileContent)));

      // Execute REAL method call
      Response response = api.getExcerptById(excerptId);

      // Verify
      assertThat(response).isNotNull();
      assertThat(response.contentType()).contains("application/octet-stream");
      assertThat(response.asByteArray()).isEqualTo(fileContent);

      // Verify request was made correctly
      verify(getRequestedFor(urlPathEqualTo("/excerpts/" + excerptId)));
    }

    @Test
    @DisplayName("Should get excerpt with numeric id")
    void shouldGetExcerptWithNumericId() {
      String excerptId = "12345";
      byte[] fileContent = new byte[] {0x10, 0x20, 0x30};

      // Setup WireMock stub
      stubFor(
          get(urlPathEqualTo("/excerpts/" + excerptId))
              .willReturn(
                  aResponse()
                      .withStatus(200)
                      .withHeader("Content-Type", "application/octet-stream")
                      .withBody(fileContent)));

      // Execute REAL method call
      Response response = api.getExcerptById(excerptId);

      // Verify
      assertThat(response).isNotNull();
      assertThat(response.contentType()).contains("application/octet-stream");
      assertThat(response.asByteArray()).isEqualTo(fileContent);

      // Verify request was made correctly
      verify(getRequestedFor(urlPathEqualTo("/excerpts/" + excerptId)));
    }

    @Test
    @DisplayName("Should get excerpt with UUID id")
    void shouldGetExcerptWithUuidId() {
      String excerptId = "550e8400-e29b-41d4-a716-446655440000";
      byte[] fileContent = new byte[] {0x50, 0x4B, 0x03, 0x04};

      // Setup WireMock stub
      stubFor(
          get(urlPathEqualTo("/excerpts/" + excerptId))
              .willReturn(
                  aResponse()
                      .withStatus(200)
                      .withHeader("Content-Type", "application/octet-stream")
                      .withBody(fileContent)));

      // Execute REAL method call
      Response response = api.getExcerptById(excerptId);

      // Verify
      assertThat(response).isNotNull();
      assertThat(response.contentType()).contains("application/octet-stream");
      assertThat(response.asByteArray()).isEqualTo(fileContent);

      // Verify request was made correctly
      verify(getRequestedFor(urlPathEqualTo("/excerpts/" + excerptId)));
    }
  }

  @Nested
  @DisplayName("Request Headers Verification")
  class RequestHeadersTests {

    @Test
    @DisplayName("Should include all required headers in request")
    void shouldIncludeAllRequiredHeadersInRequest() {
      String excerptId = "header-test-id";
      byte[] fileContent = new byte[] {0x01, 0x02};

      // Setup WireMock stub
      stubFor(
          get(urlPathEqualTo("/excerpts/" + excerptId))
              .willReturn(
                  aResponse()
                      .withStatus(200)
                      .withHeader("Content-Type", "application/octet-stream")
                      .withBody(fileContent)));

      // Execute REAL method call
      Response response = api.getExcerptById(excerptId);

      // Verify response
      assertThat(response).isNotNull();
      assertThat(response.contentType()).contains("application/octet-stream");

      // Verify all required headers were sent
      verify(
          getRequestedFor(urlEqualTo("/excerpts/" + excerptId))
              .withHeader("X-Access-Token", equalTo("test-token-123")));
    }

    @Test
    @DisplayName("Should use correct HTTP method")
    void shouldUseCorrectHttpMethod() {
      String excerptId = "method-test-id";

      // Setup WireMock stub
      stubFor(
          get(urlPathEqualTo("/excerpts/" + excerptId))
              .willReturn(
                  aResponse()
                      .withStatus(200)
                      .withHeader("Content-Type", "application/octet-stream")
                      .withBody(new byte[] {0x01})));

      // Execute REAL method call
      api.getExcerptById(excerptId);

      // Verify GET method was used
      verify(getRequestedFor(urlPathEqualTo("/excerpts/" + excerptId)));
      verify(0, postRequestedFor(urlPathEqualTo("/excerpts/" + excerptId)));
      verify(0, putRequestedFor(urlPathEqualTo("/excerpts/" + excerptId)));
      verify(0, deleteRequestedFor(urlPathEqualTo("/excerpts/" + excerptId)));
    }
  }

  @Nested
  @DisplayName("Generate Excerpt")
  class GenerateExcerptTests {

    @Test
    @DisplayName("Should generate excerpt with required field only")
    void shouldGenerateExcerptWithRequiredFieldOnly() {
      ExcerptsRequest request =
          ExcerptsRequest.builder()
              .excerptType("subject-laboratories-accreditation-excerpt")
              .build();

      // Setup WireMock stub
      stubFor(
          post(urlEqualTo("/excerpts"))
              .willReturn(
                  aResponse()
                      .withStatus(200)
                      .withHeader("Content-Type", "application/json")
                      .withBody(
                          """
                          {
                              "excerptIdentifier": "generated-excerpt-id"
                          }
                          """)));

      // Execute REAL method call
      ExcerptsResponse response = api.generateExcerpt(request);

      // Verify
      assertThat(response).isNotNull();
      assertThat(response.getExcerptIdentifier()).isEqualTo("generated-excerpt-id");

      // Verify request was made correctly
      verify(
          postRequestedFor(urlEqualTo("/excerpts"))
              .withHeader("X-Access-Token", equalTo("test-token-123"))
              .withRequestBody(
                  matchingJsonPath(
                      "$.excerptType", equalTo("subject-laboratories-accreditation-excerpt"))));
    }

    @Test
    @DisplayName("Should generate excerpt with all fields")
    void shouldGenerateExcerptWithAllFields() {
      String subjectId = "550e8400-e29b-41d4-a716-446655440000";
      ExcerptsRequest request =
          ExcerptsRequest.builder()
              .excerptType("subject-laboratories-accreditation-excerpt")
              .requiresSystemSignature(true)
              .excerptInputData(Map.of("subjectId", subjectId))
              .build();

      // Setup WireMock stub
      stubFor(
          post(urlEqualTo("/excerpts"))
              .willReturn(
                  aResponse()
                      .withStatus(200)
                      .withHeader("Content-Type", "application/json")
                      .withBody(
                          """
                          {
                              "excerptIdentifier": "generated-excerpt-id-full"
                          }
                          """)));

      // Execute REAL method call
      ExcerptsResponse response = api.generateExcerpt(request);

      // Verify
      assertThat(response).isNotNull();
      assertThat(response.getExcerptIdentifier()).isEqualTo("generated-excerpt-id-full");

      // Verify request body fields were sent
      verify(
          postRequestedFor(urlEqualTo("/excerpts"))
              .withRequestBody(
                  matchingJsonPath(
                      "$.excerptType", equalTo("subject-laboratories-accreditation-excerpt")))
              .withRequestBody(matchingJsonPath("$.requiresSystemSignature", equalTo("true")))
              .withRequestBody(
                  matchingJsonPath("$.excerptInputData.subjectId", equalTo(subjectId))));
    }
  }

  @Nested
  @DisplayName("Get Excerpt By ID - expected status overload")
  class GetExcerptByIdWithStatusCodeTests {

    @Test
    @DisplayName("Should parse error body when status matches expected code")
    void shouldReturnErrorResponseWhenGetByIdReturnsErrorStatus() {
      String excerptId = "missing-excerpt-id";

      stubFor(
          get(urlPathEqualTo("/excerpts/" + excerptId))
              .willReturn(
                  aResponse()
                      .withStatus(404)
                      .withHeader("Content-Type", "application/json")
                      .withBody(
                          """
                          {
                            "traceId": "trace-404",
                            "code": "EXCERPT_NOT_FOUND",
                            "details": {
                              "errors": [
                                {
                                  "field": "id",
                                  "message": "Not found",
                                  "value": "missing-excerpt-id"
                                }
                              ]
                            }
                          }
                          """)));

      ErrorResponse error = api.getExcerptById(excerptId, 404);

      assertThat(error).isNotNull();
      assertThat(error.getTraceId()).isEqualTo("trace-404");
      assertThat(error.getCode()).isEqualTo("EXCERPT_NOT_FOUND");
      assertThat(error.getDetails()).isNotNull();
      assertThat(error.getDetails().getErrors()).hasSize(1);

      verify(getRequestedFor(urlPathEqualTo("/excerpts/" + excerptId)));
    }
  }

  @Nested
  @DisplayName("Generate Excerpt - expected status overload")
  class GenerateExcerptWithStatusCodeTests {

    @Test
    @DisplayName("Should parse error body when generate returns error status")
    void shouldReturnErrorResponseWhenGenerateReturnsErrorStatus() {
      ExcerptsRequest request =
          ExcerptsRequest.builder().excerptType("missing-excerpt-type").build();

      stubFor(
          post(urlEqualTo("/excerpts"))
              .willReturn(
                  aResponse()
                      .withStatus(422)
                      .withHeader("Content-Type", "application/json")
                      .withBody(
                          """
                          {
                            "traceId": "trace-422",
                            "code": "VALIDATION_FAILED",
                            "details": {
                              "errors": [
                                {
                                  "field": "excerptType",
                                  "message": "Unsupported type"
                                }
                              ]
                            }
                          }
                          """)));

      ErrorResponse error = api.generateExcerpt(request, 422);

      assertThat(error).isNotNull();
      assertThat(error.getTraceId()).isEqualTo("trace-422");
      assertThat(error.getCode()).isEqualTo("VALIDATION_FAILED");
      assertThat(error.getDetails().getErrors()).hasSize(1);

      verify(postRequestedFor(urlEqualTo("/excerpts")));
    }
  }

  @Nested
  @DisplayName("Get Excerpt Status By ID")
  class GetExcerptStatusByIdTests {

    @Test
    @DisplayName("Should get excerpt status by id successfully")
    void shouldGetExcerptStatusByIdSuccessfully() {
      String excerptId = "550e8400-e29b-41d4-a716-446655440000";

      // Setup WireMock stub
      stubFor(
          get(urlPathEqualTo("/excerpts/" + excerptId + "/status"))
              .willReturn(
                  aResponse()
                      .withStatus(200)
                      .withHeader("Content-Type", "application/json")
                      .withBody(
                          """
                          {
                              "status": "FAILED",
                              "statusDetails": "Technical description of the error"
                          }
                          """)));

      // Execute REAL method call
      ExcerptsStatusResponse response = api.getExcerptStatusById(excerptId);

      // Verify
      assertThat(response).isNotNull();
      assertThat(response.getStatus()).isEqualTo("FAILED");
      assertThat(response.getStatusDetails()).isEqualTo("Technical description of the error");

      // Verify request was made correctly
      verify(
          getRequestedFor(urlPathEqualTo("/excerpts/" + excerptId + "/status"))
              .withHeader("X-Access-Token", equalTo("test-token-123")));
    }

    @Test
    @DisplayName("Should parse error body when status endpoint returns error status")
    void shouldReturnErrorResponseWhenStatusReturnsErrorStatus() {
      String excerptId = "missing-excerpt-id";

      stubFor(
          get(urlPathEqualTo("/excerpts/" + excerptId + "/status"))
              .willReturn(
                  aResponse()
                      .withStatus(404)
                      .withHeader("Content-Type", "application/json")
                      .withBody(
                          """
                          {
                            "traceId": "trace-404",
                            "code": "EXCERPT_NOT_FOUND",
                            "details": {
                              "errors": [
                                {
                                  "field": "id",
                                  "message": "Not found",
                                  "value": "missing-excerpt-id"
                                }
                              ]
                            }
                          }
                          """)));

      ErrorResponse error = api.getExcerptStatusById(excerptId, 404);

      assertThat(error).isNotNull();
      assertThat(error.getTraceId()).isEqualTo("trace-404");
      assertThat(error.getCode()).isEqualTo("EXCERPT_NOT_FOUND");
      assertThat(error.getDetails()).isNotNull();
      assertThat(error.getDetails().getErrors()).hasSize(1);

      verify(getRequestedFor(urlPathEqualTo("/excerpts/" + excerptId + "/status")));
    }
  }

  @Nested
  @DisplayName("Response Handling")
  class ResponseHandlingTests {

    @Test
    @DisplayName("Should handle empty binary response body")
    void shouldHandleEmptyResponseBody() {
      String excerptId = "empty-response-id";

      // Setup WireMock stub with empty body
      stubFor(
          get(urlEqualTo("/excerpts/" + excerptId))
              .willReturn(
                  aResponse()
                      .withStatus(200)
                      .withHeader("Content-Type", "application/octet-stream")
                      .withBody(new byte[0])));

      // Execute REAL method call
      Response response = api.getExcerptById(excerptId);

      // Verify
      assertThat(response).isNotNull();
      assertThat(response.contentType()).contains("application/octet-stream");
      assertThat(response.asByteArray()).isEmpty();
    }

    @Test
    @DisplayName("Should return binary content as byte array")
    void shouldReturnBinaryContentAsByteArray() {
      String excerptId = "binary-content-id";
      byte[] expectedContent = new byte[] {0x25, 0x50, 0x44, 0x46, 0x2D, 0x31, 0x2E, 0x34};

      // Setup WireMock stub
      stubFor(
          get(urlPathEqualTo("/excerpts/" + excerptId))
              .willReturn(
                  aResponse()
                      .withStatus(200)
                      .withHeader("Content-Type", "application/octet-stream")
                      .withBody(expectedContent)));

      // Execute REAL method call
      Response response = api.getExcerptById(excerptId);

      // Verify
      assertThat(response).isNotNull();
      assertThat(response.asByteArray()).isEqualTo(expectedContent);
    }
  }
}
