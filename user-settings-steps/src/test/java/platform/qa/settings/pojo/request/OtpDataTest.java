package platform.qa.settings.pojo.request;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class OtpDataTest {

  @Test
  void shouldCreateEmptyObjectUsingNoArgsConstructor() {
    OtpData otpData = new OtpData();

    assertThat(otpData).isNotNull();
    assertThat(otpData.getAddress()).isNull();
    assertThat(otpData.getVerificationCode()).isNull();
    assertThat(otpData.getFailedAttempts()).isZero();
  }

  @Test
  void shouldCreateObjectUsingAllArgsConstructor() {
    OtpData otpData = new OtpData("test@email.com", "123456");

    assertThat(otpData.getAddress()).isEqualTo("test@email.com");
    assertThat(otpData.getVerificationCode()).isEqualTo("123456");
    assertThat(otpData.getFailedAttempts()).isZero();
  }

  @Test
  void shouldSetAndGetFieldsCorrectly() {
    OtpData otpData = new OtpData();

    otpData.setAddress("user@test.com");
    otpData.setVerificationCode("654321");
    otpData.setFailedAttempts(3);

    assertThat(otpData.getAddress()).isEqualTo("user@test.com");
    assertThat(otpData.getVerificationCode()).isEqualTo("654321");
    assertThat(otpData.getFailedAttempts()).isEqualTo(3);
  }

  @Test
  void shouldSupportEqualsAndHashCode() {
    OtpData first = new OtpData("user@test.com", "111111");
    first.setFailedAttempts(1);

    OtpData second = new OtpData("user@test.com", "111111");
    second.setFailedAttempts(1);

    assertThat(first).isEqualTo(second).hasSameHashCodeAs(second);
  }

  @Test
  void shouldSupportToString() {
    OtpData otpData = new OtpData("user@test.com", "222222");
    otpData.setFailedAttempts(2);

    String result = otpData.toString();

    assertThat(result).contains("user@test.com").contains("222222").contains("2");
  }
}
