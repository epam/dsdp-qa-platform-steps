package platform.qa.bpsettings.pojo;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DelegationDto {
  private String id;
  private String employeePin;
  private String employeeFullName;
  private String documentNumber;
  private List<ServiceDto> services;
  private String lastUpdatedByName;
  private String updatedAt;
  private Long version;
}
