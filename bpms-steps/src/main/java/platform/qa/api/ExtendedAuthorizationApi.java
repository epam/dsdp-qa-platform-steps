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
import io.restassured.specification.RequestSpecification;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.extern.log4j.Log4j2;
import org.apache.http.HttpStatus;
import platform.qa.entities.Service;
import platform.qa.rest.utils.CsrfTokenFilter;

/**
 * Implement abilities to manipulate bpms's bespoke bulk authorizations at /extended/authorizations.
 */
@Log4j2
public class ExtendedAuthorizationApi {

  public static final String COUNT = "count";
  private final RequestSpecification requestSpec;

  public ExtendedAuthorizationApi(Service bpms) {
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

  public int createProcessInstanceAuthorizations(List<String> groupIds) {
    log.info("Create process-instance authorizations for groups: {}", groupIds);
    return given()
        .spec(requestSpec)
        .body(groupIds)
        .when()
        .post("api/extended/authorizations/process-instance/create")
        .then()
        .statusCode(HttpStatus.SC_OK)
        .extract()
        .response()
        .jsonPath()
        .getInt(COUNT);
  }

  public int createProcessDefinitionAuthorizations(
      Map<String, String> groupIdToProcessDefinitionId) {
    log.info(
        "Create process-definition authorizations for group/definition pairs: {}",
        groupIdToProcessDefinitionId);
    List<Map<String, String>> definitions =
        groupIdToProcessDefinitionId.entrySet().stream()
            .map(
                entry -> Map.of("groupId", entry.getKey(), "processDefinitionId", entry.getValue()))
            .toList();
    return given()
        .spec(requestSpec)
        .body(definitions)
        .when()
        .post("api/extended/authorizations/process-definition/create")
        .then()
        .statusCode(HttpStatus.SC_OK)
        .extract()
        .response()
        .jsonPath()
        .getInt(COUNT);
  }

  public int deleteAllAuthorizations() {
    log.info("Delete all process-instance and process-definition authorizations");
    return given()
        .spec(requestSpec)
        .when()
        .delete("api/extended/authorizations/delete")
        .then()
        .statusCode(HttpStatus.SC_OK)
        .extract()
        .response()
        .jsonPath()
        .getInt(COUNT);
  }

  public int deleteProcessDefinitionAuthorizations(Set<String> processDefinitionIds) {
    log.info("Delete process-definition authorizations for ids: {}", processDefinitionIds);
    return given()
        .spec(requestSpec)
        .queryParam("processDefinitionIds", processDefinitionIds)
        .when()
        .delete("api/extended/authorizations/process-definition/delete")
        .then()
        .statusCode(HttpStatus.SC_OK)
        .extract()
        .response()
        .jsonPath()
        .getInt(COUNT);
  }
}
