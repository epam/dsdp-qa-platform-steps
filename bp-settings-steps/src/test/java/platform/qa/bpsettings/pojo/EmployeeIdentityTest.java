package platform.qa.bpsettings.pojo;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

class EmployeeIdentityTest {

  private final ObjectMapper mapper = new ObjectMapper();

  @Test
  void builder_setsAllFields() {
    EmployeeIdentity identity =
        EmployeeIdentity.builder().pin("1234567890").documentNumber("AB123456").build();

    assertThat(identity.getPin()).isEqualTo("1234567890");
    assertThat(identity.getDocumentNumber()).isEqualTo("AB123456");
  }

  @Test
  void serialize_writesFieldValues() throws Exception {
    JsonNode json =
        mapper.valueToTree(
            EmployeeIdentity.builder().pin("1234567890").documentNumber("AB123456").build());

    assertThat(json.fieldNames()).toIterable().containsExactlyInAnyOrder("pin", "documentNumber");
    assertThat(json.get("pin").asText()).isEqualTo("1234567890");
    assertThat(json.get("documentNumber").asText()).isEqualTo("AB123456");
  }

  @Test
  void equality_isBasedOnValues() {
    EmployeeIdentity a = EmployeeIdentity.builder().pin("1").documentNumber("D").build();
    EmployeeIdentity b = EmployeeIdentity.builder().pin("1").documentNumber("D").build();
    EmployeeIdentity c = EmployeeIdentity.builder().pin("2").documentNumber("D").build();

    assertThat(a).isEqualTo(b).hasSameHashCodeAs(b).isNotEqualTo(c);
  }
}
