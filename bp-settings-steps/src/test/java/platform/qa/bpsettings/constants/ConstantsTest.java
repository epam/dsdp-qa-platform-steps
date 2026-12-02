package platform.qa.bpsettings.constants;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import org.junit.jupiter.api.Test;

class ConstantsTest {

  @Test
  void constants_haveExpectedValues() {
    assertThat(Constants.X_ACCESS_TOKEN_HEADER).isEqualTo("X-Access-Token");
  }

  @Test
  void constructor_isNotInstantiable() throws Exception {
    Constructor<Constants> constructor = Constants.class.getDeclaredConstructor();
    constructor.setAccessible(true);

    assertThatThrownBy(constructor::newInstance)
        .isInstanceOf(InvocationTargetException.class)
        .hasCauseInstanceOf(IllegalStateException.class);
  }
}
