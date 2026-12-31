package io.github.timeraider4u.antlr4emf.testing;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.Lexer;
import org.antlr.v4.runtime.Vocabulary;

/** The tokens of an example, those on hidden channels included, as JSON. */
final class Tokens {

  private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();

  /**
   * One token.
   *
   * @param type the token type's symbolic name, such as {@code NAME}, or its literal
   * @param text the token's text
   */
  record Token(String type, String text) {}

  private Tokens() {}

  /** The tokens the lexer gives for a text. */
  static List<Token> lex(Language language, String text) {
    Lexer lexer = language.lexer(CharStreams.fromString(text));
    lexer.removeErrorListeners();
    Vocabulary vocabulary = lexer.getVocabulary();
    List<Token> tokens = new ArrayList<>();
    for (org.antlr.v4.runtime.Token token : lexer.getAllTokens()) {
      String type = vocabulary.getSymbolicName(token.getType());
      tokens.add(
          new Token(
              type != null ? type : vocabulary.getDisplayName(token.getType()), token.getText()));
    }
    return tokens;
  }

  /** Reads the JSON of an expectation file. */
  static List<Token> read(String json) {
    List<Token> tokens = GSON.fromJson(json, new TypeToken<List<Token>>() {}.getType());
    if (tokens == null || tokens.stream().anyMatch(t -> t == null || t.type() == null)) {
      throw new JsonParseException("expected a JSON array of {\"type\": ..., \"text\": ...}");
    }
    return tokens;
  }

  /** Writes tokens as JSON, one token a line. */
  static String write(List<Token> tokens) {
    return tokens.stream()
        .map(GSON::toJson)
        .collect(Collectors.joining(",\n  ", tokens.isEmpty() ? "[" : "[\n  ", "\n]\n"));
  }
}
