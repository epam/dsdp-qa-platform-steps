package platform.qa.steps;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import platform.qa.api.ExternalTaskApi;
import platform.qa.entities.ExternalTask;
import platform.qa.entities.Service;
import platform.qa.entities.User;

class BpmsExternalTaskStepsTest {

  private ExternalTaskApi mockApi;
  private BpmsExternalTaskSteps steps;

  @BeforeEach
  void setUp() {
    User user = new User("user", "pwd");
    user.setToken("TOKEN");
    Service service = new Service("http://localhost:8080", user);

    steps = spy(new BpmsExternalTaskSteps(service));
    mockApi = mock(ExternalTaskApi.class);
    doReturn(mockApi).when(steps).getExternalTaskApi();
  }

  @Test
  void fetchAndLockOneTask_returnsFirstTaskWhenPresent() {
    ExternalTask task = ExternalTask.builder().id("ET1").build();
    when(mockApi.fetchAndLock("topic1", "worker1", 60_000L, 1)).thenReturn(List.of(task));

    Optional<ExternalTask> result = steps.fetchAndLockOneTask("topic1", "worker1");

    assertThat(result).contains(task);
  }

  @Test
  void fetchAndLockOneTask_returnsEmptyWhenNoneAvailable() {
    when(mockApi.fetchAndLock(any(), any(), any(Long.class), eq(1)))
        .thenReturn(Collections.emptyList());

    Optional<ExternalTask> result = steps.fetchAndLockOneTask("topic1", "worker1");

    assertThat(result).isEmpty();
  }

  @Test
  void completeExternalTask_delegatesToApi() {
    Map<String, Object> variables = Map.of("var1", Map.of("value", "val1"));

    steps.completeExternalTask("ET1", "worker1", variables);

    verify(mockApi).complete("ET1", "worker1", variables);
  }

  @Test
  void failExternalTaskWithRetries_delegatesToApi() {
    steps.failExternalTaskWithRetries("ET1", "worker1", "boom", 2);

    verify(mockApi).handleFailure("ET1", "worker1", "boom", 2, 60_000L);
  }

  @Test
  void failExternalTaskUntilIncident_setsRetriesToZero() {
    steps.failExternalTaskUntilIncident("ET1", "worker1", "boom");

    verify(mockApi).handleFailure("ET1", "worker1", "boom", 0, 60_000L);
  }

  @Test
  void throwBpmnError_delegatesToApi() {
    steps.throwBpmnError("ET1", "worker1", "EXTERNAL_TASK_ERROR", "boom");

    verify(mockApi).handleBpmnError("ET1", "worker1", "EXTERNAL_TASK_ERROR", "boom");
  }

  @Test
  void unlockExternalTask_delegatesToApi() {
    steps.unlockExternalTask("ET1");

    verify(mockApi).unlock("ET1");
  }
}
