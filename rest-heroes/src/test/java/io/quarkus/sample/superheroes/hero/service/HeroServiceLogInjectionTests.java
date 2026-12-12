package io.quarkus.sample.superheroes.hero.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import jakarta.inject.Inject;

import org.jboss.logmanager.ExtLogRecord;
import org.junit.jupiter.api.Test;

import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;

import io.quarkus.sample.superheroes.hero.repository.HeroRepository;

import io.smallrye.mutiny.Uni;
import io.smallrye.mutiny.helpers.test.UniAssertSubscriber;

@QuarkusTest
class HeroServiceLogInjectionTests {
  @Inject
  HeroService heroService;

  @InjectMock
  HeroRepository heroRepository;

  @Test
  void findAllHeroesHavingNameDoesNotLogRawLineBreaks() {
    var name = "abc\r\nINFO forged log line";
    when(this.heroRepository.listAllWhereNameLike(eq(name))).thenReturn(Uni.createFrom().item(List.of()));

    var messages = Collections.synchronizedList(new ArrayList<String>());
    var handler = new Handler() {
      @Override
      public void publish(LogRecord record) {
        messages.add((record instanceof ExtLogRecord ext) ? ext.getFormattedMessage() : record.getMessage());
      }

      @Override
      public void flush() {
      }

      @Override
      public void close() {
      }
    };
    handler.setLevel(Level.ALL);

    var logger = Logger.getLogger(HeroService.class.getName());
    var oldLevel = logger.getLevel();
    logger.setLevel(Level.ALL);
    logger.addHandler(handler);

    try {
      this.heroService.findAllHeroesHavingName(name)
        .subscribe().withSubscriber(UniAssertSubscriber.create())
        .assertSubscribed()
        .awaitItem(Duration.ofSeconds(5));
    }
    finally {
      logger.removeHandler(handler);
      logger.setLevel(oldLevel);
    }

    assertThat(messages)
      .filteredOn(m -> m != null && m.contains("Finding all heroes having name"))
      .isNotEmpty()
      .allSatisfy(m -> assertThat(m).doesNotContain("\r").doesNotContain("\n"));
  }
}
