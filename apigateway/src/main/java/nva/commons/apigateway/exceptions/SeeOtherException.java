package nva.commons.apigateway.exceptions;

import java.net.HttpURLConnection;
import java.net.URI;
import java.util.Objects;

public class SeeOtherException extends RedirectException {

  private static final String MESSAGE = "See Other: %s";
  private final URI location;

  public SeeOtherException(URI location) {
    super(MESSAGE.formatted(location));
    this.location = Objects.requireNonNull(location);
  }

  @Override
  public URI getLocation() {
    return location;
  }

  @Override
  protected Integer statusCode() {
    return HttpURLConnection.HTTP_SEE_OTHER;
  }
}
