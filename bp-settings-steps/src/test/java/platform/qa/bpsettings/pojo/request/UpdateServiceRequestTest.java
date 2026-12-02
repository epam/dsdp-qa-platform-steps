package platform.qa.bpsettings.pojo.request;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

class UpdateServiceRequestTest {

  @Test
  void constructorBuilderAndAccessors() {
    UpdateServiceRequest request = new UpdateServiceRequest("2025-01-01", "2025-02-01");

    assertThat(request.getStartDate()).isEqualTo("2025-01-01");
    assertThat(request.getEndDate()).isEqualTo("2025-02-01");
    assertThat(request)
        .isEqualTo(
            UpdateServiceRequest.builder().startDate("2025-01-01").endDate("2025-02-01").build());
    assertThat(request.toString()).contains("2025-02-01");
  }

  @Test
  void serialize_writesFieldValues() {
    JsonNode json =
        new ObjectMapper()
            .valueToTree(
                UpdateServiceRequest.builder().startDate("2025-01-01").endDate("2025-02-01").build());

    assertThat(json.get("startDate").asText()).isEqualTo("2025-01-01");
    assertThat(json.get("endDate").asText()).isEqualTo("2025-02-01");
  }
}
