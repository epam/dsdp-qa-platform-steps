package platform.qa.registry.management.steps;

import static platform.qa.registry.management.enumeration.Urls.GET_BP_CONTENT_FROM_MASTER_VERSION;
import static platform.qa.registry.management.enumeration.Urls.GET_BP_LIST_FROM_MATER_VERSION;

import com.fasterxml.jackson.core.type.TypeReference;
import org.apache.http.HttpStatus;
import platform.qa.entities.Service;
import platform.qa.registry.management.dto.response.ValidationErrorResponse;
import platform.qa.registry.management.steps.api.BaseStep;
import platform.qa.rest.client.impl.RestClientProxy;

public class MasterBusinessProcessNegativeApiSteps extends BaseStep {

  public MasterBusinessProcessNegativeApiSteps(Service service) {
    super(service);
  }

  public ValidationErrorResponse getBusinessProcessContentUnauthorized(String bpName) {
    return new RestClientProxy(service)
        .negativeRequest()
        .get(
            GET_BP_CONTENT_FROM_MASTER_VERSION.getUrl().replace(BP_NAME, bpName),
            null,
            new TypeReference<ValidationErrorResponse>() {}.getType(),
            HttpStatus.SC_UNAUTHORIZED);
  }

  public ValidationErrorResponse getBusinessProcessContentNotFound(String bpName) {
    return new RestClientProxy(service)
        .positiveRequest()
        .get(
            GET_BP_CONTENT_FROM_MASTER_VERSION.getUrl().replace(BP_NAME, bpName),
            null,
            new TypeReference<ValidationErrorResponse>() {}.getType(),
            HttpStatus.SC_NOT_FOUND);
  }

  public ValidationErrorResponse getListBusinessProcessContentUnauthorized() {
    return new RestClientProxy(service)
        .negativeRequest()
        .get(
            GET_BP_LIST_FROM_MATER_VERSION.getUrl(),
            null,
            new TypeReference<ValidationErrorResponse>() {}.getType(),
            HttpStatus.SC_UNAUTHORIZED);
  }
}
