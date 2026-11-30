package io.github.krzysiekporwol.mushroomatlas.model;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class MenuTest {

  @ParameterizedTest(name = "{0} -> {1}")
  @CsvSource({
      "0, EXIT",
      "1, SEARCH_MUSHROOM",
      "2, SHOW_ALL_MUSHROOMS",
      "3, FILTER_MUSHROOMS",
      "4, ADD_MUSHROOM",
      "5, REMOVE_MUSHROOM"
  })
  void shouldReturnMenuOptionForKnownNumber(int number, Menu expected) {
    assertEquals(Optional.of(expected), Menu.fromNumber(number));
  }

  @ParameterizedTest(name = "{0}")
  @ValueSource(ints = {-1, 6, 100})
  void shouldReturnEmptyForUnknownNumber(int unknownNumber) {
    assertTrue(Menu.fromNumber(unknownNumber).isEmpty());
  }

  @ParameterizedTest(name = "{0}")
  @EnumSource()
  void shouldFindEveryMenuOptionByItsOwnNumber(Menu option) {
    assertEquals(Optional.of(option), Menu.fromNumber(option.getNumber()));
  }
}
