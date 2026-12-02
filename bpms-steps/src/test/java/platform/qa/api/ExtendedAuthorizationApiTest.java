package platform.qa.api;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.github.tomakehurst.wiremock.WireMockServer;
import io.restassured.RestAssured;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.*;
import platform.qa.entities.Service;
import platform.qa.entities.User;

class ExtendedAuthorizationApiTest {

  private WireMockServer wireMock;
  private ExtendedAuthorizationApi api;

  @BeforeEach
  void setup() {
    wireMock = new WireMockServer(0);
    wireMock.start();
    configureFor("localhost", wireMock.port());

    User user = new User("user", "pwd");
    user.setToken("TEST_TOKEN");
    Service service = new Service("http://localhost:" + wireMock.port(), user);

    api = new ExtendedAuthorizationApi(service);

    RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
  }

  @AfterEach
  void tearDown() {
    wireMock.stop();
  }

  @Test
  void testCreateProcessInstanceAuthorizations_success() {
    stubFor(
        post(urlEqualTo("/api/extended/authorizations/process-instance/create"))
            .willReturn(okJson("{\"count\":2}")));

    int count = api.createProcessInstanceAuthorizations(List.of("group1", "group2"));

    assertThat(count).isEqualTo(2);
    verify(
        postRequestedFor(urlEqualTo("/api/extended/authorizations/process-instance/create"))
            .withRequestBody(containing("group1"))
            .withRequestBody(containing("group2")));
  }

  @Test
  void testCreateProcessDefinitionAuthorizations_success() {
    stubFor(
        post(urlEqualTo("/api/extended/authorizations/process-definition/create"))
            .willReturn(okJson("{\"count\":1}")));

    int count = api.createProcessDefinitionAuthorizations(Map.of("group1", "processDefinitionId1"));

    assertThat(count).isEqualTo(1);
    verify(
        postRequestedFor(urlEqualTo("/api/extended/authorizations/process-definition/create"))
            .withRequestBody(containing("\"groupId\":\"group1\""))
            .withRequestBody(containing("\"processDefinitionId\":\"processDefinitionId1\"")));
  }

  @Test
  void testDeleteAllAuthorizations_success() {
    stubFor(
        delete(urlEqualTo("/api/extended/authorizations/delete"))
            .willReturn(okJson("{\"count\":5}")));

    int count = api.deleteAllAuthorizations();

    assertThat(count).isEqualTo(5);
    verify(deleteRequestedFor(urlEqualTo("/api/extended/authorizations/delete")));
  }

  @Test
  void testDeleteProcessDefinitionAuthorizations_success() {
    stubFor(
        delete(urlPathEqualTo("/api/extended/authorizations/process-definition/delete"))
            .willReturn(okJson("{\"count\":1}")));

    int count = api.deleteProcessDefinitionAuthorizations(Set.of("pd1"));

    assertThat(count).isEqualTo(1);
    verify(
        deleteRequestedFor(urlPathEqualTo("/api/extended/authorizations/process-definition/delete"))
            .withQueryParam("processDefinitionIds", equalTo("pd1")));
  }
}
