package no.unit.nva.identifiers;

import static no.unit.nva.commons.json.JsonUtils.dtoObjectMapper;
import static no.unit.nva.testutils.RandomDataGenerator.randomInteger;
import static no.unit.nva.testutils.RandomDataGenerator.randomString;
import static no.unit.nva.testutils.RandomDataGenerator.randomUri;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fasterxml.jackson.core.JsonProcessingException;
import java.net.URI;
import nva.commons.core.paths.UriWrapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ProjectIdentifierTest {

  private static final String HOST = randomUri().getHost();
  private static final String CRISTIN = "cristin";
  private static final String PROJECT = "project";
  private static final int RANDOM_IDENTIFIER_BOUND = 1_000_000_000;

  @Test
  void shouldCreateProjectIdentifierFromCristinProjectUri() {
    var identifier = randomProjectIdentifier();

    var projectIdentifier = ProjectIdentifier.fromUri(cristinUri(PROJECT, identifier));

    assertEquals(identifier, projectIdentifier.value());
  }

  @Test
  void shouldThrowExceptionWhenProjectUriHasUnexpectedResource() {
    var uri = cristinUri(randomString(), randomProjectIdentifier());

    assertThrows(IllegalArgumentException.class, () -> ProjectIdentifier.fromUri(uri));
  }

  @Test
  void shouldThrowExceptionWhenProjectUriHasNoIdentifier() {
    var uri = UriWrapper.fromHost(HOST).addChild(CRISTIN).addChild(PROJECT).getUri();

    assertThrows(IllegalArgumentException.class, () -> ProjectIdentifier.fromUri(uri));
  }

  @Test
  void shouldThrowExceptionWhenProjectIdentifierValueIsMissing() {
    assertThrows(IllegalArgumentException.class, () -> new ProjectIdentifier(null));
    assertThrows(IllegalArgumentException.class, () -> new ProjectIdentifier(" "));
  }

  @ParameterizedTest
  @ValueSource(strings = {"abc", "0123", "123/456", "123 456", "..", "12345678901234567890"})
  void shouldThrowExceptionWhenValueIsNotCristinSequenceNumber(String value) {
    assertThrows(IllegalArgumentException.class, () -> new ProjectIdentifier(value));
  }

  @Test
  void shouldCreateProjectUriFromIdentifier() {
    var identifier = randomProjectIdentifier();

    var uri = new ProjectIdentifier(identifier).toId(HOST);

    assertEquals(cristinUriWithRawPath(identifier), uri);
  }

  @Test
  void shouldReturnEqualIdentifierWhenProjectUriIsParsedBack() {
    var identifier = new ProjectIdentifier(randomProjectIdentifier());

    assertEquals(identifier, ProjectIdentifier.fromUri(identifier.toId(HOST)));
  }

  @Test
  void shouldSerializeAsBareValue() throws JsonProcessingException {
    var identifier = new ProjectIdentifier(randomProjectIdentifier());

    var json = dtoObjectMapper.writeValueAsString(identifier);

    assertEquals("\"" + identifier.value() + "\"", json);
  }

  @Test
  void shouldDeserializeFromBareValue() throws JsonProcessingException {
    var identifier = new ProjectIdentifier(randomProjectIdentifier());

    var json = dtoObjectMapper.writeValueAsString(identifier);

    assertEquals(identifier, dtoObjectMapper.readValue(json, ProjectIdentifier.class));
  }

  @Test
  void shouldNotIncludeProvidedUriInExceptionMessage() {
    var token = randomString();
    var uri =
        URI.create(
            "https://%s/cristin/project/%s?access_token=%s"
                .formatted(HOST, randomProjectIdentifier(), token));

    var exception =
        assertThrows(IllegalArgumentException.class, () -> ProjectIdentifier.fromUri(uri));

    assertThat(exception.getMessage(), not(containsString(token)));
  }

  private String randomProjectIdentifier() {
    return String.valueOf(randomInteger(RANDOM_IDENTIFIER_BOUND));
  }

  private URI cristinUri(String resource, String identifier) {
    return UriWrapper.fromHost(HOST)
        .addChild(CRISTIN)
        .addChild(resource)
        .addChild(identifier)
        .getUri();
  }

  private URI cristinUriWithRawPath(String identifier) {
    return URI.create("https://%s/cristin/project/%s".formatted(HOST, identifier));
  }
}
