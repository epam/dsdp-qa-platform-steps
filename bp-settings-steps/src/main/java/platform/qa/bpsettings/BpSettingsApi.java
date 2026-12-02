package platform.qa.bpsettings;

import static platform.qa.bpsettings.constants.Constants.*;

import platform.qa.entities.Service;

public class BpSettingsApi extends BpSettingsBaseApi {

  public BpSettingsApi(Service bpSettings) {
    super();
    requestSpecBuilder
        .setBaseUri(bpSettings.getUrl() + "api")
        .addHeader(X_ACCESS_TOKEN_HEADER, bpSettings.getUser().getToken());
  }

  public BpSettingsApi(String baseUri) {
    super();
    requestSpecBuilder.setBaseUri(baseUri + "api");
  }
}
