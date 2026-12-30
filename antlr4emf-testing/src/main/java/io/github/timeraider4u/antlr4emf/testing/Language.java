package io.github.timeraider4u.antlr4emf.testing;

import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.Lexer;
import org.antlr.v4.runtime.Parser;
import org.antlr.v4.runtime.TokenStream;
import org.antlr.v4.runtime.tree.ParseTree;
import org.eclipse.emf.ecore.EObject;

/**
 * A language under test: its ANTLR lexer and parser, and the code that turns a tree into a model.
 */
public interface Language {

  /**
   * The language's id, the name of its folder of examples, such as {@code dotconfig}.
   *
   * @return the id
   */
  String id();

  /**
   * The rule a whole file is parsed from, such as {@code file}.
   *
   * @return the rule's name
   */
  String startRule();

  /**
   * Creates the language's lexer.
   *
   * @param input the text to read
   * @return a new lexer
   */
  Lexer lexer(CharStream input);

  /**
   * Creates the language's parser.
   *
   * @param tokens the tokens to read
   * @return a new parser
   */
  Parser parser(TokenStream tokens);

  /**
   * Turns a parse tree into an EMF model.
   *
   * @param tree the tree of the rule a test names
   * @return the model's root object
   */
  EObject model(ParseTree tree);
}
