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

package platform.qa.data.common;

import io.restassured.response.ExtractableResponse;
import io.restassured.response.Response;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import lombok.SneakyThrows;
import lombok.extern.log4j.Log4j2;
import org.apache.http.HttpStatus;
import platform.qa.data.entities.ExcerptFormats;
import platform.qa.entities.Redis;
import platform.qa.entities.Service;
import platform.qa.pojo.common.ExportRequest;
import platform.qa.rest.RestApiClient;

/** API to work with excerpts */
@Log4j2
public class ExcerptApi {
  private static final String EXCERPTS = "excerpts";
  private static final String EXCERPTS_STATUS = "/status";
  private final Service excerptService;
  private final SignatureSteps signatureSteps;

  public ExcerptApi(Service excerptService, Service digitalSignOps, List<Redis> signatureRedis) {
    this.excerptService = excerptService;
    signatureSteps = new SignatureSteps(excerptService, digitalSignOps, signatureRedis);
  }

  public String createExport(ExportRequest payload) {
    log.info("Calling API to create excerpt");
    String signatureId = signatureSteps.signRequest(payload);

    return new RestApiClient(excerptService, signatureId)
        .postNegative(payload, EXCERPTS)
        .then()
        .statusCode(HttpStatus.SC_OK)
        .extract()
        .jsonPath()
        .getString("excerptIdentifier");
  }

  public String getStatusOfExport(String id) {
    log.info("Calling API to get status of excerpt with id:{}", id);

    return new RestApiClient(excerptService)
        .get(EXCERPTS + "/" + id + EXCERPTS_STATUS)
        .then()
        .statusCode(HttpStatus.SC_OK)
        .extract()
        .jsonPath()
        .getString("status");
  }

  @SneakyThrows
  public File getExport(String id) {
    log.info("Calling API to download excerpt with id:{}", id);

    byte[] bytes =
        new RestApiClient(excerptService)
            .get(id, EXCERPTS + "/")
            .then()
            .statusCode(HttpStatus.SC_OK)
            .extract()
            .asByteArray();

    Path filePath = Paths.get("target", "report.pdf");

    Files.write(filePath, bytes);

    return filePath.toFile();
  }

  @SneakyThrows
  public File getExport(String id, ExcerptFormats format) {
    log.info("Calling API to download excerpt with id:{} in format:{}", id, format);

    Path targetDir = Paths.get("target").toAbsolutePath().normalize();
    Path filePath = targetDir.resolve("report." + format.getFormatName()).normalize();

    if (!filePath.startsWith(targetDir)) {
      throw new SecurityException("Resolved file path is outside target directory");
    }

    byte[] bytes =
        new RestApiClient(excerptService).get(EXCERPTS + "/" + id).then().extract().asByteArray();

    Files.write(filePath, bytes);

    return filePath.toFile();
  }

  public ExtractableResponse<Response> tryToCreateWithPayload(ExportRequest payload) {
    log.info("Attempting to create excerpt:{}", payload);
    String id = signatureSteps.signRequest(payload);

    return new RestApiClient(excerptService, id).postNegative(payload, EXCERPTS).then().extract();
  }
}
