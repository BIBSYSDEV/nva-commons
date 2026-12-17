package no.unit.nva.testutils;

import static no.unit.nva.testutils.RandomDataGenerator.randomInteger;

import java.util.concurrent.atomic.AtomicLong;
import no.unit.nva.identifiers.OrganizationIdentifier;

/**
 * Cristin organization identifiers for tests. A top-level organization (institution) has the
 * identifier {@code <institution number>.0.0.0}, and the organizations below it share its
 * institution number. Each call gives a value that no earlier call in the JVM gave, so tests can
 * share a database that allows one customer per top-level organization.
 */
public final class OrganizationIdentifierGenerator {

  /** Far above the institution numbers that tests write out by hand, such as 185 and 20754. */
  private static final long FIRST_INSTITUTION_NUMBER = 100_000L;

  /** Starts at 1, so {@link #randomOrganizationIdentifier} never gives a top-level organization. */
  private static final long FIRST_UNIT_NUMBER = 1L;

  private static final String TOP_LEVEL_ORGANIZATION_SUFFIX = ".0.0.0";
  private static final int SUBUNIT_NUMBER_BOUND = 100;
  private static final AtomicLong NEXT_INSTITUTION_NUMBER =
      new AtomicLong(FIRST_INSTITUTION_NUMBER);
  private static final AtomicLong NEXT_UNIT_NUMBER = new AtomicLong(FIRST_UNIT_NUMBER);

  private OrganizationIdentifierGenerator() {}

  /** An institution number that no earlier call gave. */
  public static String uniqueInstitutionNumber() {
    return String.valueOf(NEXT_INSTITUTION_NUMBER.getAndIncrement());
  }

  /**
   * Identifier for a new top-level organization (institution): {@code <institution number>.0.0.0}.
   */
  public static OrganizationIdentifier randomTopLevelOrganizationIdentifier() {
    return OrganizationIdentifier.fromValue(
        uniqueInstitutionNumber() + TOP_LEVEL_ORGANIZATION_SUFFIX);
  }

  /**
   * Identifier for a new organization below a new top-level organization, never the top-level
   * organization itself.
   */
  public static OrganizationIdentifier randomOrganizationIdentifier() {
    return randomOrganizationIdentifier(uniqueInstitutionNumber());
  }

  /**
   * Identifier for a new organization below the top-level organization with the given institution
   * number, such as {@code 185.7.42.3} for {@code 185}. Never the top-level organization itself.
   *
   * @throws IllegalArgumentException when the institution number is not a Cristin number
   */
  public static OrganizationIdentifier randomOrganizationIdentifier(String institutionNumber) {
    return OrganizationIdentifier.fromValue(
        "%s.%d.%d.%d"
            .formatted(
                institutionNumber,
                NEXT_UNIT_NUMBER.getAndIncrement(),
                randomInteger(SUBUNIT_NUMBER_BOUND),
                randomInteger(SUBUNIT_NUMBER_BOUND)));
  }
}
