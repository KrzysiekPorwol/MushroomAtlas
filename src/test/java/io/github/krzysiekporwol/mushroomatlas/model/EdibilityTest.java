package io.github.krzysiekporwol.mushroomatlas.model;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class EdibilityTest {

  @ParameterizedTest(name = "{0} -> {1}")
  @CsvSource({
      "1, EDIBLE",
      "2, INEDIBLE",
      "3, POISONOUS"
  })
  void shouldReturnEdibilityForKnownNumber(int number, Edibility expected) {
    assertEquals(Optional.of(expected), Edibility.fromNumber(number));
  }

  @ParameterizedTest(name = "{0}")
  @ValueSource(ints = {0, 4, -1})
  void shouldReturnEmptyForUnknownNumber(int unknownNumber) {
    assertTrue(Edibility.fromNumber(unknownNumber).isEmpty());
  }

  @ParameterizedTest(name = "{0}")
  @EnumSource()
  void shouldFindEveryEdibilityByItsOwnNumber(Edibility edibility) {
    assertEquals(Optional.of(edibility), Edibility.fromNumber(edibility.getNumber()));
  }
}
