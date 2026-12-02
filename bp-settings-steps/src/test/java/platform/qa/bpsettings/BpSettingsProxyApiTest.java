package platform.qa.bpsettings;

import static com.github.tomakehurst.wiremock.client.WireMock.*;

import org.junit.jupiter.api.Test;
import platform.qa.entities.Service;
import platform.qa.entities.User;

class BpSettingsProxyApiTest extends BpSettingsBaseApiContract {

  @Override
  protected String basePath() {
    return "/user-process-management/api";
  }

  @Override
  protected BpSettingsBaseApi createApi(String baseUrl) {
    User user = new User("user", "pwd");
    user.setToken(TOKEN);
    return new BpSettingsProxyApi(new Service(baseUrl, user));
  }

  @Test
  void stringConstructor_usesProxyPrefixAndOmitsAccessToken() {
    stubFor(
        get(urlPathEqualTo("/user-process-management/api/delegations")).willReturn(okJson("{}")));

    new BpSettingsProxyApi("http://localhost:" + wireMock.port() + "/").getDelegations(200);

    verify(
        getRequestedFor(urlPathEqualTo("/user-process-management/api/delegations"))
            .withoutHeader("X-Access-Token"));
  }
}
