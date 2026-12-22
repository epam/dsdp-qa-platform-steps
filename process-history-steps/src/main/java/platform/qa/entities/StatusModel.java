package platform.qa.entities;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StatusModel {

  public static final String COMPLETED = "COMPLETED";

  private String code;
  private String title;
}
