package io.github.timeraider4u.antlr4emf.testing;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Lexer;
import org.antlr.v4.runtime.Parser;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;
import org.antlr.v4.runtime.tree.ParseTree;

/**
 * A text parsed from one rule, with the syntax errors of lexer and parser.
 *
 * @param parser the parser, which knows the rule names
 * @param tree the tree of the rule
 * @param errors the syntax errors, as {@code line:column message}
 */
record Parsed(Parser parser, ParseTree tree, List<String> errors) {

  /** Parses a text from the named rule. */
  static Parsed parse(Language language, String text, String rule) {
    List<String> errors = new ArrayList<>();
    BaseErrorListener listener =
        new BaseErrorListener() {
          @Override
          public void syntaxError(
              Recognizer<?, ?> recognizer,
              Object offendingSymbol,
              int line,
              int column,
              String message,
              RecognitionException e) {
            errors.add(line + ":" + column + " " + message);
          }
        };
    Lexer lexer = language.lexer(CharStreams.fromString(text));
    lexer.removeErrorListeners();
    lexer.addErrorListener(listener);
    Parser parser = language.parser(new CommonTokenStream(lexer));
    parser.removeErrorListeners();
    parser.addErrorListener(listener);
    return new Parsed(parser, invoke(parser, rule), errors);
  }

  /** The tree in ANTLR's notation, such as {@code (file (line ...) <EOF>)}. */
  String treeText() {
    return tree.toStringTree(parser);
  }

  private static ParseTree invoke(Parser parser, String rule) {
    try {
      return (ParseTree) parser.getClass().getMethod(rule).invoke(parser);
    } catch (InvocationTargetException e) {
      throw new IllegalStateException("rule " + rule + " failed", e.getCause());
    } catch (ReflectiveOperationException e) {
      throw new IllegalArgumentException(
          parser.getClass().getSimpleName() + " has no rule " + rule, e);
    }
  }
}
