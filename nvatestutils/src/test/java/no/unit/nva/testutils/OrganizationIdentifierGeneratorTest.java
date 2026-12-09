package no.unit.nva.testutils;

import static java.util.stream.Collectors.toSet;
import static no.unit.nva.testutils.OrganizationIdentifierGenerator.randomInstitutionIdentifier;
import static no.unit.nva.testutils.OrganizationIdentifierGenerator.randomOrganizationIdentifier;
import static no.unit.nva.testutils.OrganizationIdentifierGenerator.uniqueInstitutionNumber;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.core.Is.is;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Stream;
import no.unit.nva.identifiers.OrganizationIdentifier;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class OrganizationIdentifierGeneratorTest {

  private static final int NUMBER_OF_CALLS = 1_000;
  private static final String TOP_UNIT_SUFFIX = ".0.0.0";

  @Test
  void shouldGiveDistinctInstitutionNumbers() {
    var institutionNumbers = generate(OrganizationIdentifierGenerator::uniqueInstitutionNumber);

    assertThat(institutionNumbers, hasSize(NUMBER_OF_CALLS));
  }

  @Test
  void shouldGiveTheTopUnitOfTheInstitution() {
    var institution = randomInstitutionIdentifier();

    assertThat(institution.value(), is(equalTo(institution.institutionNumber() + TOP_UNIT_SUFFIX)));
  }

  @Test
  void shouldGiveTopUnitsOfDistinctInstitutions() {
    var institutionNumbers = generate(() -> randomInstitutionIdentifier().institutionNumber());

    assertThat(institutionNumbers, hasSize(NUMBER_OF_CALLS));
  }

  @Test
  void shouldGiveOrganizationsAtDistinctInstitutions() {
    var institutionNumbers = generate(() -> randomOrganizationIdentifier().institutionNumber());

    assertThat(institutionNumbers, hasSize(NUMBER_OF_CALLS));
  }

  @Test
  void shouldGiveOrganizationAtTheGivenInstitution() {
    var institutionNumber = uniqueInstitutionNumber();

    var organization = randomOrganizationIdentifier(institutionNumber);

    assertThat(organization.institutionNumber(), is(equalTo(institutionNumber)));
  }

  @Test
  void shouldGiveDistinctOrganizationsAtTheSameInstitution() {
    var institutionNumber = uniqueInstitutionNumber();

    var organizations = generate(() -> randomOrganizationIdentifier(institutionNumber));

    assertThat(organizations, hasSize(NUMBER_OF_CALLS));
  }

  @Test
  void shouldNeverGiveTheTopUnitOfTheInstitution() {
    var institutionNumber = uniqueInstitutionNumber();
    var topUnit = OrganizationIdentifier.fromValue(institutionNumber + TOP_UNIT_SUFFIX);

    var organizations = generate(() -> randomOrganizationIdentifier(institutionNumber));

    assertThat(organizations, everyItem(is(not(equalTo(topUnit)))));
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "01", "abc", "185.90", "-185"})
  void shouldRefuseInstitutionNumberThatIsNotCristinNumber(String institutionNumber) {
    assertThrows(
        IllegalArgumentException.class, () -> randomOrganizationIdentifier(institutionNumber));
  }

  private static <T> Set<T> generate(Supplier<T> generator) {
    return Stream.generate(generator).limit(NUMBER_OF_CALLS).collect(toSet());
  }
}
