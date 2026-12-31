package io.github.timeraider4u.antlr4emf.example.dotconfig;

import at.jku.weiner.kefax.dotconfig.DotconfigLexer;
import at.jku.weiner.kefax.dotconfig.DotconfigParser;
import io.github.timeraider4u.antlr4emf.testing.Language;
import java.util.List;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.Lexer;
import org.antlr.v4.runtime.Parser;
import org.antlr.v4.runtime.TokenStream;
import org.antlr.v4.runtime.tree.ParseTree;
import org.eclipse.emf.ecore.EObject;

/** The .config language for antlr4emf-testing. */
final class DotconfigLanguage implements Language {

  @Override
  public String id() {
    return "dotconfig";
  }

  @Override
  public List<String> filePatterns() {
    return List.of("*.config");
  }

  @Override
  public Lexer lexer(CharStream input) {
    return new DotconfigLexer(input);
  }

  @Override
  public Parser parser(TokenStream tokens) {
    return new DotconfigParser(tokens);
  }

  @Override
  public EObject model(ParseTree tree) {
    return Dotconfig.model(tree);
  }
}
