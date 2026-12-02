package platform.qa.settings.pojo.request;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class OtpData {
  private String address;
  private String verificationCode;
  private int failedAttempts;

  public OtpData(String address, String verificationCode) {
    this.address = address;
    this.verificationCode = verificationCode;
  }
}
