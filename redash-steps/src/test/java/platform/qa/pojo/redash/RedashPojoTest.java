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

package platform.qa.pojo.redash;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class RedashPojoTest {

  // ======================================================================
  // CreateDashboardRequest
  // ======================================================================

  @Test
  void createDashboardRequest_allArgsConstructor_setsName() {
    CreateDashboardRequest req = new CreateDashboardRequest("MyDash");
    assertThat(req.getName()).isEqualTo("MyDash");
  }

  @Test
  void createDashboardRequest_builder_setsName() {
    CreateDashboardRequest req = CreateDashboardRequest.builder().name("Dash2").build();
    assertThat(req.getName()).isEqualTo("Dash2");
  }

  @Test
  void createDashboardRequest_noArgsConstructor_nameIsNull() {
    assertThat(new CreateDashboardRequest().getName()).isNull();
  }

  @Test
  void createDashboardRequest_equals_sameNameIsEqual() {
    assertThat(new CreateDashboardRequest("X")).isEqualTo(new CreateDashboardRequest("X"));
  }

  // ======================================================================
  // CreateRoleRequest
  // ======================================================================

  @Test
  void createRoleRequest_allArgsConstructor_setsUserId() {
    assertThat(new CreateRoleRequest(42).getUserId()).isEqualTo(42);
  }

  @Test
  void createRoleRequest_noArgsConstructor_userIdIsZero() {
    assertThat(new CreateRoleRequest().getUserId()).isZero();
  }

  @Test
  void createRoleRequest_setter_updatesUserId() {
    CreateRoleRequest req = new CreateRoleRequest();
    req.setUserId(7);
    assertThat(req.getUserId()).isEqualTo(7);
  }

  // ======================================================================
  // CreateTextboxRequest
  // ======================================================================

  @Test
  void createTextboxRequest_getRequest_setsText() {
    assertThat(CreateTextboxRequest.getRequest("MyText", 10).getText()).isEqualTo("MyText");
  }

  @Test
  void createTextboxRequest_getRequest_setsDashboardId() {
    assertThat(CreateTextboxRequest.getRequest("t", 5).getDashboard_id()).isEqualTo(5);
  }

  @Test
  void createTextboxRequest_getRequest_setsWidthOne() {
    assertThat(CreateTextboxRequest.getRequest("t", 1).getWidth()).isEqualTo(1);
  }

  @Test
  void createTextboxRequest_getRequest_setsPositiveTimestampId() {
    long before = System.currentTimeMillis();
    long id = CreateTextboxRequest.getRequest("t", 1).getId();
    long after = System.currentTimeMillis();
    assertThat(id).isBetween(before, after);
  }

  @Test
  void createTextboxRequest_getRequest_setsNonNullOptions() {
    assertThat(CreateTextboxRequest.getRequest("t", 1).getOptions()).isNotNull();
  }

  @Test
  void createTextboxRequest_getRequest_visualizationIdIsNull() {
    assertThat(CreateTextboxRequest.getRequest("t", 1).getVisualization_id()).isNull();
  }

  // ======================================================================
  // PublishDashboardRequest
  // ======================================================================

  @Test
  void publishDashboardRequest_allArgsConstructor_setsAllFields() {
    PublishDashboardRequest req = new PublishDashboardRequest(5, "Dashboard", false);
    assertThat(req.getSlug()).isEqualTo(5);
    assertThat(req.getName()).isEqualTo("Dashboard");
    assertThat(req.isDraft()).isFalse();
  }

  @Test
  void publishDashboardRequest_builder_isDraftTrue() {
    PublishDashboardRequest req =
        PublishDashboardRequest.builder().slug(3).name("Test").isDraft(true).build();
    assertThat(req.isDraft()).isTrue();
  }

  @Test
  void publishDashboardRequest_noArgsConstructor_defaultValues() {
    PublishDashboardRequest req = new PublishDashboardRequest();
    assertThat(req.getSlug()).isZero();
    assertThat(req.getName()).isNull();
    assertThat(req.isDraft()).isFalse();
  }

  // ======================================================================
  // RedashUser
  // ======================================================================

  @Test
  void redashUser_allArgsConstructor_setsAllFields() {
    RedashUser user = new RedashUser(1, "Alice", "alice@test.com", "token-abc");
    assertThat(user.getId()).isEqualTo(1);
    assertThat(user.getName()).isEqualTo("Alice");
    assertThat(user.getEmail()).isEqualTo("alice@test.com");
    assertThat(user.getToken()).isEqualTo("token-abc");
  }

  @Test
  void redashUser_setters_updateFields() {
    RedashUser user = new RedashUser();
    user.setId(7);
    user.setToken("new-token");
    assertThat(user.getId()).isEqualTo(7);
    assertThat(user.getToken()).isEqualTo("new-token");
  }

  @Test
  void redashUser_equals_sameDataIsEqual() {
    assertThat(new RedashUser(1, "A", "a@b.com", "t"))
        .isEqualTo(new RedashUser(1, "A", "a@b.com", "t"));
  }

  // ======================================================================
  // RedashUserPassword
  // ======================================================================

  @Test
  void redashUserPassword_allArgsConstructor_setsPassword() {
    String string = UUID.randomUUID().toString();
    assertThat(new RedashUserPassword(string).getPassword()).isEqualTo(string);
  }

  @Test
  void redashUserPassword_noArgsConstructor_passwordIsNull() {
    assertThat(new RedashUserPassword().getPassword()).isNull();
  }

  @Test
  void redashUserPassword_setter_updatesPassword() {
    RedashUserPassword pwd = new RedashUserPassword();
    String string = UUID.randomUUID().toString();
    pwd.setPassword(string);
    assertThat(pwd.getPassword()).isEqualTo(string);
  }

  // ======================================================================
  // TextboxOptions
  // ======================================================================

  @Test
  void textboxOptions_getTextBoxOptions_isHiddenFalse() {
    assertThat(TextboxOptions.getTextBoxOptions().isHidden()).isFalse();
  }

  @Test
  void textboxOptions_getTextBoxOptions_positionIsNotNull() {
    assertThat(TextboxOptions.getTextBoxOptions().getPosition()).isNotNull();
  }

  @Test
  void textboxOptions_getTextBoxOptions_parameterMappingsIsNull() {
    assertThat(TextboxOptions.getTextBoxOptions().getParameterMappings()).isNull();
  }

  // ======================================================================
  // TextboxPosition
  // ======================================================================

  @Test
  void textboxPosition_getTextBoxPosition_setsDefaultValues() {
    TextboxPosition pos = TextboxPosition.getTextBoxPosition();
    assertThat(pos.getSizeX()).isEqualTo(3);
    assertThat(pos.getSizeY()).isEqualTo(3);
    assertThat(pos.getMinSizeX()).isEqualTo(1);
    assertThat(pos.getMinSizeY()).isEqualTo(1);
    assertThat(pos.getMaxSizeX()).isEqualTo(1000);
    assertThat(pos.getMaxSizeY()).isEqualTo(6);
    assertThat(pos.getCol()).isZero();
    assertThat(pos.getRow()).isZero();
    assertThat(pos.isAutoHeight()).isFalse();
  }

  @Test
  void textboxPosition_builder_setsCustomValues() {
    TextboxPosition pos = TextboxPosition.builder().sizeX(5).sizeY(2).col(1).row(3).build();
    assertThat(pos.getSizeX()).isEqualTo(5);
    assertThat(pos.getSizeY()).isEqualTo(2);
    assertThat(pos.getCol()).isEqualTo(1);
    assertThat(pos.getRow()).isEqualTo(3);
  }
}
