package io.github.timeraider4u.antlr4emf.example.dotconfig;

import io.github.timeraider4u.antlr4emf.testing.Language;
import io.github.timeraider4u.antlr4emf.testing.LanguageSuites;

/** The examples in src/test/antlr4emf/dotconfig. */
class DotconfigSuitesTest extends LanguageSuites {

  @Override
  protected Language language() {
    return new DotconfigLanguage();
  }
}
