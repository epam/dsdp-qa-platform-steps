package platform.qa.bpsettings.pojo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ServiceDto {
  private String serviceId;
  private String serviceName;
  private String serviceDescription;
  private boolean enabled;
  private String startDate;
  private String endDate;
}
