package platform.qa.bpsettings;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import platform.qa.bpsettings.pojo.DelegationDto;
import platform.qa.bpsettings.pojo.EmployeeIdentity;
import platform.qa.bpsettings.pojo.ServiceDto;
import platform.qa.bpsettings.pojo.request.UpdateServiceRequest;
import platform.qa.bpsettings.pojo.response.DelegationsPageResponse;
import platform.qa.bpsettings.pojo.response.EmployeeLookupResponse;

abstract class BpSettingsBaseApiContract extends BpSettingsApiTestBase {

  private static final String DELEGATION_JSON =
      """
      {"id":"D1","employeePin":"1234567890","employeeFullName":"John Doe",
       "documentNumber":"AB123456","version":3,
       "services":[{"serviceId":"S1","serviceName":"Service 1","enabled":true}]}
      """;

  private String path(String suffix) {
    return basePath() + suffix;
  }

  @Test
  void getDelegations_returnsPage() {
    stubFor(
        get(urlPathEqualTo(path("/delegations")))
            .willReturn(
                okJson(
                    """
                    {"content":[%s],"totalElements":1,"totalPages":1,"number":0,"size":20,
                     "numberOfElements":1,"first":true,"last":true,"empty":false,"hasContent":true}
                    """
                        .formatted(DELEGATION_JSON))));

    DelegationsPageResponse page = api.getDelegations();

    assertThat(page.getTotalElements()).isEqualTo(1);
    assertThat(page.isFirst()).isTrue();
    assertThat(page.getContent()).extracting(DelegationDto::getId).containsExactly("D1");
  }

  @Test
  void getDelegations_sendsQueryParamsAndAuthHeaders() {
    stubFor(get(urlPathEqualTo(path("/delegations"))).willReturn(okJson("{}")));

    api.getDelegations(Map.of("page", 2), 200);

    verify(
        getRequestedFor(urlPathEqualTo(path("/delegations")))
            .withQueryParam("page", equalTo("2"))
            .withHeader("X-Access-Token", equalTo(TOKEN))
            .withHeader("Content-Type", containing("application/json")));
  }

  @Test
  void getDelegations_unexpectedStatus_throws() {
    stubFor(get(urlPathEqualTo(path("/delegations"))).willReturn(serverError()));

    assertThatThrownBy(() -> api.getDelegations()).isInstanceOf(AssertionError.class);
  }

  @Test
  void getDelegations_withStatusCode_returnsRawResponse() {
    stubFor(get(urlPathEqualTo(path("/delegations"))).willReturn(forbidden()));

    assertThat(api.getDelegations(403).statusCode()).isEqualTo(403);
  }

  @Test
  void createDelegation_postsIdentityAndMapsResponse() {
    stubFor(post(urlPathEqualTo(path("/delegations"))).willReturn(okJson(DELEGATION_JSON)));

    DelegationDto dto =
        api.createDelegation(
            EmployeeIdentity.builder().pin("1234567890").documentNumber("AB123456").build());

    assertThat(dto.getEmployeeFullName()).isEqualTo("John Doe");
    assertThat(dto.getVersion()).isEqualTo(3L);
    assertThat(dto.getServices()).hasSize(1);
    verify(
        postRequestedFor(urlPathEqualTo(path("/delegations")))
            .withRequestBody(matchingJsonPath("$.pin", equalTo("1234567890")))
            .withRequestBody(matchingJsonPath("$.documentNumber", equalTo("AB123456"))));
  }

  @Test
  void createDelegation_withStatusCode_returnsRawResponse() {
    stubFor(post(urlPathEqualTo(path("/delegations"))).willReturn(badRequest()));

    assertThat(api.createDelegation(EmployeeIdentity.builder().build(), 400).statusCode())
        .isEqualTo(400);
  }

  @Test
  void getDelegationById_usesPathParam() {
    stubFor(get(urlEqualTo(path("/delegations/D1"))).willReturn(okJson(DELEGATION_JSON)));

    assertThat(api.getDelegationById("D1").getId()).isEqualTo("D1");
  }

  @Test
  void getDelegationById_notFound() {
    stubFor(get(urlEqualTo(path("/delegations/X"))).willReturn(notFound()));

    assertThat(api.getDelegationById("X", 404).statusCode()).isEqualTo(404);
  }

  @Test
  void deleteDelegation_sendsVersionAndExpectsNoContent() {
    stubFor(delete(urlPathEqualTo(path("/delegations/D1"))).willReturn(noContent()));

    assertThat(api.deleteDelegation("D1", 5L).statusCode()).isEqualTo(204);

    verify(
        deleteRequestedFor(urlPathEqualTo(path("/delegations/D1")))
            .withQueryParam("version", equalTo("5")));
  }

  @Test
  void deleteDelegation_conflict() {
    stubFor(delete(urlPathEqualTo(path("/delegations/D1"))).willReturn(status(409)));

    assertThat(api.deleteDelegation("D1", 1L, 409).statusCode()).isEqualTo(409);
  }

  @Test
  void getServices_returnsList() {
    stubFor(
        get(urlEqualTo(path("/delegations/D1/services")))
            .willReturn(
                okJson(
                    """
                    [{"serviceId":"S1","enabled":true,"startDate":"2025-01-01"},
                     {"serviceId":"S2","enabled":false}]
                    """)));

    List<ServiceDto> services = api.getServices("D1");

    assertThat(services).extracting(ServiceDto::getServiceId).containsExactly("S1", "S2");
    assertThat(services.get(0).isEnabled()).isTrue();
    assertThat(services.get(0).getStartDate()).isEqualTo("2025-01-01");
    assertThat(services.get(1).isEnabled()).isFalse();
  }

  @Test
  void getServices_withStatusCode_returnsRawResponse() {
    stubFor(get(urlEqualTo(path("/delegations/D1/services"))).willReturn(notFound()));

    assertThat(api.getServices("D1", 404).statusCode()).isEqualTo(404);
  }

  @Test
  void grantAllDelegationServices_postsWithVersion() {
    stubFor(
        post(urlPathEqualTo(path("/delegations/D1/services"))).willReturn(okJson(DELEGATION_JSON)));

    DelegationDto dto = api.grantAllDelegationServices("D1", 7L);

    assertThat(dto.getId()).isEqualTo("D1");
    verify(
        postRequestedFor(urlPathEqualTo(path("/delegations/D1/services")))
            .withQueryParam("version", equalTo("7")));
  }

  @Test
  void grantAllDelegationServices_withStatusCode() {
    stubFor(post(urlPathEqualTo(path("/delegations/D1/services"))).willReturn(status(409)));

    assertThat(api.grantAllDelegationServices("D1", 1L, 409).statusCode()).isEqualTo(409);
  }

  @Test
  void createUpdateDelegationService_sendsBodyVersionAndPathParams() {
    stubFor(
        post(urlPathEqualTo(path("/delegations/D1/services/S1")))
            .willReturn(okJson(DELEGATION_JSON)));

    DelegationDto dto =
        api.createUpdateDelegationService(
            "D1",
            "S1",
            UpdateServiceRequest.builder().startDate("2025-01-01").endDate("2025-12-31").build(),
            2L);

    assertThat(dto.getId()).isEqualTo("D1");
    verify(
        postRequestedFor(urlPathEqualTo(path("/delegations/D1/services/S1")))
            .withQueryParam("version", equalTo("2"))
            .withRequestBody(matchingJsonPath("$.startDate", equalTo("2025-01-01")))
            .withRequestBody(matchingJsonPath("$.endDate", equalTo("2025-12-31"))));
  }

  @Test
  void createUpdateDelegationService_withStatusCode() {
    stubFor(post(urlPathEqualTo(path("/delegations/D1/services/S1"))).willReturn(badRequest()));

    assertThat(
            api.createUpdateDelegationService("D1", "S1", new UpdateServiceRequest(), 1L, 400)
                .statusCode())
        .isEqualTo(400);
  }

  @Test
  void deleteAllDelegationServices_sendsVersion() {
    stubFor(
        delete(urlPathEqualTo(path("/delegations/D1/services")))
            .willReturn(okJson(DELEGATION_JSON)));

    assertThat(api.deleteAllDelegationServices("D1", 4L).getId()).isEqualTo("D1");
    verify(
        deleteRequestedFor(urlPathEqualTo(path("/delegations/D1/services")))
            .withQueryParam("version", equalTo("4")));
  }

  @Test
  void deleteAllDelegationServices_withStatusCode() {
    stubFor(delete(urlPathEqualTo(path("/delegations/D1/services"))).willReturn(notFound()));

    assertThat(api.deleteAllDelegationServices("D1", 4L, 404).statusCode()).isEqualTo(404);
  }

  @Test
  void deleteDelegationService_sendsVersionAndPathParams() {
    stubFor(
        delete(urlPathEqualTo(path("/delegations/D1/services/S1")))
            .willReturn(okJson(DELEGATION_JSON)));

    assertThat(api.deleteDelegationService("D1", "S1", 9L).getId()).isEqualTo("D1");
    verify(
        deleteRequestedFor(urlPathEqualTo(path("/delegations/D1/services/S1")))
            .withQueryParam("version", equalTo("9")));
  }

  @Test
  void deleteDelegationService_withStatusCode() {
    stubFor(delete(urlPathEqualTo(path("/delegations/D1/services/S1"))).willReturn(notFound()));

    assertThat(api.deleteDelegationService("D1", "S1", 9L, 404).statusCode()).isEqualTo(404);
  }

  @Test
  void lookupEmployee_postsIdentityAndMapsResponse() {
    stubFor(
        post(urlEqualTo(path("/delegations/employee-lookup")))
            .willReturn(
                okJson(
                    """
                    {"id":"E1","employeePin":"1234567890","documentNumber":"AB123456",
                     "employeeFullName":"Jane Roe","version":1,
                     "services":[{"serviceId":"S1","enabled":true}]}
                    """)));

    EmployeeLookupResponse response =
        api.lookupEmployee(EmployeeIdentity.builder().pin("1234567890").build());

    assertThat(response.getEmployeeFullName()).isEqualTo("Jane Roe");
    assertThat(response.getServices()).hasSize(1);
    verify(
        postRequestedFor(urlEqualTo(path("/delegations/employee-lookup")))
            .withRequestBody(matchingJsonPath("$.pin", equalTo("1234567890"))));
  }

  @Test
  void lookupEmployee_withStatusCode() {
    stubFor(post(urlEqualTo(path("/delegations/employee-lookup"))).willReturn(notFound()));

    assertThat(api.lookupEmployee(EmployeeIdentity.builder().build(), 404).statusCode())
        .isEqualTo(404);
  }
}
