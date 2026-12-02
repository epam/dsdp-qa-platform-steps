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

package platform.qa.steps;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.extern.log4j.Log4j2;
import platform.qa.api.ExternalTaskApi;
import platform.qa.entities.ExternalTask;
import platform.qa.entities.Service;

/** Steps to work with the Camunda external-task worker lifecycle (fetch/complete/fail/unlock). */
@Log4j2
public class BpmsExternalTaskSteps {

  private static final long DEFAULT_LOCK_DURATION_MS = 60_000L;

  private final Service bpmsService;

  public BpmsExternalTaskSteps(Service bpmsService) {
    this.bpmsService = bpmsService;
  }

  public Optional<ExternalTask> fetchAndLockOneTask(String topicName, String workerId) {
    log.info("Fetch and lock one task for topic: {}, worker: {}", topicName, workerId);
    List<ExternalTask> tasks =
        getExternalTaskApi().fetchAndLock(topicName, workerId, DEFAULT_LOCK_DURATION_MS, 1);
    return tasks.stream().findFirst();
  }

  public void completeExternalTask(String id, String workerId, Map<String, Object> variables) {
    log.info("Complete external task id: {} by worker: {}", id, workerId);
    getExternalTaskApi().complete(id, workerId, variables);
  }

  public void failExternalTaskWithRetries(
      String id, String workerId, String errorMessage, int retries) {
    log.info("Fail external task id: {} with {} retries left", id, retries);
    getExternalTaskApi()
        .handleFailure(id, workerId, errorMessage, retries, DEFAULT_LOCK_DURATION_MS);
  }

  public void failExternalTaskUntilIncident(String id, String workerId, String errorMessage) {
    log.info("Fail external task id: {} until an incident is created", id);
    getExternalTaskApi().handleFailure(id, workerId, errorMessage, 0, DEFAULT_LOCK_DURATION_MS);
  }

  public void throwBpmnError(String id, String workerId, String errorCode, String errorMessage) {
    log.info("Throw BPMN error for external task id: {}, errorCode: {}", id, errorCode);
    getExternalTaskApi().handleBpmnError(id, workerId, errorCode, errorMessage);
  }

  public void unlockExternalTask(String id) {
    log.info("Unlock external task id: {}", id);
    getExternalTaskApi().unlock(id);
  }

  public ExternalTaskApi getExternalTaskApi() {
    return new ExternalTaskApi(this.bpmsService);
  }
}
