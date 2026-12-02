package platform.qa.pojo.request;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

@Data
@Builder
public class ExcerptsRequest {
  private String recordId;
  private String excerptType;
  private Map<String, Object> excerptInputData;
  private boolean requiresSystemSignature;
  private String excerptLanguage;
}
