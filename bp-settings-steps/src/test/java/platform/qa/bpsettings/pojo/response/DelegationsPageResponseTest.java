package platform.qa.bpsettings.pojo.response;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import platform.qa.bpsettings.pojo.DelegationDto;

class DelegationsPageResponseTest {

  private final ObjectMapper mapper = new ObjectMapper();

  @Test
  void deserialize_mapsAllFields() throws Exception {
    DelegationsPageResponse page =
        mapper.readValue(
            """
            {"content":[{"id":"D1"},{"id":"D2"}],"totalElements":42,"totalPages":5,
             "number":3,"size":10,"numberOfElements":2,
             "first":false,"last":true,"empty":false,"hasContent":true}
            """,
            DelegationsPageResponse.class);

    assertThat(page.getContent()).extracting(DelegationDto::getId).containsExactly("D1", "D2");
    assertThat(page.getTotalElements()).isEqualTo(42L);
    assertThat(page.getTotalPages()).isEqualTo(5);
    assertThat(page.getNumber()).isEqualTo(3);
    assertThat(page.getSize()).isEqualTo(10);
    assertThat(page.getNumberOfElements()).isEqualTo(2);
    assertThat(page.isFirst()).isFalse();
    assertThat(page.isLast()).isTrue();
    assertThat(page.isEmpty()).isFalse();
    assertThat(page.isHasContent()).isTrue();
  }

  @Test
  void deserialize_emptyPage() throws Exception {
    DelegationsPageResponse page =
        mapper.readValue(
            """
            {"content":[],"totalElements":0,"totalPages":0,"number":0,"size":20,
             "numberOfElements":0,"first":true,"last":true,"empty":true,"hasContent":false}
            """,
            DelegationsPageResponse.class);

    assertThat(page.getContent()).isEmpty();
    assertThat(page.getSize()).isEqualTo(20);
    assertThat(page.isEmpty()).isTrue();
    assertThat(page.isHasContent()).isFalse();
    assertThat(page.isFirst()).isTrue();
  }
}
