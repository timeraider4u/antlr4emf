package io.github.timeraider4u.antlr4emf.testing;

import io.github.timeraider4u.antlr4emf.runtime.XmiFiles;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.opentest4j.AssertionFailedError;

/**
 * One example and its four stages. The example is lexed, parsed and turned into a model once, by
 * whichever stage runs first, which also writes the actual files: none if the example has syntax
 * errors, only tokens and tree if building the model fails, else all three.
 */
final class Example {

  private final Language language;
  private final String rule;
  private final Path file;
  private final Path actual;
  private Output output;

  /**
   * What the example gave.
   *
   * @param tokens the lexer's tokens
   * @param parsed the parse tree and the syntax errors
   * @param model the model, or null if it was not built
   * @param modelError why building the model failed, or null
   */
  record Output(
      List<Tokens.Token> tokens, Parsed parsed, EObject model, RuntimeException modelError) {}

  /**
   * @param language the language under test
   * @param rule the rule the example is parsed from
   * @param file the example
   * @param actual where its actual files go, without their suffix
   */
  Example(Language language, String rule, Path file, Path actual) {
    this.language = language;
    this.rule = rule;
    this.file = file;
    this.actual = actual;
  }

  /** The file next to the example that holds an expectation, such as {@code foo.config.xmi}. */
  Path expected(String suffix) {
    return Expected.of(file, suffix);
  }

  /** The actual file that an expectation is compared with. */
  Path actual(String suffix) {
    return Expected.of(actual, suffix);
  }

  Output output() throws IOException {
    if (output == null) {
      output = run();
    }
    return output;
  }

  private Output run() throws IOException {
    String text = Expected.read(file);
    List<Tokens.Token> tokens = Tokens.lex(language, text);
    Parsed parsed = Parsed.parse(language, text, rule);
    if (!parsed.errors().isEmpty()) {
      return new Output(tokens, parsed, null, null);
    }
    Files.createDirectories(actual.getParent());
    write(Expected.TOKENS, Tokens.write(tokens));
    write(Expected.TREE, parsed.treeText());
    EObject model;
    try {
      model = language.model(parsed.tree());
    } catch (RuntimeException e) {
      return new Output(tokens, parsed, null, e);
    }
    XmiFiles.save(EcoreUtil.copy(model), actual(Expected.MODEL));
    return new Output(tokens, parsed, model, null);
  }

  private void write(String suffix, String text) throws IOException {
    Files.writeString(actual(suffix), text, StandardCharsets.UTF_8);
  }

  /** The lexer gives the tokens in {@code foo.config.tokens.json}, compared as JSON. */
  void tokens() throws IOException {
    List<Tokens.Token> tokens = output().tokens();
    Path file = expected(Expected.TOKENS);
    String expected = Expected.read(file);
    if (!Tokens.read(expected).equals(tokens)) {
      throw Expected.mismatch(
          file, actual(Expected.TOKENS), "the lexer is wrong", expected, Tokens.write(tokens));
    }
  }

  /** The example lexes and parses without errors. */
  void syntax() throws IOException {
    Parsed parsed = output().parsed();
    if (!parsed.errors().isEmpty()) {
      throw new AssertionFailedError(
          "syntax errors:\n"
              + String.join("\n", parsed.errors())
              + "\ntree:\n"
              + parsed.treeText());
    }
  }

  /** The parser builds the tree in {@code foo.config.tree}, compared as text. */
  void tree() throws IOException {
    String tree = output().parsed().treeText();
    Path file = expected(Expected.TREE);
    String expected = Expected.read(file);
    if (!expected.equals(tree)) {
      throw Expected.mismatch(file, actual(Expected.TREE), "the grammar is wrong", expected, tree);
    }
  }

  /**
   * The model survives XMI and equals the one in {@code foo.config.xmi}, which must exist. Both are
   * compared as models, so the expected file may be formatted in any way.
   */
  void model() throws IOException {
    Output output = output();
    String tree = output.parsed().treeText();
    if (!output.parsed().errors().isEmpty()) {
      throw new AssertionFailedError("no model, as the example has syntax errors");
    }
    if (output.modelError() != null) {
      throw new AssertionFailedError(
          "building the model failed; the parse tree is\n" + tree, output.modelError());
    }
    EObject model = output.model();
    EPackage metamodel = model.eClass().getEPackage();
    Path actualFile = actual(Expected.MODEL);
    if (!EcoreUtil.equals(model, XmiFiles.load(actualFile, metamodel))) {
      throw new AssertionFailedError(
          "the model changed when saved as XMI and loaded again; see " + actualFile);
    }
    Path file = expected(Expected.MODEL);
    if (!Files.exists(file)) {
      throw new AssertionFailedError(
          "no expected model "
              + file.getFileName()
              + ": copy "
              + actualFile
              + " next to the example if it is right");
    }
    if (!EcoreUtil.equals(model, XmiFiles.load(file, metamodel))) {
      throw Expected.mismatch(
          file,
          actualFile,
          "the mapping is wrong; the parse tree is\n" + tree,
          Expected.read(file),
          Expected.read(actualFile));
    }
  }
}
