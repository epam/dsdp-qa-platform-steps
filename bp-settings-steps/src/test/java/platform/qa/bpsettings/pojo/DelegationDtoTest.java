package platform.qa.bpsettings.pojo;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import org.junit.jupiter.api.Test;

class DelegationDtoTest {

  private final ObjectMapper mapper = new ObjectMapper();

  @Test
  void builder_setsAllFields() {
    ServiceDto service = ServiceDto.builder().serviceId("S1").enabled(true).build();

    DelegationDto dto =
        DelegationDto.builder()
            .id("D1")
            .employeePin("1234567890")
            .employeeFullName("John Doe")
            .documentNumber("AB123456")
            .services(List.of(service))
            .lastUpdatedByName("Admin User")
            .updatedAt("2025-06-01T10:15:30")
            .version(2L)
            .build();

    assertThat(dto.getId()).isEqualTo("D1");
    assertThat(dto.getEmployeePin()).isEqualTo("1234567890");
    assertThat(dto.getEmployeeFullName()).isEqualTo("John Doe");
    assertThat(dto.getDocumentNumber()).isEqualTo("AB123456");
    assertThat(dto.getServices()).containsExactly(service);
    assertThat(dto.getLastUpdatedByName()).isEqualTo("Admin User");
    assertThat(dto.getUpdatedAt()).isEqualTo("2025-06-01T10:15:30");
    assertThat(dto.getVersion()).isEqualTo(2L);
  }

  @Test
  void deserialize_mapsAllFields() throws Exception {
    DelegationDto dto =
        mapper.readValue(
            """
            {"id":"D2","employeePin":"0987654321","employeeFullName":"Jane Roe",
             "documentNumber":"CD654321","lastUpdatedByName":"Other Admin",
             "updatedAt":"2025-07-02T11:00:00","version":5,
             "services":[{"serviceId":"S2","serviceName":"Name 2"}]}
            """,
            DelegationDto.class);

    assertThat(dto.getId()).isEqualTo("D2");
    assertThat(dto.getEmployeePin()).isEqualTo("0987654321");
    assertThat(dto.getEmployeeFullName()).isEqualTo("Jane Roe");
    assertThat(dto.getDocumentNumber()).isEqualTo("CD654321");
    assertThat(dto.getLastUpdatedByName()).isEqualTo("Other Admin");
    assertThat(dto.getUpdatedAt()).isEqualTo("2025-07-02T11:00:00");
    assertThat(dto.getVersion()).isEqualTo(5L);
    assertThat(dto.getServices()).extracting(ServiceDto::getServiceName).containsExactly("Name 2");
  }

  @Test
  void roundTrip_preservesEquality() throws Exception {
    DelegationDto dto =
        DelegationDto.builder()
            .id("D3")
            .employeePin("111")
            .employeeFullName("Name")
            .documentNumber("DOC")
            .services(List.of(ServiceDto.builder().serviceId("S3").build()))
            .lastUpdatedByName("Updater")
            .updatedAt("2025-08-03T12:00:00")
            .version(7L)
            .build();

    DelegationDto copy = mapper.readValue(mapper.writeValueAsString(dto), DelegationDto.class);

    assertThat(copy).isEqualTo(dto).hasSameHashCodeAs(dto);
  }
}
