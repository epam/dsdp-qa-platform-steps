package platform.qa.bpsettings.pojo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class EmployeeIdentity {
  private String pin;
  private String documentNumber;
}
