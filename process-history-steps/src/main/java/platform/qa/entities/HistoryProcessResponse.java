package platform.qa.entities;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HistoryProcessResponse {

  private String processInstanceId;
  private String superProcessInstanceId;
  private String processDefinitionId;
  private String processDefinitionKey;
  private String processDefinitionName;
  private String businessKey;
  private String startTime;
  private String endTime;
  private String startUserId;
  private String excerptId;
  private StatusModel status;
}
