package io.github.krzysiekporwol.mushroomatlas.model;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class HymenophoreTest {

  @ParameterizedTest(name = "{0} -> {1}")
  @CsvSource({
      "1, POROID",
      "2, GILLED",
      "3, TOOTHED",
      "4, GASTEROID"
  })
  void shouldReturnHymenophoreForKnownNumber(int number, Hymenophore expected) {
    assertEquals(Optional.of(expected), Hymenophore.fromNumber(number));
  }

  @ParameterizedTest(name = "{0}")
  @ValueSource(ints = {0, 5, -1})
  void shouldReturnEmptyForUnknownNumber(int unknownNumber) {
    assertTrue(Hymenophore.fromNumber(unknownNumber).isEmpty());
  }

  @ParameterizedTest(name = "{0}")
  @EnumSource()
  void shouldFindEveryHymenophoreByItsOwnNumber(Hymenophore hymenophore) {
    assertEquals(Optional.of(hymenophore), Hymenophore.fromNumber(hymenophore.getNumber()));
  }
}
