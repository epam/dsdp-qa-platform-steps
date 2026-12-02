package platform.qa.api;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.github.tomakehurst.wiremock.WireMockServer;
import io.restassured.RestAssured;
import java.util.List;
import org.junit.jupiter.api.*;
import platform.qa.entities.Incident;
import platform.qa.entities.Service;
import platform.qa.entities.User;

class IncidentApiTest {

  private WireMockServer wireMock;
  private IncidentApi api;

  @BeforeEach
  void setup() {
    wireMock = new WireMockServer(0);
    wireMock.start();

    configureFor("localhost", wireMock.port());

    User user = new User("user", "pwd");
    user.setToken("TEST_TOKEN");

    Service service = new Service("http://localhost:" + wireMock.port(), user);

    api = new IncidentApi(service);

    RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
  }

  @AfterEach
  void tearDown() {
    wireMock.stop();
  }

  @Test
  void testGetAllIncidents_success() {
    stubFor(
        get(urlPathEqualTo("/api/incident/"))
            .withQueryParam("firstResult", equalTo("0"))
            .withQueryParam("maxResults", equalTo("100"))
            .willReturn(
                okJson(
                    """
                                        [
                                          {
                                            "id":"INC1",
                                            "incidentType":"failedJob",
                                            "configuration":"JOB1"
                                          }
                                        ]
                                        """)));

    List<Incident> incidents = api.getAllIncidents();

    assertThat(incidents).hasSize(1);
    assertThat(incidents.get(0).getId()).isEqualTo("INC1");
  }

  @Test
  void testGetIncidentsByProcessInstanceId_success() {
    stubFor(
        get(urlPathEqualTo("/api/incident/"))
            .withQueryParam("processInstanceId", equalTo("PI1"))
            .willReturn(
                okJson(
                    """
                    [
                      {
                        "id":"INC2",
                        "incidentType":"failedExternalTask",
                        "processInstanceId":"PI1"
                      }
                    ]
                    """)));

    List<Incident> incidents = api.getIncidentsByProcessInstanceId("PI1");

    assertThat(incidents).hasSize(1);
    assertThat(incidents.get(0).getProcessInstanceId()).isEqualTo("PI1");
  }

  @Test
  void testGetIncidentCount_success() {
    stubFor(
        get(urlEqualTo("/api/incident/count/"))
            .willReturn(
                okJson(
                    """
                                        {
                                          "count": 5
                                        }
                                        """)));

    int count = api.getIncidentCount();

    assertThat(count).isEqualTo(5);
  }

  @Test
  void testDeleteFailedJob_success() {
    stubFor(delete(urlEqualTo("/api/job/JOB1")).willReturn(noContent()));

    api.deleteFailedJob("JOB1");

    verify(deleteRequestedFor(urlEqualTo("/api/job/JOB1")));
  }

  @Test
  void testSetJobRetries_success() {
    stubFor(put(urlEqualTo("/api/job/JOB1/retries")).willReturn(noContent()));

    api.setJobRetries("JOB1", 3);

    verify(
        putRequestedFor(urlEqualTo("/api/job/JOB1/retries"))
            .withRequestBody(containing("\"retries\":3")));
  }

  @Test
  void testSetExternalTaskRetries_success() {
    stubFor(put(urlEqualTo("/api/external-task/EXT1/retries")).willReturn(noContent()));

    api.setExternalTaskRetries("EXT1", 0);

    verify(
        putRequestedFor(urlEqualTo("/api/external-task/EXT1/retries"))
            .withRequestBody(containing("\"retries\":0")));
  }

  @Test
  void testClearIncident_failedJob() {
    stubFor(delete(urlEqualTo("/api/job/JOB1")).willReturn(noContent()));

    Incident incident = new Incident();
    incident.setIncidentType("failedJob");
    incident.setConfiguration("JOB1");

    api.clearIncident(incident);

    verify(deleteRequestedFor(urlEqualTo("/api/job/JOB1")));
  }

  @Test
  void testClearIncident_failedExternalTask() {
    stubFor(put(urlEqualTo("/api/external-task/EXT1/retries")).willReturn(noContent()));

    Incident incident = new Incident();
    incident.setIncidentType("failedExternalTask");
    incident.setConfiguration("EXT1");

    api.clearIncident(incident);

    verify(
        putRequestedFor(urlEqualTo("/api/external-task/EXT1/retries"))
            .withRequestBody(containing("\"retries\":1")));
  }

  @Test
  void testClearIncident_resolveIncident() {
    stubFor(post(urlEqualTo("/api/incident/INC1/resolve")).willReturn(ok()));

    Incident incident = new Incident();
    incident.setId("INC1");
    incident.setIncidentType("unknown");

    api.clearIncident(incident);

    verify(postRequestedFor(urlEqualTo("/api/incident/INC1/resolve")));
  }

  @Test
  void testDeleteFailedJob_throwsException_whenRequestFails() {
    stubFor(delete(urlEqualTo("/api/job/BAD_JOB")).willReturn(serverError().withBody("boom")));

    assertThatThrownBy(() -> api.deleteFailedJob("BAD_JOB"))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("Delete job BAD_JOB failed");
  }
}
