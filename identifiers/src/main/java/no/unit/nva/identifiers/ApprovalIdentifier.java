package no.unit.nva.identifiers;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import java.net.URI;
import java.util.Objects;
import java.util.UUID;
import nva.commons.core.paths.UnixPath;

public record ApprovalIdentifier(@JsonValue UUID value) implements UriIdentifier<UUID> {

  private static final UnixPath APPROVAL_PATH = UnixPath.of("approval");
  private static final String INVALID_APPROVAL_IDENTIFIER_EXCEPTION =
      "Provided uri is not an approval identifier";
  private static final String MISSING_APPROVAL_IDENTIFIER_EXCEPTION =
      "Approval identifier cannot be null!";

  public ApprovalIdentifier {
    if (Objects.isNull(value)) {
      throw new IllegalArgumentException(MISSING_APPROVAL_IDENTIFIER_EXCEPTION);
    }
  }

  @JsonCreator
  public static ApprovalIdentifier fromValue(String value) {
    return new ApprovalIdentifier(UriIdentifier.canonicalUuid(value));
  }

  public static ApprovalIdentifier fromUri(URI uri) {
    return UriIdentifier.identifierFrom(uri, APPROVAL_PATH)
        .map(ApprovalIdentifier::fromValue)
        .orElseThrow(() -> new IllegalArgumentException(INVALID_APPROVAL_IDENTIFIER_EXCEPTION));
  }

  @Override
  public UnixPath path() {
    return APPROVAL_PATH;
  }
}
