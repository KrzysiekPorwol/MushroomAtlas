package io.github.krzysiekporwol.mushroomatlas.model;

import io.github.krzysiekporwol.mushroomatlas.exception.InvalidMushroomDataException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import nl.jqno.equalsverifier.EqualsVerifier;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class MushroomTest {

  private static final String NAME_VALID = "Borowik";
  private static final String DESCRIPTION_VALID = "Poprawny opis";
  private static final Edibility EDIBILITY_VALID = Edibility.EDIBLE;
  private static final Hymenophore HYMENOPHORE_VALID = Hymenophore.POROID;

  @Test
  void shouldCreateMushroom() {
    Mushroom validMushroom = new Mushroom("  Bor  ", "  XyZ      ", EDIBILITY_VALID, HYMENOPHORE_VALID);

    assertAll(
        () -> assertEquals("bor", validMushroom.getName()),
        () -> assertEquals("xyz", validMushroom.getDescription()),
        () -> assertEquals(EDIBILITY_VALID, validMushroom.getEdibility()),
        () -> assertEquals(HYMENOPHORE_VALID, validMushroom.getHymenophore())
    );
  }

  @ParameterizedTest
  @ValueSource(strings = {"ab", "   ", "", "    cd      "})
  void shouldThrowWhenNameIsInvalid(String invalidName) {
    assertThrows(InvalidMushroomDataException.class, () -> new Mushroom(invalidName, DESCRIPTION_VALID, EDIBILITY_VALID, HYMENOPHORE_VALID));
  }

  @ParameterizedTest
  @ValueSource(strings = {"ab", "   ", "", "    cd      "})
  void shouldThrowWhenDescriptionIsInvalid(String invalidDescription) {
    assertThrows(
        InvalidMushroomDataException.class,
        () -> new Mushroom(NAME_VALID, invalidDescription, EDIBILITY_VALID, HYMENOPHORE_VALID));
  }

//  // Tutaj moge rowniez zwykly Test i po prostu podac null jako wartosc.
//  @ParameterizedTest
//  @NullSource
//  void shouldThrowWhenNameIsNull(String nullName) {
//    assertThrows(
//       NullPointerException.class,
//        () -> new Mushroom(nullName, DESCRIPTION_VALID, Edibility.EDIBLE, Hymenophore.GASTEROID));
//  }

  @ParameterizedTest(name = "{0} = null")
  @MethodSource("nullScenarios")
  void shouldThrowNullPointerExceptionWhenArgumentIsNull(
      String field, String name, String description, Edibility edibility, Hymenophore hymenophore) {

    assertThrows(NullPointerException.class,
        () -> new Mushroom(name, description, edibility, hymenophore));
  }

  static Stream<Arguments> nullScenarios() {
    return Stream.of(
        Arguments.of("name", null, DESCRIPTION_VALID, Edibility.EDIBLE, Hymenophore.GASTEROID),
        Arguments.of("description", NAME_VALID, null, Edibility.EDIBLE, Hymenophore.GASTEROID),
        Arguments.of("edibility", NAME_VALID, DESCRIPTION_VALID, null, Hymenophore.GASTEROID),
        Arguments.of("hymenophore", NAME_VALID, DESCRIPTION_VALID, Edibility.EDIBLE, null)
    );
  }

  @Test
  void equalsContract() {
    EqualsVerifier.forClass(Mushroom.class).usingGetClass().withOnlyTheseFields("name").verify();
    // Drugi sposób, gdzie wykluczasz pola a nie wskazujesz:
    // EqualsVerifier.forClass(Mushroom.class).usingGetClass().withIgnoredFields("description", "edibility", "hymenophore").verify();
  }

  @Test
  void shouldReturnNegativeWhenNameIsAlphabeticallyEarlier() {
    Mushroom borowik = mushroomNamed("borowik");
    Mushroom kania = mushroomNamed("kania");

    assertTrue(borowik.compareTo(kania) < 0);
  }

  @Test
  void shouldReturnPositiveWhenNameIsAlphabeticallyLater() {
    Mushroom kania = mushroomNamed("kania");
    Mushroom borowik = mushroomNamed("borowik");

    assertTrue(kania.compareTo(borowik) > 0);
  }

  @Test
  void shouldReturnZeroWhenNamesAreEqualEvenIfOtherFieldsDiffer() {
    Mushroom first = new Mushroom("kania", "Pierwszy opis", Edibility.EDIBLE, Hymenophore.GILLED);
    Mushroom second = new Mushroom("kania", "Zupełnie inny opis", Edibility.POISONOUS, Hymenophore.POROID);

    assertEquals(0, first.compareTo(second));
  }

  @Test
  void shouldReturnNegativeWhenNameIsPrefixOfOtherName() {
    Mushroom kania = mushroomNamed("kania");
    Mushroom kaniak = mushroomNamed("kaniak");

    assertTrue(kania.compareTo(kaniak) < 0);
  }

  @Test
  void shouldSortMushroomsAlphabeticallyByName() {
    List<Mushroom> mushrooms = new ArrayList<>(List.of(
        mushroomNamed("muchomor"),
        mushroomNamed("borowik"),
        mushroomNamed("pieczarka"),
        mushroomNamed("kania"),
        mushroomNamed("kurka")
    ));

    List<Mushroom> expected = List.of(
        mushroomNamed("borowik"),
        mushroomNamed("kania"),
        mushroomNamed("kurka"),
        mushroomNamed("muchomor"),
        mushroomNamed("pieczarka")
    );

    Collections.sort(mushrooms);

    assertEquals(expected, mushrooms);
  }

  private static Mushroom mushroomNamed(String name) {
    return new Mushroom(name, DESCRIPTION_VALID, EDIBILITY_VALID, HYMENOPHORE_VALID);
  }

}