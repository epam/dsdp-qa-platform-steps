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

package platform.qa.clients;

import static org.assertj.core.api.Assertions.assertThat;

import io.restassured.specification.FilterableRequestSpecification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import platform.qa.entities.Service;
import platform.qa.pojo.redash.RedashUser;

class RedashClientTest {

  private Service service;

  @BeforeEach
  void setup() {
    service = new Service("http://redash-host/api/", "service-token");
  }

  @Test
  void constructorWithService_setsService() {
    RedashClient client = new RedashClient(service);
    assertThat(client.getService()).isSameAs(service);
  }

  @Test
  void constructorWithService_requestSpecIsNull() {
    RedashClient client = new RedashClient(service);
    assertThat(client.getRequestSpec()).isNull();
  }

  @Test
  void constructorWithServiceAndUser_setsService() {
    RedashUser redashUser = new RedashUser();
    redashUser.setToken("user-token");
    RedashClient client = new RedashClient(service, redashUser);
    assertThat(client.getService()).isSameAs(service);
  }

  @Test
  void constructorWithServiceAndUser_buildsRequestSpec() {
    RedashUser redashUser = new RedashUser();
    redashUser.setToken("user-token");
    RedashClient client = new RedashClient(service, redashUser);
    assertThat(client.getRequestSpec()).isNotNull();
  }

  @Test
  void constructorWithServiceAndUser_requestSpecHasAuthorizationHeader() {
    RedashUser redashUser = new RedashUser();
    redashUser.setToken("user-token-xyz");
    RedashClient client = new RedashClient(service, redashUser);

    FilterableRequestSpecification spec = (FilterableRequestSpecification) client.getRequestSpec();
    assertThat(spec.getHeaders().getValue("Authorization")).isEqualTo("user-token-xyz");
  }

  @Test
  void getRequestSpecification_returnsNonNull() {
    RedashClient client = new RedashClient(service);
    assertThat(client.getRequestSpecification(service)).isNotNull();
  }

  @Test
  void getRequestSpecification_usesServiceBaseUri() {
    RedashClient client = new RedashClient(service);
    FilterableRequestSpecification spec =
        (FilterableRequestSpecification) client.getRequestSpecification(service);
    assertThat(spec.getBaseUri()).isEqualTo("http://redash-host/api/");
  }

  @Test
  void getRequestSpecification_includesAuthorizationHeader() {
    RedashClient client = new RedashClient(service);
    FilterableRequestSpecification spec =
        (FilterableRequestSpecification) client.getRequestSpecification(service);
    assertThat(spec.getHeaders().getValue("Authorization")).isEqualTo("service-token");
  }
}
