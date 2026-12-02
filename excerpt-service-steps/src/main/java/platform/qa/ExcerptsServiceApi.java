package platform.qa;

import static io.restassured.RestAssured.config;
import static io.restassured.RestAssured.given;
import static io.restassured.config.LogConfig.logConfig;
import static org.apache.http.HttpStatus.SC_OK;
import static platform.qa.constants.Constants.*;

import io.qameta.allure.Step;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import lombok.extern.log4j.Log4j2;
import platform.qa.entities.Service;
import platform.qa.pojo.request.ExcerptsRequest;
import platform.qa.pojo.response.ErrorResponse;
import platform.qa.pojo.response.ExcerptsResponse;
import platform.qa.pojo.response.ExcerptsStatusResponse;
import platform.qa.rest.utils.CsrfTokenFilter;

@Log4j2
public class ExcerptsServiceApi {

  private static final String EXCERPTS = "/excerpts";
  private static final String EXCERPT_STATUS = ID + "/status";

  private final RequestSpecification requestSpec;

  public ExcerptsServiceApi(Service service) {
    RequestSpecBuilder requestSpecBuilder = new RequestSpecBuilder();
    requestSpecBuilder
        .setConfig(
            config()
                .logConfig(
                    logConfig()
                        .enableLoggingOfRequestAndResponseIfValidationFails()
                        .enablePrettyPrinting(Boolean.TRUE)))
        .setBaseUri(service.getUrl())
        .setBasePath(EXCERPTS)
        .setContentType(CONTENT_TYPE_VALUE)
        .addHeader(X_ACCESS_TOKEN_HEADER, service.getUser().getToken())
        .addFilter(CsrfTokenFilter.INSTANCE);

    requestSpec = requestSpecBuilder.build();
  }

  @Step("Retrieve an excerpt file by id")
  public Response getExcerptById(String id) {
    log.info("Retrieving Excerpt by id: {}", id);
    return given()
        .spec(requestSpec)
        .pathParam("id", id)
        .when()
        .get(ID)
        .then()
        .statusCode(SC_OK)
        .extract()
        .response();
  }

  public ErrorResponse getExcerptById(String id, Integer statusCode) {
    log.info("Retrieving Excerpt by id: {}; expectedStatusCode={}", id, statusCode);

    return given()
        .spec(requestSpec)
        .pathParam("id", id)
        .when()
        .get(ID)
        .then()
        .statusCode(statusCode)
        .extract()
        .as(ErrorResponse.class);
  }

  @Step("Create an excerpt generation record")
  public ExcerptsResponse generateExcerpt(ExcerptsRequest request) {
    log.info("Generating Excerpt with type: {}", request.getExcerptType());
    return given()
        .spec(requestSpec)
        .body(request)
        .when()
        .post()
        .then()
        .statusCode(SC_OK)
        .extract()
        .as(ExcerptsResponse.class);
  }

  public ErrorResponse generateExcerpt(ExcerptsRequest request, Integer statusCode) {
    log.info(
        "Generating Excerpt with type: {}; expectedStatusCode={}",
        request.getExcerptType(),
        statusCode);

    return given()
        .spec(requestSpec)
        .body(request)
        .when()
        .post()
        .then()
        .statusCode(statusCode)
        .extract()
        .as(ErrorResponse.class);
  }

  @Step("Get the status of an excerpt generation")
  public ExcerptsStatusResponse getExcerptStatusById(String id) {
    log.info("Retrieving Excerpt status by id: {}", id);
    return given()
        .spec(requestSpec)
        .pathParam("id", id)
        .when()
        .get(EXCERPT_STATUS)
        .then()
        .statusCode(SC_OK)
        .extract()
        .as(ExcerptsStatusResponse.class);
  }

  public ErrorResponse getExcerptStatusById(String id, Integer statusCode) {
    log.info("Retrieving Excerpt status by id: {}; expectedStatusCode={}", id, statusCode);
    return given()
        .spec(requestSpec)
        .pathParam("id", id)
        .when()
        .get(EXCERPT_STATUS)
        .then()
        .statusCode(statusCode)
        .extract()
        .as(ErrorResponse.class);
  }
}
