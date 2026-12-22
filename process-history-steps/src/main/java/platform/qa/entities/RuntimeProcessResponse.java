package platform.qa.entities;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RuntimeProcessResponse {
  private String processInstanceId;
  private String superProcessInstanceId;
  private String processDefinitionId;
  private String processDefinitionKey;
  private String processDefinitionName;
  private String businessKey;
  private String startTime;
  private String startUserId;
  private StatusModel status;
}
