/*
 * Copyright 2022 EPAM Systems.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package platform.qa.api;

import static io.restassured.RestAssured.config;
import static io.restassured.RestAssured.given;
import static io.restassured.config.LogConfig.logConfig;
import static org.apache.http.HttpStatus.SC_NO_CONTENT;
import static platform.qa.constants.Constants.X_ACCESS_TOKEN_HEADER;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.extern.log4j.Log4j2;
import org.apache.http.HttpStatus;
import platform.qa.entities.ExternalTask;
import platform.qa.entities.Service;
import platform.qa.rest.utils.CsrfTokenFilter;

/** Implement abilities to manipulate external tasks in Camunda */
@Log4j2
public class ExternalTaskApi {

  public static final String WORKER_ID = "workerId";
  private final RequestSpecification requestSpec;

  public ExternalTaskApi(Service bpms) {
    RequestSpecBuilder requestSpecBuilder = new RequestSpecBuilder();
    requestSpecBuilder
        .setConfig(
            config()
                .logConfig(
                    logConfig()
                        .enableLoggingOfRequestAndResponseIfValidationFails()
                        .enablePrettyPrinting(Boolean.TRUE)))
        .setBaseUri(bpms.getUrl())
        .setContentType(ContentType.JSON)
        .addHeader(X_ACCESS_TOKEN_HEADER, bpms.getUser().getToken())
        .addFilter(CsrfTokenFilter.INSTANCE);

    requestSpec = requestSpecBuilder.build();
  }

  public List<ExternalTask> getExternalTasks() {
    log.info("Get external tasks list");
    return given()
        .spec(requestSpec)
        .get("api/external-task")
        .then()
        .statusCode(HttpStatus.SC_OK)
        .extract()
        .response()
        .jsonPath()
        .getList("", ExternalTask.class);
  }

  public ExternalTask getExternalTaskById(String id) {
    log.info("Get external task by id: {}", id);
    return given()
        .spec(requestSpec)
        .pathParam("id", id)
        .when()
        .get("api/external-task/{id}")
        .then()
        .statusCode(HttpStatus.SC_OK)
        .extract()
        .jsonPath()
        .getObject("", ExternalTask.class);
  }

  public int getExternalTaskCount() {
    log.info("Get external task count");
    int count =
        given()
            .spec(requestSpec)
            .get("api/external-task/count")
            .then()
            .statusCode(HttpStatus.SC_OK)
            .extract()
            .response()
            .jsonPath()
            .get("count");
    log.info("External task count: {}", count);
    return count;
  }

  public List<ExternalTask> getExternalTasksByProcessInstanceId(String processInstanceId) {
    log.info("Get external tasks by processInstanceId: {}", processInstanceId);
    return getExternalTasksByParams(Map.of("processInstanceId", processInstanceId));
  }

  public List<ExternalTask> getExternalTasksByTopicName(String topicName) {
    log.info("Get external tasks by topicName: {}", topicName);
    return getExternalTasksByParams(Map.of("topicName", topicName));
  }

  public void setRetries(String id, int retries) {
    log.info("Set retries to {} for external task id: {}", retries, id);
    given()
        .spec(requestSpec)
        .pathParam("id", id)
        .body(Map.of("retries", retries))
        .when()
        .put("api/external-task/{id}/retries")
        .then()
        .statusCode(SC_NO_CONTENT);
  }

  public List<ExternalTask> fetchAndLock(
      String topicName, String workerId, long lockDuration, int maxTasks) {
    log.info(
        "Fetch and lock up to {} tasks for topic: {}, worker: {}", maxTasks, topicName, workerId);
    var topic = Map.of("topicName", topicName, "lockDuration", lockDuration);
    var payload = Map.of(WORKER_ID, workerId, "maxTasks", maxTasks, "topics", List.of(topic));
    return given()
        .spec(requestSpec)
        .body(payload)
        .when()
        .post("api/external-task/fetchAndLock")
        .then()
        .statusCode(HttpStatus.SC_OK)
        .extract()
        .response()
        .jsonPath()
        .getList("", ExternalTask.class);
  }

  public void lock(String id, String workerId, long lockDuration) {
    log.info("Lock external task id: {} for worker: {}", id, workerId);
    var payload = Map.of(WORKER_ID, workerId, "lockDuration", lockDuration);
    given()
        .spec(requestSpec)
        .pathParam("id", id)
        .body(payload)
        .when()
        .post("api/external-task/{id}/lock")
        .then()
        .statusCode(SC_NO_CONTENT);
  }

  public void complete(String id, String workerId, Map<String, Object> variables) {
    log.info("Complete external task id: {} by worker: {}", id, workerId);
    Map<String, Object> wrappedVariables =
        variables.entrySet().stream()
            .collect(Collectors.toMap(Map.Entry::getKey, e -> Map.of("value", e.getValue())));
    var payload = Map.of(WORKER_ID, workerId, "variables", wrappedVariables);
    given()
        .spec(requestSpec)
        .pathParam("id", id)
        .body(payload)
        .when()
        .post("api/external-task/{id}/complete")
        .then()
        .statusCode(SC_NO_CONTENT);
  }

  public void handleFailure(
      String id, String workerId, String errorMessage, int retries, long retryTimeout) {
    log.info(
        "Handle failure for external task id: {}, retries left: {}, retryTimeout: {}",
        id,
        retries,
        retryTimeout);
    var payload =
        Map.of(
            WORKER_ID,
            workerId,
            "errorMessage",
            errorMessage,
            "retries",
            retries,
            "retryTimeout",
            retryTimeout);
    given()
        .spec(requestSpec)
        .pathParam("id", id)
        .body(payload)
        .when()
        .post("api/external-task/{id}/failure")
        .then()
        .statusCode(SC_NO_CONTENT);
  }

  public void handleBpmnError(String id, String workerId, String errorCode, String errorMessage) {
    log.info("Handle BPMN error for external task id: {}, errorCode: {}", id, errorCode);
    var payload = Map.of(WORKER_ID, workerId, "errorCode", errorCode, "errorMessage", errorMessage);
    given()
        .spec(requestSpec)
        .pathParam("id", id)
        .body(payload)
        .when()
        .post("api/external-task/{id}/bpmnError")
        .then()
        .statusCode(SC_NO_CONTENT);
  }

  public void unlock(String id) {
    log.info("Unlock external task id: {}", id);
    given()
        .spec(requestSpec)
        .pathParam("id", id)
        .when()
        .post("api/external-task/{id}/unlock")
        .then()
        .statusCode(SC_NO_CONTENT);
  }

  private List<ExternalTask> getExternalTasksByParams(Map<String, ?> queryParams) {
    log.info("Get external tasks by parameters: {}", queryParams);
    return given()
        .spec(requestSpec)
        .queryParams(queryParams)
        .get("api/external-task")
        .then()
        .statusCode(HttpStatus.SC_OK)
        .extract()
        .response()
        .jsonPath()
        .getList("", ExternalTask.class);
  }
}
