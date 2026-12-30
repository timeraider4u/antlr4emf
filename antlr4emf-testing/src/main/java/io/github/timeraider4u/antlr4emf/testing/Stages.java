package io.github.timeraider4u.antlr4emf.testing;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.github.timeraider4u.antlr4emf.runtime.XmiFiles;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.Lexer;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.Vocabulary;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.opentest4j.AssertionFailedError;

/** The four stages of a test. Each parses the input again, so each fails on its own. */
final class Stages {

  private Stages() {}

  /** The lexer gives the expected tokens, those on hidden channels included. */
  static void tokens(Language language, Example example) {
    Lexer lexer = language.lexer(CharStreams.fromString(example.input()));
    lexer.removeErrorListeners();
    Vocabulary vocabulary = lexer.getVocabulary();
    JsonArray actual = new JsonArray();
    for (Token token : lexer.getAllTokens()) {
      JsonObject entry = new JsonObject();
      entry.addProperty(typeName(vocabulary, token.getType()), token.getText());
      actual.add(entry);
    }
    check("the lexer is wrong: other tokens", example.tokens(), actual);
  }

  /** The input parses without errors. */
  static void syntax(Language language, Example example) {
    Parsed parsed = Parsed.parse(language, example.input(), example.rule());
    if (!parsed.errors().isEmpty()) {
      throw new AssertionFailedError(
          "syntax errors:\n" + String.join("\n", parsed.errors()) + "\ntree: " + parsed.treeText());
    }
  }

  /** The parser builds the expected tree. */
  static void tree(Language language, Example example) {
    String actual = Parsed.parse(language, example.input(), example.rule()).treeText();
    if (!actual.equals(example.tree())) {
      throw new AssertionFailedError(
          "the grammar is wrong: another parse tree", example.tree(), actual);
    }
  }

  /** The tree becomes the expected model, which is saved as XMI and loads again unchanged. */
  static void model(Language language, Example example, Path folder) throws IOException {
    Parsed parsed = Parsed.parse(language, example.input(), example.rule());
    EObject model = language.model(parsed.tree());
    check(
        "the mapping is wrong: another model; the parse tree is\n" + parsed.treeText(),
        example.model(),
        ModelJson.of(model));
    Path file = Files.createTempFile(folder, "model", ".xmi");
    EObject copy = EcoreUtil.copy(model);
    XmiFiles.save(copy, file);
    EObject loaded = XmiFiles.load(file, model.eClass().getEPackage());
    if (!EcoreUtil.equals(model, loaded)) {
      throw new AssertionFailedError(
          "the model changed in XMI",
          ModelJson.pretty(ModelJson.of(model)),
          ModelJson.pretty(ModelJson.of(loaded)));
    }
  }

  private static String typeName(Vocabulary vocabulary, int type) {
    String name = vocabulary.getSymbolicName(type);
    return name != null ? name : vocabulary.getDisplayName(type);
  }

  private static void check(String message, JsonElement expected, JsonElement actual) {
    if (!expected.equals(actual)) {
      throw new AssertionFailedError(message, ModelJson.pretty(expected), ModelJson.pretty(actual));
    }
  }
}
