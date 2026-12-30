package io.github.timeraider4u.antlr4emf.example.dotconfig;

import io.github.timeraider4u.antlr4emf.testing.Language;
import io.github.timeraider4u.antlr4emf.testing.LanguageSuites;

/** The suites in src/test/suites. */
class DotconfigSuitesTest extends LanguageSuites {

  @Override
  protected Language language() {
    return new DotconfigLanguage();
  }
}
