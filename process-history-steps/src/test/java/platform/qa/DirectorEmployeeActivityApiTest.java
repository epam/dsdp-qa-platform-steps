package platform.qa;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.github.tomakehurst.wiremock.WireMockServer;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import platform.qa.entities.HistoryProcessResponse;
import platform.qa.entities.RuntimeProcessResponse;
import platform.qa.entities.Service;
import platform.qa.entities.User;

class DirectorEmployeeActivityApiTest {

  private static final String RUNTIME_URL =
      "/user-process-management/api/delegations/DEL-1/runtime-instances";
  private static final String HISTORY_URL =
      "/user-process-management/api/delegations/DEL-1/history-instances";

  private WireMockServer wireMock;
  private DirectorEmployeeActivityApi api;

  @BeforeEach
  void setup() {
    wireMock = new WireMockServer(0);
    wireMock.start();
    configureFor("localhost", wireMock.port());

    User user = new User("user", "pwd");
    user.setToken("TEST_TOKEN");
    Service service = new Service("http://localhost:" + wireMock.port() + "/", user);

    api = new DirectorEmployeeActivityApi(service);

    RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
  }

  @AfterEach
  void tearDown() {
    wireMock.stop();
  }

  @Test
  void testGetRuntimeInstances_success() {
    stubFor(
        get(urlEqualTo(RUNTIME_URL))
            .willReturn(
                okJson(
                    """
                    [
                      {
                        "processInstanceId":"PI1",
                        "superProcessInstanceId":"SPI1",
                        "processDefinitionId":"PD1",
                        "processDefinitionKey":"key1",
                        "processDefinitionName":"Name 1",
                        "businessKey":"BK1",
                        "startTime":"2024-01-01T10:00:00",
                        "startUserId":"u1",
                        "status":{"code":"ACTIVE","title":"Active"}
                      },
                      {"processInstanceId":"PI2"}
                    ]
                    """)));

    List<RuntimeProcessResponse> result = api.getRuntimeInstances("DEL-1");

    assertThat(result).hasSize(2);
    RuntimeProcessResponse first = result.get(0);
    assertThat(first.getProcessInstanceId()).isEqualTo("PI1");
    assertThat(first.getSuperProcessInstanceId()).isEqualTo("SPI1");
    assertThat(first.getProcessDefinitionId()).isEqualTo("PD1");
    assertThat(first.getProcessDefinitionKey()).isEqualTo("key1");
    assertThat(first.getProcessDefinitionName()).isEqualTo("Name 1");
    assertThat(first.getBusinessKey()).isEqualTo("BK1");
    assertThat(first.getStartTime()).isEqualTo("2024-01-01T10:00:00");
    assertThat(first.getStartUserId()).isEqualTo("u1");
    assertThat(first.getStatus().getCode()).isEqualTo("ACTIVE");
    assertThat(first.getStatus().getTitle()).isEqualTo("Active");
    assertThat(result.get(1).getStatus()).isNull();
  }

  @Test
  void testGetRuntimeInstances_sendsAccessTokenHeader() {
    stubFor(get(urlEqualTo(RUNTIME_URL)).willReturn(okJson("[]")));

    api.getRuntimeInstances("DEL-1");

    verify(
        getRequestedFor(urlEqualTo(RUNTIME_URL))
            .withHeader("X-Access-Token", equalTo("TEST_TOKEN")));
  }

  @Test
  void testGetRuntimeInstances_emptyList() {
    stubFor(get(urlEqualTo(RUNTIME_URL)).willReturn(okJson("[]")));

    assertThat(api.getRuntimeInstances("DEL-1")).isEmpty();
  }

  @Test
  void testGetRuntimeInstances_unexpectedStatus_throws() {
    stubFor(get(urlEqualTo(RUNTIME_URL)).willReturn(serverError()));

    assertThatThrownBy(() -> api.getRuntimeInstances("DEL-1")).isInstanceOf(AssertionError.class);
  }

  @Test
  void testGetRuntimeInstances_withStatusCode_returnsResponse() {
    stubFor(get(urlEqualTo(RUNTIME_URL)).willReturn(notFound()));

    Response response = api.getRuntimeInstances("DEL-1", 404);

    assertThat(response.getStatusCode()).isEqualTo(404);
  }

  @Test
  void testGetRuntimeInstances_withQueryParams() {
    stubFor(
        get(urlPathEqualTo(RUNTIME_URL))
            .withQueryParam("page", equalTo("2"))
            .withQueryParam("size", equalTo("10"))
            .willReturn(okJson("[]")));

    Response response = api.getRuntimeInstances("DEL-1", Map.of("page", 2, "size", 10), 200);

    assertThat(response.getStatusCode()).isEqualTo(200);
  }

  @Test
  void testGetHistoryInstances_success() {
    stubFor(
        get(urlEqualTo(HISTORY_URL))
            .willReturn(
                okJson(
                    """
                    [
                      {
                        "processInstanceId":"PI1",
                        "superProcessInstanceId":"SPI1",
                        "processDefinitionId":"PD1",
                        "processDefinitionKey":"key1",
                        "processDefinitionName":"Name 1",
                        "businessKey":"BK1",
                        "startTime":"2024-01-01T10:00:00",
                        "endTime":"2024-01-02T10:00:00",
                        "startUserId":"u1",
                        "excerptId":"EX1",
                        "status":{"code":"COMPLETED","title":"Completed"}
                      }
                    ]
                    """)));

    List<HistoryProcessResponse> result = api.getHistoryInstances("DEL-1");

    assertThat(result).hasSize(1);
    HistoryProcessResponse item = result.get(0);
    assertThat(item.getProcessInstanceId()).isEqualTo("PI1");
    assertThat(item.getSuperProcessInstanceId()).isEqualTo("SPI1");
    assertThat(item.getProcessDefinitionId()).isEqualTo("PD1");
    assertThat(item.getProcessDefinitionKey()).isEqualTo("key1");
    assertThat(item.getProcessDefinitionName()).isEqualTo("Name 1");
    assertThat(item.getBusinessKey()).isEqualTo("BK1");
    assertThat(item.getStartTime()).isEqualTo("2024-01-01T10:00:00");
    assertThat(item.getEndTime()).isEqualTo("2024-01-02T10:00:00");
    assertThat(item.getStartUserId()).isEqualTo("u1");
    assertThat(item.getExcerptId()).isEqualTo("EX1");
    assertThat(item.getStatus().getCode()).isEqualTo("COMPLETED");
  }

  @Test
  void testGetHistoryInstances_sendsAccessTokenHeader() {
    stubFor(get(urlEqualTo(HISTORY_URL)).willReturn(okJson("[]")));

    api.getHistoryInstances("DEL-1");

    verify(
        getRequestedFor(urlEqualTo(HISTORY_URL))
            .withHeader("X-Access-Token", equalTo("TEST_TOKEN")));
  }

  @Test
  void testGetHistoryInstances_unexpectedStatus_throws() {
    stubFor(get(urlEqualTo(HISTORY_URL)).willReturn(serverError()));

    assertThatThrownBy(() -> api.getHistoryInstances("DEL-1")).isInstanceOf(AssertionError.class);
  }

  @Test
  void testGetHistoryInstances_withStatusCode_returnsResponse() {
    stubFor(get(urlEqualTo(HISTORY_URL)).willReturn(forbidden()));

    assertThat(api.getHistoryInstances("DEL-1", 403).getStatusCode()).isEqualTo(403);
  }

  @Test
  void testGetHistoryInstances_withQueryParams() {
    stubFor(
        get(urlPathEqualTo(HISTORY_URL))
            .withQueryParam("status", equalTo("COMPLETED"))
            .willReturn(okJson("[]")));

    Response response = api.getHistoryInstances("DEL-1", Map.of("status", "COMPLETED"), 200);

    assertThat(response.getStatusCode()).isEqualTo(200);
  }

  @Test
  void testGetRuntimeInstances_listWithQueryParams() {
    stubFor(
        get(urlPathEqualTo(RUNTIME_URL))
            .withQueryParam("page", equalTo("1"))
            .willReturn(okJson("[{\"processInstanceId\":\"PI9\"}]")));

    List<RuntimeProcessResponse> result = api.getRuntimeInstances("DEL-1", Map.of("page", 1));

    assertThat(result).hasSize(1);
    assertThat(result.get(0).getProcessInstanceId()).isEqualTo("PI9");
  }

  @Test
  void testGetHistoryInstances_listWithQueryParams() {
    stubFor(
        get(urlPathEqualTo(HISTORY_URL))
            .withQueryParam("status", equalTo("COMPLETED"))
            .willReturn(okJson("[{\"processInstanceId\":\"PI8\",\"excerptId\":\"EX8\"}]")));

    List<HistoryProcessResponse> result =
        api.getHistoryInstances("DEL-1", Map.of("status", "COMPLETED"));

    assertThat(result).hasSize(1);
    assertThat(result.get(0).getProcessInstanceId()).isEqualTo("PI8");
    assertThat(result.get(0).getExcerptId()).isEqualTo("EX8");
  }

  @Test
  void testGetHistoryInstances_emptyList() {
    stubFor(get(urlEqualTo(HISTORY_URL)).willReturn(okJson("[]")));

    assertThat(api.getHistoryInstances("DEL-1")).isEmpty();
  }

  @Test
  void testUrlConstructor_usesBasePathAndNoAccessToken() {
    stubFor(get(urlEqualTo(RUNTIME_URL)).willReturn(okJson("[]")));
    DirectorEmployeeActivityApi urlApi =
        new DirectorEmployeeActivityApi("http://localhost:" + wireMock.port() + "/");

    assertThat(urlApi.getRuntimeInstances("DEL-1")).isEmpty();

    verify(getRequestedFor(urlEqualTo(RUNTIME_URL)).withoutHeader("X-Access-Token"));
  }

  @Test
  void testGetRuntimeInstances_malformedBody_throws() {
    stubFor(get(urlEqualTo(RUNTIME_URL)).willReturn(okJson("{\"not\":\"an array\"}")));

    assertThatThrownBy(() -> api.getRuntimeInstances("DEL-1")).isInstanceOf(RuntimeException.class);
  }
}
