package no.unit.nva.testutils;

import static no.unit.nva.testutils.OrganizationIdentifierGenerator.randomOrganizationIdentifier;
import static no.unit.nva.testutils.OrganizationIdentifierGenerator.randomTopLevelOrganizationIdentifier;
import static no.unit.nva.testutils.OrganizationIdentifierGenerator.uniqueInstitutionNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;
import no.unit.nva.identifiers.OrganizationIdentifier;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class OrganizationIdentifierGeneratorTest {

  private static final int NUMBER_OF_CALLS = 1_000;
  private static final String TOP_LEVEL_ORGANIZATION_SUFFIX = ".0.0.0";

  @Test
  void shouldGiveDistinctInstitutionNumbers() {
    var institutionNumbers = generate(OrganizationIdentifierGenerator::uniqueInstitutionNumber);

    assertThat(institutionNumbers).doesNotHaveDuplicates();
  }

  @Test
  void shouldGiveTopLevelOrganization() {
    var topLevelOrganization = randomTopLevelOrganizationIdentifier();

    assertThat(topLevelOrganization.value())
        .isEqualTo(topLevelOrganization.institutionNumber() + TOP_LEVEL_ORGANIZATION_SUFFIX);
  }

  @Test
  void shouldGiveDistinctTopLevelOrganizations() {
    var institutionNumbers =
        generate(() -> randomTopLevelOrganizationIdentifier().institutionNumber());

    assertThat(institutionNumbers).doesNotHaveDuplicates();
  }

  @Test
  void shouldGiveOrganizationsAtDistinctInstitutions() {
    var institutionNumbers = generate(() -> randomOrganizationIdentifier().institutionNumber());

    assertThat(institutionNumbers).doesNotHaveDuplicates();
  }

  @Test
  void shouldGiveOrganizationAtTheGivenInstitution() {
    var institutionNumber = uniqueInstitutionNumber();

    var organization = randomOrganizationIdentifier(institutionNumber);

    assertThat(organization.institutionNumber()).isEqualTo(institutionNumber);
  }

  @Test
  void shouldGiveDistinctOrganizationsAtTheSameInstitution() {
    var institutionNumber = uniqueInstitutionNumber();

    var organizations = generate(() -> randomOrganizationIdentifier(institutionNumber));

    assertThat(organizations).doesNotHaveDuplicates();
  }

  @Test
  void shouldNeverGiveTheTopLevelOrganization() {
    var institutionNumber = uniqueInstitutionNumber();
    var topLevelOrganization =
        OrganizationIdentifier.fromValue(institutionNumber + TOP_LEVEL_ORGANIZATION_SUFFIX);

    var organizations = generate(() -> randomOrganizationIdentifier(institutionNumber));

    assertThat(organizations).doesNotContain(topLevelOrganization);
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "01", "abc", "185.90", "-185"})
  void shouldRefuseInstitutionNumberThatIsNotCristinNumber(String institutionNumber) {
    assertThatIllegalArgumentException()
        .isThrownBy(() -> randomOrganizationIdentifier(institutionNumber));
  }

  private static <T> List<T> generate(Supplier<T> generator) {
    return Stream.generate(generator).limit(NUMBER_OF_CALLS).toList();
  }
}
