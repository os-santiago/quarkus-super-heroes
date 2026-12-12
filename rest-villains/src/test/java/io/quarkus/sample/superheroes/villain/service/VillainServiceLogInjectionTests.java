package io.quarkus.sample.superheroes.villain.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import jakarta.inject.Inject;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import io.quarkus.panache.mock.PanacheMock;
import io.quarkus.test.junit.QuarkusTest;

import io.quarkus.sample.superheroes.villain.Villain;

@QuarkusTest
class VillainServiceLogInjectionTests {
  private static final String FORGED = "bad\r\n2024-01-01 INFO forged entry";

  @Inject
  VillainService villainService;

  private Logger logger;
  private Level originalLevel;
  private Handler handler;
  private final List<String> messages = Collections.synchronizedList(new ArrayList<>());

  @BeforeEach
  void setUp() {
    this.messages.clear();
    this.logger = Logger.getLogger(VillainService.class.getName());
    this.originalLevel = this.logger.getLevel();
    this.logger.setLevel(Level.ALL);
    this.handler = new Handler() {
      @Override
      public void publish(LogRecord record) {
        var message = record.getMessage();
        var params = record.getParameters();
        if ((params != null) && (params.length > 0)) {
          try {
            message = String.format(message, params);
          }
          catch (RuntimeException e) {
            message = message + " " + java.util.Arrays.toString(params);
          }
        }
        messages.add(message);
      }

      @Override
      public void flush() {
      }

      @Override
      public void close() {
      }
    };
    this.handler.setLevel(Level.ALL);
    this.logger.addHandler(this.handler);
  }

  @AfterEach
  void tearDown() {
    this.logger.removeHandler(this.handler);
    this.logger.setLevel(this.originalLevel);
  }

  private void assertSanitizedLogged() {
    assertThat(this.messages)
      .isNotEmpty()
      .anySatisfy(m -> assertThat(m).contains("bad"))
      .allSatisfy(m -> assertThat(m).doesNotContain("\r").doesNotContain("\n"));
  }

  @Test
  void findAllVillainsHavingNameDoesNotLogRawNewlines() {
    PanacheMock.mock(Villain.class);
    when(Villain.listAllWhereNameLike(eq(FORGED))).thenReturn(List.of());

    assertThat(this.villainService.findAllVillainsHavingName(FORGED)).isEmpty();

    assertSanitizedLogged();
  }

  @Test
  void countAllVillainsHavingNameDoesNotLogRawNewlines() {
    PanacheMock.mock(Villain.class);
    when(Villain.countWhereNameLike(eq(FORGED))).thenReturn(0L);

    assertThat(this.villainService.countAllVillainsHavingName(FORGED)).isZero();

    assertSanitizedLogged();
  }

  @Test
  void countVillainsWithMinLevelDoesNotLogRawNewlines() {
    PanacheMock.mock(Villain.class);
    when(Villain.listAllWhereNameLike(eq(FORGED))).thenReturn(List.of());

    assertThat(this.villainService.countVillainsWithMinLevel(FORGED, 5)).isZero();

    assertSanitizedLogged();
  }
}
