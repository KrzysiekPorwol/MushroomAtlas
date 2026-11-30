package io.github.krzysiekporwol.mushroomatlas.repository;

import io.github.krzysiekporwol.mushroomatlas.database.DatabaseConnection;
import io.github.krzysiekporwol.mushroomatlas.exception.MushroomAlreadyExistsException;
import io.github.krzysiekporwol.mushroomatlas.model.Edibility;
import io.github.krzysiekporwol.mushroomatlas.model.Hymenophore;
import io.github.krzysiekporwol.mushroomatlas.model.Mushroom;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testy integracyjne - wymagają działającego PostgreSQL z bazą mushroom_atlas_test
 * (schemat z db/schema.sql). Każdy test zaczyna od pustej tabeli mushroom.
 */
class JdbcMushroomRepositoryTest {

  private static final DatabaseConnection TEST_DATABASE = new DatabaseConnection(
      "jdbc:postgresql://localhost:5432/mushroom_atlas_test",
      "krzysztofporwol",
      ""
  );

  private static final Mushroom BOROWIK = new Mushroom(
      "borowik", "Opis borowika", Edibility.EDIBLE, Hymenophore.POROID
  );
  private static final Mushroom KOZLARZ = new Mushroom(
      "kozlarz babka", "Opis kozlarza", Edibility.EDIBLE, Hymenophore.POROID
  );
  private static final Mushroom MUCHOMOR = new Mushroom(
      "muchomor", "Opis muchomora", Edibility.POISONOUS, Hymenophore.GILLED
  );

  private JdbcMushroomRepository repository;

  @BeforeEach
  void setUp() throws SQLException {
    clearMushroomTable();
    repository = new JdbcMushroomRepository(TEST_DATABASE);
    repository.add(BOROWIK);
    repository.add(KOZLARZ);
    repository.add(MUCHOMOR);
  }

  // --- add / findByName ---

  @Test
  void shouldSaveAndReadBackAllFieldsOfMushroom() {
    Mushroom kania = new Mushroom("kania", "Opis kani", Edibility.INEDIBLE, Hymenophore.TOOTHED);

    repository.add(kania);

    Optional<Mushroom> found = repository.findByName("kania");
    assertTrue(found.isPresent());
    assertAllFieldsEqual(kania, found.get());
  }

  @Test
  void shouldThrowWhenAddingMushroomWithExistingName() {
    Mushroom duplicate = new Mushroom("borowik", "Inny opis", Edibility.INEDIBLE, Hymenophore.GILLED);

    assertThrows(MushroomAlreadyExistsException.class, () -> repository.add(duplicate));
  }

  @Test
  void shouldReturnEmptyWhenMushroomWithNameDoesNotExist() {
    assertTrue(repository.findByName("kania").isEmpty());
  }

  @Test
  void shouldRemoveExistingMushroomAndReturnTrue() {
    boolean removed = repository.remove("borowik");

    assertAll(
        () -> assertTrue(removed),
        () -> assertTrue(repository.findByName("borowik").isEmpty()),
        () -> assertEquals(Set.of(KOZLARZ, MUCHOMOR), repository.getAll())
    );
  }

  @Test
  void shouldReturnFalseAndKeepAllMushroomsWhenRemovingNonExistingOne() {
    boolean removed = repository.remove("kania");

    assertAll(
        () -> assertFalse(removed),
        () -> assertEquals(Set.of(BOROWIK, KOZLARZ, MUCHOMOR), repository.getAll())
    );
  }

  @Test
  void shouldReturnAllMushroomsSortedByName() {
    List<Mushroom> all = List.copyOf(repository.getAll());

    assertEquals(List.of(BOROWIK, KOZLARZ, MUCHOMOR), all);
  }

  @Test
  void shouldReturnOnlyMushroomsWithGivenEdibility() {
    List<Mushroom> edible = repository.findByEdibility(Edibility.EDIBLE);

    assertAll(
        () -> assertEquals(2, edible.size()),
        () -> assertEquals(Set.of(BOROWIK, KOZLARZ), new HashSet<>(edible))
    );
  }

  @Test
  void shouldReturnEmptyListWhenNoMushroomHasGivenEdibility() {
    assertTrue(repository.findByEdibility(Edibility.INEDIBLE).isEmpty());
  }

  @Test
  void shouldReturnOnlyMushroomsWithGivenHymenophore() {
    List<Mushroom> gilled = repository.findByHymenophore(Hymenophore.GILLED);

    assertAll(
        () -> assertEquals(1, gilled.size()),
        () -> assertAllFieldsEqual(MUCHOMOR, gilled.get(0))
    );
  }

  @Test
  void shouldReturnEmptyListWhenNoMushroomHasGivenHymenophore() {
    assertTrue(repository.findByHymenophore(Hymenophore.TOOTHED).isEmpty());
  }

  // --- helpers ---

  // Mushroom.equals porównuje tylko nazwę, więc żeby sprawdzić mapowanie
  // wiersza z bazy na obiekt, trzeba porównać każde pole osobno.
  private static void assertAllFieldsEqual(Mushroom expected, Mushroom actual) {
    assertAll(
        () -> assertEquals(expected.getName(), actual.getName()),
        () -> assertEquals(expected.getDescription(), actual.getDescription()),
        () -> assertEquals(expected.getEdibility(), actual.getEdibility()),
        () -> assertEquals(expected.getHymenophore(), actual.getHymenophore())
    );
  }

  private static void clearMushroomTable() throws SQLException {
    try (
        Connection connection = TEST_DATABASE.getConnection();
        Statement statement = connection.createStatement()
    ) {
      statement.executeUpdate("DELETE FROM mushroom");
    }
  }
}
