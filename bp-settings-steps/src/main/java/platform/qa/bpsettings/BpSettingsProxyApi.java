package platform.qa.bpsettings;

import static platform.qa.bpsettings.constants.Constants.*;

import platform.qa.entities.Service;

public class BpSettingsProxyApi extends BpSettingsBaseApi {

  public BpSettingsProxyApi(Service bpSettingsProxy) {
    super();
    requestSpecBuilder
        .setBaseUri(bpSettingsProxy.getUrl() + "user-process-management/api")
        .addHeader(X_ACCESS_TOKEN_HEADER, bpSettingsProxy.getUser().getToken());
  }

  public BpSettingsProxyApi(String baseUri) {
    super();
    requestSpecBuilder.setBaseUri(baseUri + "user-process-management/api");
  }
}
