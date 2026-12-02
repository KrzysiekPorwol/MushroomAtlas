package io.github.krzysiekporwol.mushroomatlas.logic;

import io.github.krzysiekporwol.mushroomatlas.exception.MushroomAlreadyExistsException;
import io.github.krzysiekporwol.mushroomatlas.model.Edibility;
import io.github.krzysiekporwol.mushroomatlas.model.Hymenophore;
import io.github.krzysiekporwol.mushroomatlas.model.Mushroom;
import io.github.krzysiekporwol.mushroomatlas.repository.MushroomRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MushroomCreatorTest {
  @Mock
  MushroomRepository mushroomRepository;

  @Captor
  ArgumentCaptor<Mushroom> mushroomCaptor;

  @Test
  void shouldSaveMushroomWithDataEnteredByUser() {
    MushroomCreator mushroomCreator = createWithInput("borowik\nsmaczny\n1\n1\n");

    mushroomCreator.makeMushroom();

    verify(mushroomRepository).add(mushroomCaptor.capture());
    Mushroom capturedMushroom = mushroomCaptor.getValue();
    assertAll(
        () -> assertEquals("borowik", capturedMushroom.getName()),
        () -> assertEquals("smaczny", capturedMushroom.getDescription()),
        () -> assertEquals(Edibility.EDIBLE, capturedMushroom.getEdibility()),
        () -> assertEquals(Hymenophore.POROID, capturedMushroom.getHymenophore())
    );
  }

  @ParameterizedTest(name = "''{0}'' -> borowik")
  @ValueSource(strings = {"   Borowik    ", "BOROWiK", "   bOROWIk", "    borowik "})
  void shouldNormalizeNameBeforeSaving(String mushroomName) {
    MushroomCreator mushroomCreator = createWithInput(mushroomName + "\nsmaczny\n1\n1\n");

    mushroomCreator.makeMushroom();

    verify(mushroomRepository).add(mushroomCaptor.capture());
    Mushroom capturedMushroom = mushroomCaptor.getValue();
    assertEquals("borowik", capturedMushroom.getName());
  }

  @ParameterizedTest(name = "blank name ''{0}'' is rejected")
  @ValueSource(strings = {"", "   ", "\t"})
  void shouldAskAgainWhenNameIsBlank(String blankName) {
    MushroomCreator mushroomCreator = createWithInput(blankName + "\nborowik\nsmaczny\n1\n1\n");

    mushroomCreator.makeMushroom();

    verify(mushroomRepository).add(mushroomCaptor.capture());
    assertEquals("borowik", mushroomCaptor.getValue().getName());
  }

  @ParameterizedTest(name = "too short name ''{0}'' is rejected")
  @ValueSource(strings = {"a", "ab", "  ab  "})
  void shouldAskAgainWhenNameIsShorterThanMinLength(String shortName) {
    MushroomCreator mushroomCreator = createWithInput(shortName + "\nborowik\nsmaczny\n1\n1\n");

    mushroomCreator.makeMushroom();

    verify(mushroomRepository).add(mushroomCaptor.capture());
    assertEquals("borowik", mushroomCaptor.getValue().getName());
  }

  @ParameterizedTest
  @ValueSource(strings = {"asd", "5", "0"})
  void shouldAskAgainWhenEdibilityIsInvalid(String edibility) {
    MushroomCreator mushroomCreator = createWithInput("borowik\nsmaczny\n" + edibility + "\n1\n3\n");

    mushroomCreator.makeMushroom();

    verify(mushroomRepository).add(mushroomCaptor.capture());
    assertEquals(Edibility.EDIBLE, mushroomCaptor.getValue().getEdibility());
  }

  @ParameterizedTest
  @ValueSource(strings = {"asd", "5", "0"})
  void shouldAskAgainWhenHymenophoreIsInvalid(String hymenophore) {
    MushroomCreator mushroomCreator = createWithInput("borowik\nsmaczny\n1\n" + hymenophore + "\n3\n");

    mushroomCreator.makeMushroom();

    verify(mushroomRepository).add(mushroomCaptor.capture());
    assertEquals(Hymenophore.TOOTHED, mushroomCaptor.getValue().getHymenophore());
  }

  @Test
  void mushroomAlreadyExists() {
    doThrow(new MushroomAlreadyExistsException("Taki grzyb już istnieje", null)).when(mushroomRepository).add(any(Mushroom.class));

    MushroomCreator mushroomCreator = createWithInput("borowik\nsmaczny\n1\n1\n");

    assertDoesNotThrow(() -> mushroomCreator.makeMushroom());
    verify(mushroomRepository).add(mushroomCaptor.capture());
    assertEquals("borowik", mushroomCaptor.getValue().getName());
  }

  private MushroomCreator createWithInput(String input) {
    return new MushroomCreator(mushroomRepository, new Scanner(input));
  }

}