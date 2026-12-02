package platform.qa.constants;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("Constants Tests")
public class ConstantsTest {

  @Nested
  @DisplayName("Constant Values Tests")
  class ConstantValuesTests {

    @Test
    @DisplayName("Should have correct X_ACCESS_TOKEN_HEADER value")
    public void shouldHaveCorrectXAccessTokenHeaderValue() {
      assertThat(Constants.X_ACCESS_TOKEN_HEADER).isEqualTo("X-Access-Token");
    }

    @Test
    @DisplayName("Should have correct CONTENT_TYPE_HEADER value")
    public void shouldHaveCorrectContentTypeHeaderValue() {
      assertThat(Constants.CONTENT_TYPE_HEADER).isEqualTo("Content-Type");
    }

    @Test
    @DisplayName("Should have correct CONTENT_TYPE_VALUE value")
    public void shouldHaveCorrectContentTypeValueValue() {
      assertThat(Constants.CONTENT_TYPE_VALUE).isEqualTo("application/json");
    }

    @Test
    @DisplayName("Should have correct ID value")
    public void shouldHaveCorrectIdValue() {
      assertThat(Constants.ID).isEqualTo("/{id}");
    }
  }

  @Nested
  @DisplayName("Utility Class Tests")
  class UtilityClassTests {

    @Test
    @DisplayName("Should throw IllegalStateException when trying to instantiate Constants class")
    public void shouldThrowIllegalStateExceptionWhenTryingToInstantiateConstantsClass()
        throws NoSuchMethodException {
      Constructor<Constants> constructor = Constants.class.getDeclaredConstructor();
      constructor.setAccessible(true);

      assertThatThrownBy(constructor::newInstance)
          .isInstanceOf(InvocationTargetException.class)
          .hasCauseInstanceOf(IllegalStateException.class)
          .hasRootCauseMessage("This is utility class!");
    }

    @Test
    @DisplayName("Should have private constructor")
    public void shouldHavePrivateConstructor() throws NoSuchMethodException {
      Constructor<Constants> constructor = Constants.class.getDeclaredConstructor();
      assertThat(constructor.getModifiers()).isEqualTo(2); // 2 = private modifier
    }

    @Test
    @DisplayName("Should be final class")
    public void shouldBeFinalClass() {
      assertThat(Constants.class.getModifiers()).isEqualTo(17); // 17 = public + final
    }
  }

  @Nested
  @DisplayName("Constants Immutability Tests")
  class ConstantsImmutabilityTests {

    @Test
    @DisplayName("Should have all constants as static final")
    public void shouldHaveAllConstantsAsStaticFinal() throws NoSuchFieldException {
      // Test X_ACCESS_TOKEN_HEADER
      var xAccessTokenHeaderField = Constants.class.getField("X_ACCESS_TOKEN_HEADER");
      assertThat(xAccessTokenHeaderField.getModifiers()).isEqualTo(25);

      // Test CONTENT_TYPE_HEADER
      var contentTypeHeaderField = Constants.class.getField("CONTENT_TYPE_HEADER");
      assertThat(contentTypeHeaderField.getModifiers()).isEqualTo(25);

      // Test CONTENT_TYPE_VALUE
      var contentTypeValueField = Constants.class.getField("CONTENT_TYPE_VALUE");
      assertThat(contentTypeValueField.getModifiers()).isEqualTo(25);

      // Test ID
      var idField = Constants.class.getField("ID");
      assertThat(idField.getModifiers()).isEqualTo(25);
    }

    @Test
    @DisplayName("Should have String type for all constants")
    public void shouldHaveStringTypeForAllConstants() throws NoSuchFieldException {
      assertThat(Constants.class.getField("X_ACCESS_TOKEN_HEADER").getType())
          .isEqualTo(String.class);
      assertThat(Constants.class.getField("CONTENT_TYPE_HEADER").getType()).isEqualTo(String.class);
      assertThat(Constants.class.getField("CONTENT_TYPE_VALUE").getType()).isEqualTo(String.class);
      assertThat(Constants.class.getField("ID").getType()).isEqualTo(String.class);
    }
  }

  @Nested
  @DisplayName("Constants Usage Tests")
  class ConstantsUsageTests {

    @Test
    @DisplayName("Should be able to use constants in concatenation")
    public void shouldBeAbleToUseConstantsInConcatenation() {
      String fullContentTypeHeader =
          Constants.CONTENT_TYPE_HEADER + ": " + Constants.CONTENT_TYPE_VALUE;
      assertThat(fullContentTypeHeader).isEqualTo("Content-Type: application/json");
    }

    @Test
    @DisplayName("Should be able to use ID constant for path building")
    public void shouldBeAbleToUseIdConstantForPathBuilding() {
      String basePath = "/api/excerpts";
      String fullPath = basePath + Constants.ID;
      assertThat(fullPath).isEqualTo("/api/excerpts/{id}");
    }

    @Test
    @DisplayName("Should have non-null constant values")
    public void shouldHaveNonNullConstantValues() {
      assertThat(Constants.X_ACCESS_TOKEN_HEADER).isNotNull();
      assertThat(Constants.CONTENT_TYPE_HEADER).isNotNull();
      assertThat(Constants.CONTENT_TYPE_VALUE).isNotNull();
      assertThat(Constants.ID).isNotNull();
    }

    @Test
    @DisplayName("Should have non-empty constant values")
    public void shouldHaveNonEmptyConstantValues() {
      assertThat(Constants.X_ACCESS_TOKEN_HEADER).isNotEmpty();
      assertThat(Constants.CONTENT_TYPE_HEADER).isNotEmpty();
      assertThat(Constants.CONTENT_TYPE_VALUE).isNotEmpty();
      assertThat(Constants.ID).isNotEmpty();
    }
  }
}
