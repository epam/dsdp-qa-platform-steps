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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import platform.qa.api.AuthorizationApi;
import platform.qa.entities.Service;
import platform.qa.entities.User;
import platform.qa.entities.auth.AuthorizationRequest;
import platform.qa.enums.Permission;
import platform.qa.enums.ResourceType;

class BpmsAuthorizationStepsTest {

  private AuthorizationApi mockApi;
  private BpmsAuthorizationSteps steps;

  @BeforeEach
  void setUp() {
    User user = new User("user", "pwd");
    user.setToken("TOKEN");
    Service service = new Service("http://localhost:8080", user);

    steps = spy(new BpmsAuthorizationSteps(service));
    mockApi = mock(AuthorizationApi.class);
    doReturn(mockApi).when(steps).getBpmsAuthApi();
  }

  @Test
  void createGroupAuthorization_withResourceTypes_createsWhenNoExisting() {
    when(mockApi.getAuthorizationsByResource(any())).thenReturn(Collections.emptyList());
    when(mockApi.createAuthorization(any())).thenReturn("auth1");

    List<String> result =
        steps.createGroupAuthorization("group1", "process1", ResourceType.PROCESS_DEFINITION);

    assertThat(result).containsExactly("auth1");
    verify(mockApi)
        .createAuthorization(
            argThat(
                req ->
                    "group1".equals(req.getGroupId())
                        && "process1".equals(req.getResourceId())
                        && req.getPermissions().containsAll(List.of("READ", "CREATE_INSTANCE"))));
  }

  @Test
  void createGroupAuthorization_withResourceTypes_updatesWhenPermissionMatches() {
    Map<String, Object> existing = new HashMap<>();
    existing.put("id", "existingId");
    existing.put("permissions", List.of("READ"));
    when(mockApi.getAuthorizationsByResource(any())).thenReturn(List.of(existing));

    List<String> result =
        steps.createGroupAuthorization("group1", "process1", ResourceType.PROCESS_DEFINITION);

    assertThat(result).containsExactly("existingId");
    verify(mockApi, never()).createAuthorization(any());
    verify(mockApi).updateAuthorization(eq("existingId"), any(AuthorizationRequest.class));
  }

  @Test
  void createGroupAuthorization_withPermissions_createsForSingleResource() {
    when(mockApi.getAuthorizationsByResource(any())).thenReturn(Collections.emptyList());
    when(mockApi.createAuthorization(any())).thenReturn("auth2");

    List<String> result =
        steps.createGroupAuthorization(
            "group1",
            ResourceType.PROCESS_DEFINITION,
            "process1",
            Permission.READ,
            Permission.UPDATE);

    assertThat(result).containsExactly("auth2");
    verify(mockApi)
        .createAuthorization(
            argThat(
                req ->
                    req.getPermissions().containsAll(List.of("READ", "UPDATE"))
                        && "group1".equals(req.getGroupId())));
  }

  @Test
  void createUserAuthorization_withPermissions_setsUserIdAndNullGroupId() {
    when(mockApi.getAuthorizationsByResource(any())).thenReturn(Collections.emptyList());
    when(mockApi.createAuthorization(any())).thenReturn("auth3");
    User user = new User("testUser", "pwd");

    List<String> result =
        steps.createUserAuthorization(
            user, "process1", ResourceType.PROCESS_DEFINITION, Permission.READ);

    assertThat(result).containsExactly("auth3");
    verify(mockApi)
        .createAuthorization(
            argThat(
                req ->
                    "testUser".equals(req.getUserId())
                        && req.getGroupId() == null
                        && "process1".equals(req.getResourceId())));
  }

  @Test
  void createUserAuthorization_forAllResources_createsThreeAuthorizations() {
    when(mockApi.getAuthorizationsByResource(any())).thenReturn(Collections.emptyList());
    when(mockApi.createAuthorization(any())).thenReturn("authId");
    User user = new User("testUser", "pwd");

    List<String> result = steps.createUserAuthorization(user);

    assertThat(result).hasSize(3);
    verify(mockApi, times(3))
        .createAuthorization(
            argThat(
                req ->
                    List.of("ALL").equals(req.getPermissions())
                        && "*".equals(req.getResourceId())
                        && "testUser".equals(req.getUserId())));
  }

  @Test
  void createUserAuthorization_forAllResources_coversProcessDefinitionInstanceAndDecision() {
    when(mockApi.getAuthorizationsByResource(any())).thenReturn(Collections.emptyList());
    when(mockApi.createAuthorization(any()))
        .thenAnswer(
            inv -> {
              AuthorizationRequest req = inv.getArgument(0);
              return "auth-" + req.getResourceType();
            });
    User user = new User("testUser", "pwd");

    List<String> result = steps.createUserAuthorization(user);

    assertThat(result)
        .containsExactlyInAnyOrder(
            "auth-" + ResourceType.PROCESS_DEFINITION.getType(),
            "auth-" + ResourceType.PROCESS_INSTANCE.getType(),
            "auth-" + ResourceType.DECISION_DEFINITION.getType());
  }

  @Test
  void deleteAuthorization_delegatesToApi() {
    steps.deleteAuthorization("authId1");

    verify(mockApi).deleteAuthorization("authId1");
  }

  @Test
  void updateGroupAuthorization_whenAuthorizationFound_callsUpdate() {
    when(mockApi.getProcessDefinitionAuth(
            "group1", "process1", ResourceType.PROCESS_DEFINITION.getType()))
        .thenReturn(List.of(Map.of("id", "existingAuthId")));

    steps.updateGroupAuthorization(
        "group1", "process1", List.of(Permission.READ), ResourceType.PROCESS_DEFINITION);

    verify(mockApi)
        .updateAuthorization(
            eq("existingAuthId"),
            argThat(
                req ->
                    req.getPermissions().contains("READ")
                        && "group1".equals(req.getGroupId())
                        && "process1".equals(req.getResourceId())));
  }

  @Test
  void updateGroupAuthorization_whenNoAuthorizationFound_skipsUpdate() {
    when(mockApi.getProcessDefinitionAuth(any(), any(), any())).thenReturn(Collections.emptyList());

    steps.updateGroupAuthorization(
        "group1", "process1", List.of(Permission.READ), ResourceType.PROCESS_DEFINITION);

    verify(mockApi, never()).updateAuthorization(any(), any());
  }

  @Test
  void updateGroupAuthorizationForProcesses_callsUpdateForEachProcess() {
    when(mockApi.getProcessDefinitionAuth(any(), any(), any()))
        .thenReturn(List.of(Map.of("id", "authId")));

    steps.updateGroupAuthorizationForProcesses(
        "group1",
        List.of("process1", "process2"),
        List.of(Permission.READ),
        ResourceType.PROCESS_DEFINITION);

    verify(mockApi, times(2)).updateAuthorization(any(), any());
  }

  @Test
  void getGroupAuthorization_returnsResultFromApi() {
    List<Map> expected = List.of(Map.of("id", "A1"));
    when(mockApi.getAuthorizationsByParam("groupIdIn", "group1")).thenReturn(expected);

    List<Map> result = steps.getGroupAuthorization("group1");

    assertThat(result).isEqualTo(expected);
  }

  @Test
  void deleteGroupAuthorizations_deletesEachFoundAuthorization() {
    when(mockApi.getAuthorizationsByParam("groupIdIn", "group1"))
        .thenReturn(List.of(Map.of("id", "A1"), Map.of("id", "A2")));

    steps.deleteGroupAuthorizations("group1");

    verify(mockApi).deleteAuthorization("A1");
    verify(mockApi).deleteAuthorization("A2");
  }

  @Test
  void deleteGroupAuthorizations_whenNoneFound_doesNotDelete() {
    when(mockApi.getAuthorizationsByParam("groupIdIn", "group1"))
        .thenReturn(Collections.emptyList());

    steps.deleteGroupAuthorizations("group1");

    verify(mockApi, never()).deleteAuthorization(any());
  }

  @Test
  void deleteUserAuthorizations_buildsCommaJoinedIdsAndDeletesEach() {
    User user1 = new User("user1", "pwd");
    User user2 = new User("user2", "pwd");
    when(mockApi.getAuthorizationsByParam("userIdIn", "user1,user2"))
        .thenReturn(List.of(Map.of("id", "B1"), Map.of("id", "B2")));

    steps.deleteUserAuthorizations(user1, user2);

    verify(mockApi).deleteAuthorization("B1");
    verify(mockApi).deleteAuthorization("B2");
  }

  @Test
  void deleteUserAuthorizations_singleUser_queriesWithLoginOnly() {
    User user = new User("solo", "pwd");
    when(mockApi.getAuthorizationsByParam("userIdIn", "solo"))
        .thenReturn(List.of(Map.of("id", "C1")));

    steps.deleteUserAuthorizations(user);

    verify(mockApi).deleteAuthorization("C1");
  }
}
