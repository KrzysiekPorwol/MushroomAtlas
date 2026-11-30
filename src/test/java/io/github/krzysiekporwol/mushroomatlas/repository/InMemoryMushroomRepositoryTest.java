package io.github.krzysiekporwol.mushroomatlas.repository;

import io.github.krzysiekporwol.mushroomatlas.model.Edibility;
import io.github.krzysiekporwol.mushroomatlas.model.Hymenophore;
import io.github.krzysiekporwol.mushroomatlas.model.Mushroom;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryMushroomRepositoryTest {

  private static final Mushroom BOROWIK = new Mushroom(
      "borowik", "Poprawny opis", Edibility.EDIBLE, Hymenophore.POROID
  );
  private static final Mushroom KOZLARZ = new Mushroom(
      "kozlarz babka", "Poprawny opis", Edibility.EDIBLE, Hymenophore.POROID
  );
  private static final Mushroom MUCHOMOR = new Mushroom(
      "muchomor", "Poprawny opis", Edibility.POISONOUS, Hymenophore.GILLED
  );

  private InMemoryMushroomRepository repository;

  @BeforeEach
  void setUp() {
    repository = new InMemoryMushroomRepository(Set.of(BOROWIK, MUCHOMOR, KOZLARZ));
  }

  // --- findByName ---

  @Test
  void shouldFindMushroomByNameWhenItExists() {
    assertEquals(Optional.of(MUCHOMOR), repository.findByName("muchomor"));
  }

  @Test
  void shouldReturnEmptyWhenMushroomWithNameDoesNotExist() {
    assertTrue(repository.findByName("kania").isEmpty());
  }

  @Test
  void shouldAddNewMushroom() {
    Mushroom kania = new Mushroom("kania", "Poprawny opis", Edibility.EDIBLE, Hymenophore.GILLED);

    repository.add(kania);

    assertAll(
        () -> assertEquals(Optional.of(kania), repository.findByName("kania")),
        () -> assertEquals(4, repository.getAll().size())
    );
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
  void shouldNotChangeRepositoryWhenReturnedSetIsModified() {
    repository.getAll().clear();

    assertEquals(3, repository.getAll().size());
  }

  @Test
  void shouldReturnOnlyMushroomsWithGivenEdibility() {
    assertEquals(List.of(BOROWIK, KOZLARZ), repository.findByEdibility(Edibility.EDIBLE));
  }

  @Test
  void shouldReturnEmptyListWhenNoMushroomHasGivenEdibility() {
    assertTrue(repository.findByEdibility(Edibility.INEDIBLE).isEmpty());
  }

  @Test
  void shouldReturnOnlyMushroomsWithGivenHymenophore() {
    assertEquals(List.of(MUCHOMOR), repository.findByHymenophore(Hymenophore.GILLED));
  }

  @Test
  void shouldReturnEmptyListWhenNoMushroomHasGivenHymenophore() {
    assertTrue(repository.findByHymenophore(Hymenophore.TOOTHED).isEmpty());
  }
}
