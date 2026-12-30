package io.github.timeraider4u.antlr4emf.testing;

import io.github.timeraider4u.antlr4emf.testing.pairs.PairsLanguage;

/** The suites in src/test/suites pass for the Pairs language. */
class PairsSuitesTest extends LanguageSuites {

  @Override
  protected Language language() {
    return new PairsLanguage();
  }
}
