package platform.qa.api;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.github.tomakehurst.wiremock.WireMockServer;
import io.restassured.RestAssured;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.*;
import platform.qa.entities.ExternalTask;
import platform.qa.entities.Service;
import platform.qa.entities.User;

class ExternalTaskApiTest {

  private WireMockServer wireMock;
  private ExternalTaskApi api;

  @BeforeEach
  void setup() {
    wireMock = new WireMockServer(0);
    wireMock.start();
    configureFor("localhost", wireMock.port());

    User user = new User("user", "pwd");
    user.setToken("TEST_TOKEN");
    Service service = new Service("http://localhost:" + wireMock.port(), user);

    api = new ExternalTaskApi(service);

    RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
  }

  @AfterEach
  void tearDown() {
    wireMock.stop();
  }

  @Test
  void testGetExternalTasks_success() {
    stubFor(
        get(urlEqualTo("/api/external-task"))
            .willReturn(okJson("[{\"id\":\"ET1\"},{\"id\":\"ET2\"}]")));

    List<ExternalTask> tasks = api.getExternalTasks();

    assertThat(tasks).hasSize(2);
  }

  @Test
  void testGetExternalTaskById_success() {
    stubFor(
        get(urlEqualTo("/api/external-task/ET1"))
            .willReturn(okJson("{\"id\":\"ET1\",\"topicName\":\"myTopic\"}")));

    ExternalTask task = api.getExternalTaskById("ET1");

    assertThat(task.getId()).isEqualTo("ET1");
    assertThat(task.getTopicName()).isEqualTo("myTopic");
  }

  @Test
  void testGetExternalTaskCount_success() {
    stubFor(get(urlEqualTo("/api/external-task/count")).willReturn(okJson("{\"count\":7}")));

    int count = api.getExternalTaskCount();

    assertThat(count).isEqualTo(7);
  }

  @Test
  void testGetExternalTasksByProcessInstanceId_success() {
    stubFor(
        get(urlPathEqualTo("/api/external-task"))
            .withQueryParam("processInstanceId", equalTo("PI1"))
            .willReturn(okJson("[{\"id\":\"ET3\",\"processInstanceId\":\"PI1\"}]")));

    List<ExternalTask> tasks = api.getExternalTasksByProcessInstanceId("PI1");

    assertThat(tasks).hasSize(1);
    assertThat(tasks.get(0).getProcessInstanceId()).isEqualTo("PI1");
  }

  @Test
  void testGetExternalTasksByTopicName_success() {
    stubFor(
        get(urlPathEqualTo("/api/external-task"))
            .withQueryParam("topicName", equalTo("myTopic"))
            .willReturn(okJson("[{\"id\":\"ET4\",\"topicName\":\"myTopic\"}]")));

    List<ExternalTask> tasks = api.getExternalTasksByTopicName("myTopic");

    assertThat(tasks).hasSize(1);
    assertThat(tasks.get(0).getTopicName()).isEqualTo("myTopic");
  }

  @Test
  void testSetRetries_success() {
    stubFor(put(urlEqualTo("/api/external-task/ET1/retries")).willReturn(noContent()));

    api.setRetries("ET1", 5);

    verify(
        putRequestedFor(urlEqualTo("/api/external-task/ET1/retries"))
            .withRequestBody(containing("\"retries\":5")));
  }

  @Test
  void testFetchAndLock_success() {
    stubFor(
        post(urlEqualTo("/api/external-task/fetchAndLock"))
            .willReturn(
                okJson("[{\"id\":\"ET5\",\"topicName\":\"myTopic\",\"workerId\":\"w1\"}]")));

    List<ExternalTask> tasks = api.fetchAndLock("myTopic", "w1", 60000L, 1);

    assertThat(tasks).hasSize(1);
    assertThat(tasks.get(0).getWorkerId()).isEqualTo("w1");
    verify(
        postRequestedFor(urlEqualTo("/api/external-task/fetchAndLock"))
            .withRequestBody(containing("\"topicName\":\"myTopic\""))
            .withRequestBody(containing("\"workerId\":\"w1\"")));
  }

  @Test
  void testLock_success() {
    stubFor(post(urlEqualTo("/api/external-task/ET1/lock")).willReturn(noContent()));

    api.lock("ET1", "w1", 60000L);

    verify(
        postRequestedFor(urlEqualTo("/api/external-task/ET1/lock"))
            .withRequestBody(containing("\"workerId\":\"w1\""))
            .withRequestBody(containing("\"lockDuration\":60000")));
  }

  @Test
  void testComplete_success() {
    stubFor(post(urlEqualTo("/api/external-task/ET1/complete")).willReturn(noContent()));

    api.complete("ET1", "w1", Map.of("myVar", "someValue"));

    verify(
        postRequestedFor(urlEqualTo("/api/external-task/ET1/complete"))
            .withRequestBody(containing("\"workerId\":\"w1\""))
            .withRequestBody(containing("\"myVar\":{\"value\":\"someValue\"}")));
  }

  @Test
  void testHandleFailure_success() {
    stubFor(post(urlEqualTo("/api/external-task/ET1/failure")).willReturn(noContent()));

    api.handleFailure("ET1", "w1", "boom", 0, 60000L);

    verify(
        postRequestedFor(urlEqualTo("/api/external-task/ET1/failure"))
            .withRequestBody(containing("\"retries\":0"))
            .withRequestBody(containing("\"errorMessage\":\"boom\"")));
  }

  @Test
  void testHandleBpmnError_success() {
    stubFor(post(urlEqualTo("/api/external-task/ET1/bpmnError")).willReturn(noContent()));

    api.handleBpmnError("ET1", "w1", "EXTERNAL_TASK_ERROR", "boom");

    verify(
        postRequestedFor(urlEqualTo("/api/external-task/ET1/bpmnError"))
            .withRequestBody(containing("\"errorCode\":\"EXTERNAL_TASK_ERROR\"")));
  }

  @Test
  void testUnlock_success() {
    stubFor(post(urlEqualTo("/api/external-task/ET1/unlock")).willReturn(noContent()));

    api.unlock("ET1");

    verify(postRequestedFor(urlEqualTo("/api/external-task/ET1/unlock")));
  }
}
