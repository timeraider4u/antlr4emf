package io.github.timeraider4u.antlr4emf.testing;

import io.github.timeraider4u.antlr4emf.testing.pairs.PairsLanguage;

/** The examples in src/test/antlr4emf/pairs pass for the Pairs language. */
class PairsSuitesTest extends LanguageSuites {

  @Override
  protected Language language() {
    return new PairsLanguage();
  }
}
