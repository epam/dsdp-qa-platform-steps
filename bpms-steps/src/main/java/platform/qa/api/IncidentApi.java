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
import static platform.qa.constants.Constants.X_ACCESS_TOKEN_HEADER;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lombok.extern.log4j.Log4j2;
import org.apache.http.HttpStatus;
import platform.qa.entities.Incident;
import platform.qa.entities.Service;
import platform.qa.rest.utils.CsrfTokenFilter;

/** Camunda incident operations (list, resolve, delete related failed job). */
@Log4j2
public class IncidentApi {

  private static final String FAILED_JOB_INCIDENT = "failedJob";
  private static final String FAILED_EXTERNAL_TASK_INCIDENT = "failedExternalTask";
  private static final int PAGE_SIZE = 100;

  private final RequestSpecification requestSpec;

  public IncidentApi(Service bpms) {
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

  public List<Incident> getIncidentsList() {
    return getAllIncidents();
  }

  public List<Incident> getAllIncidents() {
    log.info("Get all incidents (paginated)");

    var all = new ArrayList<Incident>();
    int firstResult = 0;
    List<Incident> page;

    do {
      page =
          given()
              .spec(requestSpec)
              .queryParam("firstResult", firstResult)
              .queryParam("maxResults", PAGE_SIZE)
              .get("api/incident/")
              .then()
              .statusCode(HttpStatus.SC_OK)
              .extract()
              .response()
              .jsonPath()
              .getList("", Incident.class);

      all.addAll(page);
      firstResult += PAGE_SIZE;

    } while (page.size() == PAGE_SIZE);

    log.info("Loaded {} incidents", all.size());
    return all;
  }

  public List<Incident> getIncidentsByProcessInstanceId(String processInstanceId) {
    log.info("Get incidents by processInstanceId: {}", processInstanceId);
    return given()
        .spec(requestSpec)
        .queryParam("processInstanceId", processInstanceId)
        .get("api/incident/")
        .then()
        .statusCode(HttpStatus.SC_OK)
        .extract()
        .response()
        .jsonPath()
        .getList("", Incident.class);
  }

  public int getIncidentCount() {
    int count =
        given()
            .spec(requestSpec)
            .get("api/incident/count/")
            .then()
            .statusCode(HttpStatus.SC_OK)
            .extract()
            .response()
            .jsonPath()
            .getInt("count");

    log.info("Incidents count: {}", count);
    return count;
  }

  /** Deletes the failed job referenced by a failedJob incident (configuration holds job id). */
  public void deleteFailedJob(String jobId) {
    log.info("Delete failed job by id: {}", jobId);
    requireSuccess(given().spec(requestSpec).delete("api/job/" + jobId), "Delete job " + jobId);
  }

  public void setJobRetries(String jobId, int retries) {
    log.info("Set job {} retries to {}", jobId, retries);
    requireSuccess(
        given()
            .spec(requestSpec)
            .body(Map.of("retries", retries))
            .put("api/job/" + jobId + "/retries"),
        "Set job retries " + jobId);
  }

  public void setExternalTaskRetries(String externalTaskId, int retries) {
    log.info("Set external task {} retries to {}", externalTaskId, retries);
    requireSuccess(
        given()
            .spec(requestSpec)
            .body(Map.of("retries", retries))
            .put("api/external-task/" + externalTaskId + "/retries"),
        "Set external task retries " + externalTaskId);
  }

  /** Clears incident without re-executing the failed activity (resolve would retry the job). */
  public void clearIncident(Incident incident) {
    String type = incident.getIncidentType();
    String configuration = incident.getConfiguration();

    if (FAILED_JOB_INCIDENT.equals(type) && configuration != null) {
      deleteFailedJob(configuration);
      return;
    }

    if (FAILED_EXTERNAL_TASK_INCIDENT.equals(type) && configuration != null) {
      setExternalTaskRetries(configuration, 1);
      return;
    }

    log.info("Resolve incident by id: {}, type: {}", incident.getId(), type);
    requireSuccess(
        given()
            .spec(requestSpec)
            .body(Map.of())
            .post("api/incident/" + incident.getId() + "/resolve"),
        "Resolve incident " + incident.getId());
  }

  private void requireSuccess(Response response, String action) {
    int status = response.getStatusCode();
    if (status >= HttpStatus.SC_OK && status < HttpStatus.SC_MULTIPLE_CHOICES) {
      return;
    }
    String body = response.getBody().asString();
    throw new IllegalStateException(action + " failed: HTTP " + status + ", body: " + body);
  }
}
