package no.unit.nva.identifiers;

import static no.unit.nva.commons.json.JsonUtils.dtoObjectMapper;
import static no.unit.nva.testutils.RandomDataGenerator.randomString;
import static no.unit.nva.testutils.RandomDataGenerator.randomUri;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fasterxml.jackson.core.JsonProcessingException;
import java.net.URI;
import java.util.UUID;
import java.util.stream.Stream;
import nva.commons.core.paths.UriWrapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class ApprovalIdentifierTest {

  private static final String HOST = randomUri().getHost();
  private static final String CRISTIN = "cristin";
  private static final String APPROVAL = "approval";

  @Test
  void shouldCreateApprovalIdentifierFromApprovalUri() {
    var identifier = UUID.randomUUID();

    var approvalIdentifier = ApprovalIdentifier.fromUri(approvalUri(identifier.toString()));

    assertEquals(identifier, approvalIdentifier.value());
  }

  @ParameterizedTest
  @MethodSource("identifiersThatAreNotCanonicalUuids")
  void shouldThrowExceptionWhenApprovalUriIdentifierIsNotCanonicalUuid(String identifier) {
    var uri = approvalUri(identifier);

    assertThrows(IllegalArgumentException.class, () -> ApprovalIdentifier.fromUri(uri));
  }

  @Test
  void shouldThrowExceptionWhenApprovalUriHasQueryParameters() {
    var uri = approvalUriWithRawPath(UUID.randomUUID() + "?depth=top");

    assertThrows(IllegalArgumentException.class, () -> ApprovalIdentifier.fromUri(uri));
  }

  @Test
  void shouldThrowExceptionWhenApprovalUriHasFragment() {
    var uri = approvalUriWithRawPath(UUID.randomUUID() + "#applicant");

    assertThrows(IllegalArgumentException.class, () -> ApprovalIdentifier.fromUri(uri));
  }

  @Test
  void shouldThrowExceptionWhenApprovalUriHasUnexpectedResource() {
    var uri =
        UriWrapper.fromHost(HOST)
            .addChild(CRISTIN)
            .addChild(APPROVAL)
            .addChild(UUID.randomUUID().toString())
            .getUri();

    assertThrows(IllegalArgumentException.class, () -> ApprovalIdentifier.fromUri(uri));
  }

  @Test
  void shouldThrowExceptionWhenApprovalUriHasNoIdentifier() {
    var uri = UriWrapper.fromHost(HOST).addChild(APPROVAL).getUri();

    assertThrows(IllegalArgumentException.class, () -> ApprovalIdentifier.fromUri(uri));
  }

  @Test
  void shouldThrowExceptionWhenApprovalIdentifierValueIsMissing() {
    assertThrows(IllegalArgumentException.class, () -> new ApprovalIdentifier(null));
  }

  @Test
  void shouldCreateApprovalUriFromIdentifier() {
    var identifier = UUID.randomUUID();

    var uri = new ApprovalIdentifier(identifier).toId(HOST);

    assertEquals(approvalUriWithRawPath(identifier.toString()), uri);
  }

  @Test
  void shouldSerializeAsBareValue() throws JsonProcessingException {
    var identifier = new ApprovalIdentifier(UUID.randomUUID());

    var json = dtoObjectMapper.writeValueAsString(identifier);

    assertEquals("\"" + identifier.value() + "\"", json);
  }

  @Test
  void shouldDeserializeFromBareValue() throws JsonProcessingException {
    var identifier = new ApprovalIdentifier(UUID.randomUUID());

    var json = dtoObjectMapper.writeValueAsString(identifier);

    assertEquals(identifier, dtoObjectMapper.readValue(json, ApprovalIdentifier.class));
  }

  @Test
  void shouldNotIncludeProvidedUriInExceptionMessage() {
    var token = randomString();
    var uri =
        URI.create(
            "https://%s/approval/%s?access_token=%s".formatted(HOST, UUID.randomUUID(), token));

    var exception =
        assertThrows(IllegalArgumentException.class, () -> ApprovalIdentifier.fromUri(uri));

    assertThat(exception.getMessage(), not(containsString(token)));
  }

  private static Stream<String> identifiersThatAreNotCanonicalUuids() {
    return Stream.of(randomString(), "1-2-3-4-5");
  }

  private URI approvalUri(String identifier) {
    return UriWrapper.fromHost(HOST).addChild(APPROVAL).addChild(identifier).getUri();
  }

  private URI approvalUriWithRawPath(String identifier) {
    return URI.create("https://%s/approval/%s".formatted(HOST, identifier));
  }
}
