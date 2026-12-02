package platform.qa.bpsettings.pojo.response;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import platform.qa.bpsettings.pojo.ServiceDto;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EmployeeLookupResponse {
  private String id;
  private String employeePin;
  private String documentNumber;
  private String employeeFullName;
  private String updatedAt;
  private String lastUpdatedByName;
  private List<ServiceDto> services;
  private Long version;
}
