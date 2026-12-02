package platform.qa.usermanagement.pojo.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.Data;

@Data
public class ApplicationResponse {
  @JsonProperty("id")
  private String id;

  @JsonProperty("status")
  private String status;

  @JsonProperty("steps")
  private List<StepInfo> steps;

  @JsonProperty("pollInitialDelay")
  private Long pollInitialDelay;

  @JsonProperty("pollMaxDelay")
  private Long pollMaxDelay;

  @Data
  public static class StepInfo {
    @JsonProperty("id")
    private String id;

    @JsonProperty("type")
    private String type;

    @JsonProperty("status")
    private String status;
}
}

