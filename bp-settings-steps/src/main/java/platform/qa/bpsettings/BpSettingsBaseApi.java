package platform.qa.bpsettings;

import static io.restassured.RestAssured.config;
import static io.restassured.RestAssured.given;
import static io.restassured.config.LogConfig.logConfig;
import static org.apache.http.HttpStatus.SC_NO_CONTENT;
import static org.apache.http.HttpStatus.SC_OK;
import static platform.qa.bpsettings.constants.Constants.*;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import lombok.extern.log4j.Log4j2;
import platform.qa.bpsettings.pojo.DelegationDto;
import platform.qa.bpsettings.pojo.EmployeeIdentity;
import platform.qa.bpsettings.pojo.ServiceDto;
import platform.qa.bpsettings.pojo.request.UpdateServiceRequest;
import platform.qa.bpsettings.pojo.response.DelegationsPageResponse;
import platform.qa.bpsettings.pojo.response.EmployeeLookupResponse;
import platform.qa.rest.utils.CsrfTokenFilter;

@Log4j2
class BpSettingsBaseApi {
  private static final String DELEGATIONS = "/delegations";
  private static final String DELEGATION_ID = "/delegations/{delegationId}";
  private static final String SERVICES = "/delegations/{delegationId}/services";
  private static final String SERVICE_ID = "/delegations/{delegationId}/services/{serviceId}";

  protected final RequestSpecBuilder requestSpecBuilder;

  protected BpSettingsBaseApi() {
    requestSpecBuilder = new RequestSpecBuilder();
    requestSpecBuilder
        .setConfig(
            config()
                .logConfig(
                    logConfig()
                        .enableLoggingOfRequestAndResponseIfValidationFails()
                        .enablePrettyPrinting(Boolean.TRUE)))
        .setContentType(ContentType.JSON)
        .addFilter(CsrfTokenFilter.INSTANCE);
  }

  // ============ Get Delegations ============

  public DelegationsPageResponse getDelegations() {
    return getDelegations(Map.of(), SC_OK).as(DelegationsPageResponse.class);
  }

  public Response getDelegations(int statusCode) {
    return getDelegations(Map.of(), statusCode);
  }

  public Response getDelegations(Map<String, Object> queryParams, int statusCode) {
    log.info("Get delegations with query params: {}; and status code: {}", queryParams, statusCode);
    return given()
        .spec(requestSpecBuilder.build())
        .queryParams(queryParams)
        .when()
        .get(DELEGATIONS)
        .then()
        .statusCode(statusCode)
        .extract()
        .response();
  }

  // ============ Create Delegation ============

  public DelegationDto createDelegation(EmployeeIdentity identity) {
    return createDelegation(identity, SC_OK).as(DelegationDto.class);
  }

  public Response createDelegation(EmployeeIdentity identity, int statusCode) {
    log.info("Create delegation should response with status: {}", statusCode);
    return given()
        .spec(requestSpecBuilder.build())
        .body(identity)
        .when()
        .post(DELEGATIONS)
        .then()
        .statusCode(statusCode)
        .extract()
        .response();
  }

  // ============ Get Delegation By Id ============

  public DelegationDto getDelegationById(String delegationId) {
    return getDelegationById(delegationId, SC_OK).as(DelegationDto.class);
  }

  public Response getDelegationById(String delegationId, int statusCode) {
    log.info("Get delegation by id: {} should response with status: {}", delegationId, statusCode);
    return given()
        .spec(requestSpecBuilder.build())
        .pathParam("delegationId", delegationId)
        .when()
        .get(DELEGATION_ID)
        .then()
        .statusCode(statusCode)
        .extract()
        .response();
  }

  // ============ Delete Delegation ============

  public Response deleteDelegation(String delegationId, long version) {
    return deleteDelegation(delegationId, version, SC_NO_CONTENT);
  }

  public Response deleteDelegation(String delegationId, long version, int statusCode) {
    log.info(
        "Delete delegation by id: {} should response with status: {}", delegationId, statusCode);
    return given()
        .spec(requestSpecBuilder.build())
        .pathParam("delegationId", delegationId)
        .queryParam("version", version)
        .when()
        .delete(DELEGATION_ID)
        .then()
        .statusCode(statusCode)
        .extract()
        .response();
  }

  // ============ Get Services ============

  public List<ServiceDto> getServices(String delegationId) {
    return Arrays.asList(getServices(delegationId, SC_OK).as(ServiceDto[].class));
  }

  public Response getServices(String delegationId, int statusCode) {
    log.info(
        "Get services for delegation: {} should response with status: {}",
        delegationId,
        statusCode);
    return given()
        .spec(requestSpecBuilder.build())
        .pathParam("delegationId", delegationId)
        .when()
        .get(SERVICES)
        .then()
        .statusCode(statusCode)
        .extract()
        .response();
  }

  // ============ Grant All Services To Delegation ============

  public DelegationDto grantAllDelegationServices(String delegationId, long version) {
    return grantAllDelegationServices(delegationId, version, SC_OK).as(DelegationDto.class);
  }

  public Response grantAllDelegationServices(String delegationId, long version, int statusCode) {
    log.info(
        "Grant all services for delegation: {} should response with status: {}",
        delegationId,
        statusCode);
    return given()
        .spec(requestSpecBuilder.build())
        .pathParam("delegationId", delegationId)
        .queryParam("version", version)
        .when()
        .post(SERVICES)
        .then()
        .statusCode(statusCode)
        .extract()
        .response();
  }

  // ============ Create / Update Single Delegation Service ============

  public DelegationDto createUpdateDelegationService(
      String delegationId, String serviceId, UpdateServiceRequest updateRequest, long version) {
    return createUpdateDelegationService(delegationId, serviceId, updateRequest, version, SC_OK)
        .as(DelegationDto.class);
  }

  public Response createUpdateDelegationService(
      String delegationId,
      String serviceId,
      UpdateServiceRequest updateRequest,
      long version,
      int statusCode) {
    log.info(
        "Create / Update service: {} for delegation: {} should response with status: {}",
        serviceId,
        delegationId,
        statusCode);
    return given()
        .spec(requestSpecBuilder.build())
        .pathParam("delegationId", delegationId)
        .pathParam("serviceId", serviceId)
        .queryParam("version", version)
        .body(updateRequest)
        .when()
        .post(SERVICE_ID)
        .then()
        .statusCode(statusCode)
        .extract()
        .response();
  }

  // ============ Delete All Services From Delegation ============

  public DelegationDto deleteAllDelegationServices(String delegationId, long version) {
    return deleteAllDelegationServices(delegationId, version, SC_OK).as(DelegationDto.class);
  }

  public Response deleteAllDelegationServices(String delegationId, long version, int statusCode) {
    log.info(
        "Delete all services from delegation: {} should response with status: {}",
        delegationId,
        statusCode);
    return given()
        .spec(requestSpecBuilder.build())
        .pathParam("delegationId", delegationId)
        .queryParam("version", version)
        .when()
        .delete(SERVICES)
        .then()
        .statusCode(statusCode)
        .extract()
        .response();
  }

  // ============ Delete Single Service From Delegation ============

  public DelegationDto deleteDelegationService(
      String delegationId, String serviceId, long version) {
    return deleteDelegationService(delegationId, serviceId, version, SC_OK).as(DelegationDto.class);
  }

  public Response deleteDelegationService(
      String delegationId, String serviceId, long version, int statusCode) {
    log.info(
        "Delete service: {} from delegation: {} should response with status: {}",
        serviceId,
        delegationId,
        statusCode);
    return given()
        .spec(requestSpecBuilder.build())
        .pathParam("delegationId", delegationId)
        .pathParam("serviceId", serviceId)
        .queryParam("version", version)
        .when()
        .delete(SERVICE_ID)
        .then()
        .statusCode(statusCode)
        .extract()
        .response();
  }

  // ============ Employee Lookup ============

  public EmployeeLookupResponse lookupEmployee(EmployeeIdentity identity) {
    return lookupEmployee(identity, SC_OK).as(EmployeeLookupResponse.class);
  }

  public Response lookupEmployee(EmployeeIdentity identity, int statusCode) {
    log.info("Lookup employee should response with status: {}", statusCode);
    return given()
        .spec(requestSpecBuilder.build())
        .body(identity)
        .when()
        .post(DELEGATIONS + "/employee-lookup")
        .then()
        .statusCode(statusCode)
        .extract()
        .response();
  }
}
