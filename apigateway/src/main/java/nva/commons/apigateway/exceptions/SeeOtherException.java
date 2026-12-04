package nva.commons.apigateway.exceptions;

import static nva.commons.core.attempt.Try.attempt;

import java.net.HttpURLConnection;
import java.net.URI;
import nva.commons.core.paths.UriWrapper;

public class SeeOtherException extends RedirectException {

  private static final String MESSAGE = "See Other: %s";
  private static final String LOCATION_NOT_SHOWN = "location not shown";
  private final URI location;

  /**
   * The exception message, which is logged, only holds the scheme, host and path of the location,
   * so credentials in the user info, query or fragment are kept out of the logs.
   */
  public SeeOtherException(URI location) {
    super(MESSAGE.formatted(schemeHostAndPath(location)));
    this.location = location;
  }

  @Override
  public URI getLocation() {
    return location;
  }

  @Override
  protected Integer statusCode() {
    return HttpURLConnection.HTTP_SEE_OTHER;
  }

  private static String schemeHostAndPath(URI location) {
    var wrapper = UriWrapper.fromUri(location);
    return attempt(() -> wrapper.getHost().addChild(wrapper.getPath()).toString())
        .orElse(failure -> LOCATION_NOT_SHOWN);
  }
}
