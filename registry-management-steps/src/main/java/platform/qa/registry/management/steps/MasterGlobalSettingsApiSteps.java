package platform.qa.registry.management.steps;

import static platform.qa.registry.management.enumeration.Urls.GET_GLOBAL_SETTINGS;

import com.fasterxml.jackson.core.type.TypeReference;
import org.apache.http.HttpStatus;
import platform.qa.entities.Service;
import platform.qa.registry.management.dto.response.GlobalSettings;
import platform.qa.registry.management.dto.response.ValidationErrorResponse;
import platform.qa.registry.management.steps.api.BaseStep;
import platform.qa.rest.client.impl.RestClientProxy;

public class MasterGlobalSettingsApiSteps extends BaseStep {

  public MasterGlobalSettingsApiSteps(Service service) {
    super(service);
  }

  public GlobalSettings getGlobalSettings() {
    return new RestClientProxy(service)
        .positiveRequest()
        .get(
            GET_GLOBAL_SETTINGS.getUrl(),
            null,
            new TypeReference<GlobalSettings>() {}.getType(),
            HttpStatus.SC_OK);
  }

  public ValidationErrorResponse getMasterGlobalSettingsUnauthorized() {
    return new RestClientProxy(service)
        .negativeRequest()
        .get(
            GET_GLOBAL_SETTINGS.getUrl(),
            null,
            new TypeReference<ValidationErrorResponse>() {}.getType(),
            HttpStatus.SC_UNAUTHORIZED);
  }
}
