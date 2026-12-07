package no.unit.nva.identifiers;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import java.net.URI;
import java.util.Objects;
import java.util.UUID;
import nva.commons.core.paths.UnixPath;

public record CustomerIdentifier(@JsonValue UUID value) implements UriIdentifier<UUID> {

  private static final UnixPath CUSTOMER_PATH = UnixPath.of("customer");
  private static final String INVALID_CUSTOMER_IDENTIFIER_EXCEPTION =
      "Provided uri is not a customer identifier";
  private static final String MISSING_CUSTOMER_IDENTIFIER_EXCEPTION =
      "Customer identifier cannot be null!";

  public CustomerIdentifier {
    if (Objects.isNull(value)) {
      throw new IllegalArgumentException(MISSING_CUSTOMER_IDENTIFIER_EXCEPTION);
    }
  }

  @JsonCreator
  public static CustomerIdentifier fromValue(String value) {
    return new CustomerIdentifier(UriIdentifier.canonicalUuid(value));
  }

  public static CustomerIdentifier fromUri(URI uri) {
    return UriIdentifier.identifierFrom(uri, CUSTOMER_PATH)
        .map(CustomerIdentifier::fromValue)
        .orElseThrow(() -> new IllegalArgumentException(INVALID_CUSTOMER_IDENTIFIER_EXCEPTION));
  }

  @Override
  public UnixPath path() {
    return CUSTOMER_PATH;
  }
}
