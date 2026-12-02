package platform.qa.bpsettings.pojo.response;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import org.junit.jupiter.api.Test;
import platform.qa.bpsettings.pojo.ServiceDto;

class EmployeeLookupResponseTest {

  private final ObjectMapper mapper = new ObjectMapper();

  @Test
  void deserialize_mapsAllFields() throws Exception {
    EmployeeLookupResponse response =
        mapper.readValue(
            """
            {"id":"E1","employeePin":"1234567890","documentNumber":"AB123456",
             "employeeFullName":"Jane Roe","updatedAt":"2025-06-01T10:15:30",
             "lastUpdatedByName":"Admin User","version":4,
             "services":[{"serviceId":"S1","serviceName":"Name 1","enabled":true}]}
            """,
            EmployeeLookupResponse.class);

    assertThat(response.getId()).isEqualTo("E1");
    assertThat(response.getEmployeePin()).isEqualTo("1234567890");
    assertThat(response.getDocumentNumber()).isEqualTo("AB123456");
    assertThat(response.getEmployeeFullName()).isEqualTo("Jane Roe");
    assertThat(response.getUpdatedAt()).isEqualTo("2025-06-01T10:15:30");
    assertThat(response.getLastUpdatedByName()).isEqualTo("Admin User");
    assertThat(response.getVersion()).isEqualTo(4L);
    assertThat(response.getServices())
        .singleElement()
        .satisfies(
            s -> {
              assertThat(s.getServiceId()).isEqualTo("S1");
              assertThat(s.getServiceName()).isEqualTo("Name 1");
              assertThat(s.isEnabled()).isTrue();
            });
  }

  @Test
  void allArgsConstructor_setsAllFields() {
    List<ServiceDto> services = List.of(ServiceDto.builder().serviceId("S2").build());

    EmployeeLookupResponse response =
        new EmployeeLookupResponse(
            "E2", "111", "DOC", "Full Name", "2025-07-01T00:00:00", "Updater", services, 9L);

    assertThat(response.getId()).isEqualTo("E2");
    assertThat(response.getEmployeePin()).isEqualTo("111");
    assertThat(response.getDocumentNumber()).isEqualTo("DOC");
    assertThat(response.getEmployeeFullName()).isEqualTo("Full Name");
    assertThat(response.getUpdatedAt()).isEqualTo("2025-07-01T00:00:00");
    assertThat(response.getLastUpdatedByName()).isEqualTo("Updater");
    assertThat(response.getServices()).isEqualTo(services);
    assertThat(response.getVersion()).isEqualTo(9L);
  }
}
