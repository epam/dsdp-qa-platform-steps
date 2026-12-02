/*
 * Copyright 2026 EPAM Systems.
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
package platform.qa.settings.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import platform.qa.entities.Service;
import platform.qa.entities.User;
import platform.qa.settings.pojo.request.Address;
import platform.qa.settings.pojo.request.DeactivationReason;
import platform.qa.settings.pojo.request.OtpData;

class UserSettingsChannelsApiTest {

  private UserSettingsChannelsApi api;

  @BeforeEach
  void setUp() {
    Service mockService = mock(Service.class);
    User mockUser = mock(User.class);

    when(mockService.getUrl()).thenReturn("https://user-settings.example.com");
    when(mockService.getUser()).thenReturn(mockUser);
    when(mockUser.getToken()).thenReturn("test-access-token");

    api = new UserSettingsChannelsApi(mockService);
  }

  private RequestSpecification stubRequestChain() {
    RequestSpecification rs = mock(RequestSpecification.class);
    when(rs.spec(any())).thenReturn(rs);
    when(rs.basePath(anyString())).thenReturn(rs);
    when(rs.body(any(Object.class))).thenReturn(rs);
    when(rs.post()).thenReturn(mock(Response.class));
    return rs;
  }

  // =========================================================
  // activate(String channelType, OtpData otpData)
  // =========================================================

  @Test
  @DisplayName("activate(String, OtpData) should return non-null Response")
  void activate_WithStringChannelTypeAndOtpData_ShouldReturnResponse() {
    try (MockedStatic<io.restassured.RestAssured> mocked =
        mockStatic(io.restassured.RestAssured.class)) {

      RequestSpecification rs = stubRequestChain();
      mocked.when(io.restassured.RestAssured::given).thenReturn(rs);

      Response result = api.activate("email", new OtpData("user@example.com", "123456"));

      assertThat(result).isNotNull();
    }
  }

  @ParameterizedTest
  @ValueSource(strings = {"email", "inbox", "diia", "custom-channel"})
  @DisplayName("activate(String, OtpData) should embed the channelType in basePath")
  void activate_WithStringChannelType_ShouldUseCorrectBasePath(String channelType) {
    try (MockedStatic<io.restassured.RestAssured> mocked =
        mockStatic(io.restassured.RestAssured.class)) {

      RequestSpecification rs = stubRequestChain();
      mocked.when(io.restassured.RestAssured::given).thenReturn(rs);

      ArgumentCaptor<String> pathCaptor = ArgumentCaptor.forClass(String.class);

      api.activate(channelType, new OtpData("user@example.com", "123456"));

      verify(rs).basePath(pathCaptor.capture());
      assertThat(pathCaptor.getValue())
          .isEqualTo(String.format(UserSettingsChannelsApi.ACTIVATE_PATH, channelType));
    }
  }

  @Test
  @DisplayName("activate(String, OtpData) should send OtpData as request body")
  void activate_WithStringChannelType_ShouldSendOtpDataAsBody() {
    try (MockedStatic<io.restassured.RestAssured> mocked =
        mockStatic(io.restassured.RestAssured.class)) {

      RequestSpecification rs = stubRequestChain();
      mocked.when(io.restassured.RestAssured::given).thenReturn(rs);

      OtpData otpData = new OtpData("user@example.com", "123456");
      api.activate("email", otpData);

      verify(rs).body(otpData);
    }
  }

  @Test
  @DisplayName("activate(String, OtpData) should format channelType null as literal 'null' in path")
  void activate_WithNullStringChannelType_ShouldFormatPathWithNullLiteral() {
    try (MockedStatic<io.restassured.RestAssured> mocked =
        mockStatic(io.restassured.RestAssured.class)) {

      RequestSpecification rs = stubRequestChain();
      mocked.when(io.restassured.RestAssured::given).thenReturn(rs);

      ArgumentCaptor<String> pathCaptor = ArgumentCaptor.forClass(String.class);

      api.activate((String) null, new OtpData("user@example.com", "123456"));

      verify(rs).basePath(pathCaptor.capture());
      assertThat(pathCaptor.getValue()).contains("null");
    }
  }

  // =========================================================
  // deactivate(DeactivationReason, String channelType)
  // =========================================================

  @Test
  @DisplayName("deactivate(DeactivationReason, String) should return non-null Response")
  void deactivate_WithStringChannelType_ShouldReturnResponse() {
    try (MockedStatic<io.restassured.RestAssured> mocked =
        mockStatic(io.restassured.RestAssured.class)) {

      RequestSpecification rs = stubRequestChain();
      mocked.when(io.restassured.RestAssured::given).thenReturn(rs);

      Response result = api.deactivate(DeactivationReason.of("USER_REQUEST"), "email");

      assertThat(result).isNotNull();
    }
  }

  @ParameterizedTest
  @ValueSource(strings = {"email", "inbox", "diia", "custom-channel"})
  @DisplayName("deactivate(DeactivationReason, String) should embed the channelType in basePath")
  void deactivate_WithStringChannelType_ShouldUseCorrectBasePath(String channelType) {
    try (MockedStatic<io.restassured.RestAssured> mocked =
        mockStatic(io.restassured.RestAssured.class)) {

      RequestSpecification rs = stubRequestChain();
      mocked.when(io.restassured.RestAssured::given).thenReturn(rs);

      ArgumentCaptor<String> pathCaptor = ArgumentCaptor.forClass(String.class);

      api.deactivate(DeactivationReason.of("USER_REQUEST"), channelType);

      verify(rs).basePath(pathCaptor.capture());
      assertThat(pathCaptor.getValue())
          .isEqualTo(String.format(UserSettingsChannelsApi.DEACTIVATE_PATH, channelType));
    }
  }

  @Test
  @DisplayName("deactivate(DeactivationReason, String) should send DeactivationReason as request body")
  void deactivate_WithStringChannelType_ShouldSendDeactivationReasonAsBody() {
    try (MockedStatic<io.restassured.RestAssured> mocked =
        mockStatic(io.restassured.RestAssured.class)) {

      RequestSpecification rs = stubRequestChain();
      mocked.when(io.restassured.RestAssured::given).thenReturn(rs);

      DeactivationReason reason = DeactivationReason.of("USER_REQUEST");
      api.deactivate(reason, "email");

      verify(rs).body(reason);
    }
  }

  @Test
  @DisplayName("deactivate(DeactivationReason, String) should format channelType null as literal 'null' in path")
  void deactivate_WithNullStringChannelType_ShouldFormatPathWithNullLiteral() {
    try (MockedStatic<io.restassured.RestAssured> mocked =
        mockStatic(io.restassured.RestAssured.class)) {

      RequestSpecification rs = stubRequestChain();
      mocked.when(io.restassured.RestAssured::given).thenReturn(rs);

      ArgumentCaptor<String> pathCaptor = ArgumentCaptor.forClass(String.class);

      api.deactivate(DeactivationReason.of("USER_REQUEST"), (String) null);

      verify(rs).basePath(pathCaptor.capture());
      assertThat(pathCaptor.getValue()).contains("null");
    }
  }

  // =========================================================
  // verify(String channelType, Address address)
  // =========================================================

  @Test
  @DisplayName("verify(String, Address) should return non-null Response")
  void verify_WithStringChannelTypeAndAddress_ShouldReturnResponse() {
    try (MockedStatic<io.restassured.RestAssured> mocked =
        mockStatic(io.restassured.RestAssured.class)) {

      RequestSpecification rs = stubRequestChain();
      mocked.when(io.restassured.RestAssured::given).thenReturn(rs);

      Response result = api.verify("email", Address.of("user@example.com"));

      assertThat(result).isNotNull();
    }
  }

  @ParameterizedTest
  @ValueSource(strings = {"email", "inbox", "diia", "custom-channel"})
  @DisplayName("verify(String, Address) should embed the channelType in basePath")
  void verify_WithStringChannelType_ShouldUseCorrectBasePath(String channelType) {
    try (MockedStatic<io.restassured.RestAssured> mocked =
        mockStatic(io.restassured.RestAssured.class)) {

      RequestSpecification rs = stubRequestChain();
      mocked.when(io.restassured.RestAssured::given).thenReturn(rs);

      ArgumentCaptor<String> pathCaptor = ArgumentCaptor.forClass(String.class);

      api.verify(channelType, Address.of("user@example.com"));

      verify(rs).basePath(pathCaptor.capture());
      assertThat(pathCaptor.getValue())
          .isEqualTo(String.format(UserSettingsChannelsApi.VERIFY_PATH, channelType));
    }
  }

  @Test
  @DisplayName("verify(String, Address) should send Address as request body")
  void verify_WithStringChannelType_ShouldSendAddressAsBody() {
    try (MockedStatic<io.restassured.RestAssured> mocked =
        mockStatic(io.restassured.RestAssured.class)) {

      RequestSpecification rs = stubRequestChain();
      mocked.when(io.restassured.RestAssured::given).thenReturn(rs);

      Address address = Address.of("user@example.com");
      api.verify("email", address);

      verify(rs).body(address);
    }
  }

  @Test
  @DisplayName("verify(String, Address) should format channelType null as literal 'null' in path")
  void verify_WithNullStringChannelType_ShouldFormatPathWithNullLiteral() {
    try (MockedStatic<io.restassured.RestAssured> mocked =
        mockStatic(io.restassured.RestAssured.class)) {

      RequestSpecification rs = stubRequestChain();
      mocked.when(io.restassured.RestAssured::given).thenReturn(rs);

      ArgumentCaptor<String> pathCaptor = ArgumentCaptor.forClass(String.class);

      api.verify((String) null, Address.of("user@example.com"));

      verify(rs).basePath(pathCaptor.capture());
      assertThat(pathCaptor.getValue()).contains("null");
    }
  }
}
