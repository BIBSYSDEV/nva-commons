package nva.commons.apigateway.exceptions;

import java.net.HttpURLConnection;
import java.net.URI;
import java.util.Objects;

public class SeeOtherException extends RedirectException {

  private static final String MESSAGE = "See Other: %s";
  private static final String QUERY_OR_FRAGMENT_START = "[?#]";
  private static final int BEFORE_AND_AFTER = 2;
  private final URI location;

  public SeeOtherException(URI location) {
    super(MESSAGE.formatted(withoutQueryAndFragment(location)));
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

  private static String withoutQueryAndFragment(URI location) {
    return Objects.requireNonNull(location)
        .toString()
        .split(QUERY_OR_FRAGMENT_START, BEFORE_AND_AFTER)[0];
  }
}
