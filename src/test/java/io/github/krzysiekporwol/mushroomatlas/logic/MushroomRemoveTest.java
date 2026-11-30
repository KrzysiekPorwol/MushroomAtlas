package io.github.krzysiekporwol.mushroomatlas.logic;

import io.github.krzysiekporwol.mushroomatlas.repository.MushroomRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MushroomRemoveTest {

  @Mock
  MushroomRepository mushroomRepository;

  private MushroomRemove createWithInput(String input) {
    return new MushroomRemove(mushroomRepository, new Scanner(input));
  }

  @Test
  void shouldRemoveMushroomWhenExists() {
    when(mushroomRepository.remove("borowik")).thenReturn(true);
    MushroomRemove remove = createWithInput("borowik\n");

    remove.removeMushroom();

    verify(mushroomRepository).remove("borowik");
  }

  @Test
  void shouldTryToRemoveEvenWhenNotFound() {
    when(mushroomRepository.remove("kurka")).thenReturn(false);
    MushroomRemove remove = createWithInput("kurka\n");

    remove.removeMushroom();

    verify(mushroomRepository).remove("kurka");
  }
}