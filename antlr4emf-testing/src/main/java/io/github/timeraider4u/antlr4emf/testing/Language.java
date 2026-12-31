package io.github.timeraider4u.antlr4emf.testing;

import java.util.List;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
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
   * The patterns of the file names that are examples, such as {@code *.config}, as {@link
   * java.nio.file.FileSystem#getPathMatcher glob} patterns matched against the name alone.
   *
   * @return the patterns
   */
  List<String> filePatterns();

  /**
   * The rule every example is parsed from: unless overridden, the first parser rule of the grammar.
   *
   * @return the rule's name
   */
  default String startRule() {
    return parser(new CommonTokenStream(lexer(CharStreams.fromString("")))).getRuleNames()[0];
  }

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
   * @param tree the tree of the start rule
   * @return the model's root object
   */
  EObject model(ParseTree tree);
}
