package no.unit.nva.identifiers;

import static nva.commons.core.attempt.Try.attempt;

import java.net.URI;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.UUID;
import nva.commons.core.paths.UnixPath;
import nva.commons.core.paths.UriWrapper;

public sealed interface UriIdentifier<T>
    permits ApprovalIdentifier,
        CustomerIdentifier,
        OrganizationIdentifier,
        PersonIdentifier,
        ProjectIdentifier {

  String INVALID_IDENTIFIER_VALUE_EXCEPTION = "Identifier must be a canonical uuid!";
  Pattern CRISTIN_SEQUENCE_NUMBER = Pattern.compile("0|[1-9][0-9]{0,18}");

  T value();

  UnixPath path();

  default URI toId(String host) {
    return UriWrapper.fromHost(host).addChild(path()).addChild(value().toString()).getUri();
  }

  static Optional<String> identifierFrom(URI uri, UnixPath expectedPath) {
    var parentPath = expectedPath.addRoot();
    return Optional.ofNullable(uri)
        .filter(UriIdentifier::hasHttpsScheme)
        .filter(UriIdentifier::hasHost)
        .filter(UriIdentifier::hasPathOnly)
        .filter(UriIdentifier::hasUnencodedPath)
        .map(URI::getPath)
        .map(UnixPath::of)
        .filter(path -> isCanonical(path, uri))
        .filter(path -> path.getParent().filter(parentPath::equals).isPresent())
        .map(UnixPath::getLastPathElement);
  }

  private static boolean isCanonical(UnixPath path, URI uri) {
    return path.addRoot().toString().equals(uri.getPath());
  }

  private static boolean hasHttpsScheme(URI uri) {
    return UriWrapper.HTTPS.equalsIgnoreCase(uri.getScheme());
  }

  private static boolean hasHost(URI uri) {
    return Objects.nonNull(uri.getHost());
  }

  private static boolean hasPathOnly(URI uri) {
    return Objects.isNull(uri.getRawQuery()) && Objects.isNull(uri.getRawFragment());
  }

  private static boolean hasUnencodedPath(URI uri) {
    return Objects.equals(uri.getRawPath(), uri.getPath());
  }

  static UUID canonicalUuid(String value) {
    return attempt(() -> UUID.fromString(value))
        .toOptional()
        .filter(uuid -> uuid.toString().equals(value))
        .orElseThrow(() -> new IllegalArgumentException(INVALID_IDENTIFIER_VALUE_EXCEPTION));
  }

  static boolean isNotCristinSequenceNumber(String value) {
    return !CRISTIN_SEQUENCE_NUMBER.matcher(value).matches();
  }
}
