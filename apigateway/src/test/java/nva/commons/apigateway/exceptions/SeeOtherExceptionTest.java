package nva.commons.apigateway.exceptions;

import static no.unit.nva.testutils.RandomDataGenerator.randomUri;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.core.Is.is;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.net.HttpURLConnection;
import org.junit.jupiter.api.Test;

class SeeOtherExceptionTest {

  @Test
  void shouldRedirectToSuppliedLocationWithSeeOtherStatusCode() {
    var location = randomUri();

    var exception = new SeeOtherException(location);

    assertThat(exception.getLocation(), is(equalTo(location)));
    assertThat(exception.getStatusCode(), is(equalTo(HttpURLConnection.HTTP_SEE_OTHER)));
    assertThat(exception.getMessage(), containsString(location.toString()));
  }

  @Test
  void shouldRejectMissingLocation() {
    assertThrows(NullPointerException.class, () -> new SeeOtherException(null));
  }
}
