package nva.commons.apigateway.exceptions;

import static no.unit.nva.testutils.RandomDataGenerator.randomUri;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.core.Is.is;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.hamcrest.core.IsNot.not;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.net.HttpURLConnection;
import java.net.URI;
import org.junit.jupiter.api.Test;

class SeeOtherExceptionTest {

  private static final String SECRET = "secretValue";
  private static final String LOCATION_WITH_SECRETS =
      "https://user:%s@example.org/files/report.pdf?signature=%s#%s"
          .formatted(SECRET, SECRET, SECRET);
  private static final String LOCATION_WITH_UNPARSEABLE_HOST =
      "https://my_host/files/report.pdf?signature=%s".formatted(SECRET);
  private static final String SCHEME_HOST_AND_PATH = "https://example.org/files/report.pdf";

  @Test
  void shouldRedirectToSuppliedLocationWithSeeOtherStatusCode() {
    var location = randomUri();

    var exception = new SeeOtherException(location);

    assertThat(exception.getLocation(), is(equalTo(location)));
    assertThat(exception.getStatusCode(), is(equalTo(HttpURLConnection.HTTP_SEE_OTHER)));
  }

  @Test
  void shouldOnlyHaveSchemeHostAndPathOfLocationInMessage() {
    var location = URI.create(LOCATION_WITH_SECRETS);

    var exception = new SeeOtherException(location);

    assertThat(exception.getLocation(), is(equalTo(location)));
    assertThat(exception.getMessage(), containsString(SCHEME_HOST_AND_PATH));
    assertThat(exception.getMessage(), not(containsString(SECRET)));
  }

  @Test
  void shouldRedirectToLocationThatCannotBeShownInMessage() {
    var location = URI.create(LOCATION_WITH_UNPARSEABLE_HOST);

    var exception = new SeeOtherException(location);

    assertThat(exception.getLocation(), is(equalTo(location)));
    assertThat(exception.getMessage(), not(containsString(SECRET)));
  }

  @Test
  void shouldRejectMissingLocation() {
    assertThrows(IllegalArgumentException.class, () -> new SeeOtherException(null));
  }
}
