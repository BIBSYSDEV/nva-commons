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

  private static final String LOCATION_WITHOUT_QUERY = "https://example.org/files/report.pdf";
  private static final String SIGNATURE = "secretSignature";

  @Test
  void shouldRedirectToSuppliedLocationWithSeeOtherStatusCode() {
    var location = randomUri();

    var exception = new SeeOtherException(location);

    assertThat(exception.getLocation(), is(equalTo(location)));
    assertThat(exception.getStatusCode(), is(equalTo(HttpURLConnection.HTTP_SEE_OTHER)));
  }

  @Test
  void shouldLeaveQueryAndFragmentOutOfMessage() {
    var location =
        URI.create("%s?signature=%s#%s".formatted(LOCATION_WITHOUT_QUERY, SIGNATURE, SIGNATURE));

    var exception = new SeeOtherException(location);

    assertThat(exception.getLocation(), is(equalTo(location)));
    assertThat(exception.getMessage(), containsString(LOCATION_WITHOUT_QUERY));
    assertThat(exception.getMessage(), not(containsString(SIGNATURE)));
  }

  @Test
  void shouldRejectMissingLocation() {
    assertThrows(NullPointerException.class, () -> new SeeOtherException(null));
  }
}
