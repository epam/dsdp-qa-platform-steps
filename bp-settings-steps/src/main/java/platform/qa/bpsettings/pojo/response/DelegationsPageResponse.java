package platform.qa.bpsettings.pojo.response;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import platform.qa.bpsettings.pojo.DelegationDto;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DelegationsPageResponse {
  private List<DelegationDto> content;
  private long totalElements;
  private int totalPages;
  private int number;
  private int size;
  private int numberOfElements;
  private boolean first;
  private boolean last;
  private boolean empty;
  private boolean hasContent;
}
