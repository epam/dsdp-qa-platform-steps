package platform.qa;

import static io.restassured.RestAssured.config;
import static io.restassured.RestAssured.given;
import static io.restassured.config.LogConfig.logConfig;
import static org.apache.http.HttpStatus.SC_OK;
import static platform.qa.constants.Constants.X_ACCESS_TOKEN_HEADER;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import platform.qa.entities.HistoryProcessResponse;
import platform.qa.entities.RuntimeProcessResponse;
import platform.qa.entities.Service;
import platform.qa.rest.utils.CsrfTokenFilter;

public class DirectorEmployeeActivityApi {

  private static final String DIRECTOR_EMPLOYEE_ACTIVITY_BASE_PATH = "user-process-management/api/";
  private final RequestSpecification requestSpec;

  public DirectorEmployeeActivityApi(String url) {
    RequestSpecBuilder requestSpecBuilder = new RequestSpecBuilder();
    requestSpecBuilder
        .setConfig(
            config()
                .logConfig(
                    logConfig()
                        .enableLoggingOfRequestAndResponseIfValidationFails()
                        .enablePrettyPrinting(Boolean.TRUE)))
        .setBaseUri(url + DIRECTOR_EMPLOYEE_ACTIVITY_BASE_PATH)
        .setContentType(ContentType.JSON)
        .addFilter(CsrfTokenFilter.INSTANCE);
    requestSpec = requestSpecBuilder.build();
  }

  public DirectorEmployeeActivityApi(Service bpms) {
    RequestSpecBuilder requestSpecBuilder = new RequestSpecBuilder();
    requestSpecBuilder
        .setConfig(
            config()
                .logConfig(
                    logConfig()
                        .enableLoggingOfRequestAndResponseIfValidationFails()
                        .enablePrettyPrinting(Boolean.TRUE)))
        .setBaseUri(bpms.getUrl() + DIRECTOR_EMPLOYEE_ACTIVITY_BASE_PATH)
        .setContentType(ContentType.JSON)
        .addHeader(X_ACCESS_TOKEN_HEADER, bpms.getUser().getToken())
        .addFilter(CsrfTokenFilter.INSTANCE);
    requestSpec = requestSpecBuilder.build();
  }

  public List<RuntimeProcessResponse> getRuntimeInstances(String delegationId) {
    return Arrays.asList(
        getRuntimeInstances(delegationId, SC_OK).as(RuntimeProcessResponse[].class));
  }

  public List<RuntimeProcessResponse> getRuntimeInstances(
      String delegationId, Map<String, Object> queryParams) {
    return Arrays.asList(
        getRuntimeInstances(delegationId, queryParams, SC_OK).as(RuntimeProcessResponse[].class));
  }

  public Response getRuntimeInstances(String delegationId, int statusCode) {
    return getRuntimeInstances(delegationId, Map.of(), statusCode);
  }

  public Response getRuntimeInstances(
      String delegationId, Map<String, Object> queryParams, int statusCode) {
    return given()
        .spec(requestSpec)
        .pathParam("id", delegationId)
        .queryParams(queryParams)
        .when()
        .get("delegations/{id}/runtime-instances")
        .then()
        .statusCode(statusCode)
        .extract()
        .response();
  }

  public List<HistoryProcessResponse> getHistoryInstances(String delegationId) {
    return Arrays.asList(
        getHistoryInstances(delegationId, SC_OK).as(HistoryProcessResponse[].class));
  }

  public List<HistoryProcessResponse> getHistoryInstances(
      String delegationId, Map<String, Object> queryParams) {
    return Arrays.asList(
        getHistoryInstances(delegationId, queryParams, SC_OK).as(HistoryProcessResponse[].class));
  }

  public Response getHistoryInstances(String delegationId, int statusCode) {
    return getHistoryInstances(delegationId, Map.of(), statusCode);
  }

  public Response getHistoryInstances(
      String delegationId, Map<String, Object> queryParams, int statusCode) {
    return given()
        .spec(requestSpec)
        .pathParam("id", delegationId)
        .queryParams(queryParams)
        .when()
        .get("delegations/{id}/history-instances")
        .then()
        .statusCode(statusCode)
        .extract()
        .response();
  }
}
