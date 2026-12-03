package nva.commons.apigateway.exceptions;

import java.net.HttpURLConnection;
import java.net.URI;
import nva.commons.core.paths.UriWrapper;

public class SeeOtherException extends RedirectException {

  private static final String MESSAGE = "See Other: %s";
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

  private static URI schemeHostAndPath(URI location) {
    var wrapper = UriWrapper.fromUri(location);
    return wrapper.getHost().addChild(wrapper.getPath()).getUri();
  }
}
