package no.unit.nva.identifiers;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import java.net.URI;
import java.util.regex.Pattern;
import nva.commons.core.StringUtils;
import nva.commons.core.paths.UnixPath;

public record ProjectIdentifier(@JsonValue String value) implements UriIdentifier<String> {

  private static final UnixPath PROJECT_PATH = UnixPath.of("cristin", "project");
  private static final Pattern CRISTIN_SEQUENCE_NUMBER = Pattern.compile("0|[1-9][0-9]{0,18}");
  private static final String INVALID_PROJECT_IDENTIFIER_EXCEPTION =
      "Provided uri is not a project identifier";
  private static final String INVALID_PROJECT_IDENTIFIER_VALUE_EXCEPTION =
      "Project identifier must be a Cristin sequence number!";
  private static final String MISSING_PROJECT_IDENTIFIER_EXCEPTION =
      "Project identifier cannot be blank!";

  public ProjectIdentifier {
    if (StringUtils.isBlank(value)) {
      throw new IllegalArgumentException(MISSING_PROJECT_IDENTIFIER_EXCEPTION);
    }
    if (isNotCristinSequenceNumber(value)) {
      throw new IllegalArgumentException(INVALID_PROJECT_IDENTIFIER_VALUE_EXCEPTION);
    }
  }

  @JsonCreator
  public static ProjectIdentifier fromValue(String value) {
    return new ProjectIdentifier(value);
  }

  public static ProjectIdentifier fromUri(URI uri) {
    return UriIdentifier.identifierFrom(uri, PROJECT_PATH)
        .map(ProjectIdentifier::new)
        .orElseThrow(() -> new IllegalArgumentException(INVALID_PROJECT_IDENTIFIER_EXCEPTION));
  }

  @Override
  public UnixPath path() {
    return PROJECT_PATH;
  }

  private static boolean isNotCristinSequenceNumber(String value) {
    return !CRISTIN_SEQUENCE_NUMBER.matcher(value).matches();
  }
}
