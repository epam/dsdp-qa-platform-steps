package platform.qa.bpsettings.pojo;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

class ServiceDtoTest {

  private final ObjectMapper mapper = new ObjectMapper();

  @Test
  void builder_setsAllFields() {
    ServiceDto dto =
        ServiceDto.builder()
            .serviceId("S1")
            .serviceName("Service name")
            .serviceDescription("Service description")
            .enabled(true)
            .startDate("2025-01-01")
            .endDate("2025-12-31")
            .build();

    assertThat(dto.getServiceId()).isEqualTo("S1");
    assertThat(dto.getServiceName()).isEqualTo("Service name");
    assertThat(dto.getServiceDescription()).isEqualTo("Service description");
    assertThat(dto.isEnabled()).isTrue();
    assertThat(dto.getStartDate()).isEqualTo("2025-01-01");
    assertThat(dto.getEndDate()).isEqualTo("2025-12-31");
  }

  @Test
  void deserialize_mapsAllFields() throws Exception {
    ServiceDto dto =
        mapper.readValue(
            """
            {"serviceId":"S2","serviceName":"Name 2","serviceDescription":"Desc 2",
             "enabled":true,"startDate":"2025-02-01","endDate":"2025-03-01"}
            """,
            ServiceDto.class);

    assertThat(dto.getServiceId()).isEqualTo("S2");
    assertThat(dto.getServiceName()).isEqualTo("Name 2");
    assertThat(dto.getServiceDescription()).isEqualTo("Desc 2");
    assertThat(dto.isEnabled()).isTrue();
    assertThat(dto.getStartDate()).isEqualTo("2025-02-01");
    assertThat(dto.getEndDate()).isEqualTo("2025-03-01");
  }

  @Test
  void roundTrip_preservesEquality() throws Exception {
    ServiceDto dto = new ServiceDto("S3", "Name 3", "Desc 3", true, "2025-04-01", "2025-05-01");

    ServiceDto copy = mapper.readValue(mapper.writeValueAsString(dto), ServiceDto.class);

    assertThat(copy).isEqualTo(dto).hasSameHashCodeAs(dto);
  }
}
