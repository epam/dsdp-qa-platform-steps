package platform.qa.bpsettings;

import static com.github.tomakehurst.wiremock.client.WireMock.*;

import org.junit.jupiter.api.Test;
import platform.qa.entities.Service;
import platform.qa.entities.User;

class BpSettingsApiTest extends BpSettingsBaseApiContract {

  @Override
  protected String basePath() {
    return "/api";
  }

  @Override
  protected BpSettingsBaseApi createApi(String baseUrl) {
    User user = new User("user", "pwd");
    user.setToken(TOKEN);
    return new BpSettingsApi(new Service(baseUrl, user));
  }

  @Test
  void stringConstructor_usesApiPrefixAndOmitsAccessToken() {
    stubFor(get(urlPathEqualTo("/api/delegations")).willReturn(okJson("{}")));

    new BpSettingsApi("http://localhost:" + wireMock.port() + "/").getDelegations(200);

    verify(
        getRequestedFor(urlPathEqualTo("/api/delegations"))
            .withoutHeader("X-Access-Token"));
  }
}
