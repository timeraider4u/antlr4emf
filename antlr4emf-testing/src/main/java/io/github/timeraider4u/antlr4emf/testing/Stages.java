package io.github.timeraider4u.antlr4emf.testing;

import io.github.timeraider4u.antlr4emf.runtime.XmiFiles;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.opentest4j.AssertionFailedError;

/**
 * The four stages of an example. Each parses the example again, so each fails on its own. In update
 * mode, a stage writes its expectation file instead of comparing with it.
 *
 * @param language the language under test
 * @param rule the rule the example is parsed from
 * @param update whether to write the expectation files
 */
record Stages(Language language, String rule, boolean update) {

  /** The lexer gives the tokens in {@code example.tokens.json}. */
  void tokens(Path example) throws IOException {
    Path file = Expected.of(example, Expected.TOKENS);
    List<Tokens.Token> actual = Tokens.lex(language, Expected.read(example));
    if (update) {
      Expected.text(file, Tokens.write(actual), true, "");
      return;
    }
    String expected = Expected.read(file);
    if (!Tokens.read(expected).equals(actual)) {
      throw Expected.mismatch(file, "the lexer is wrong", expected, Tokens.write(actual));
    }
  }

  /** The example parses without errors. */
  void syntax(Path example) throws IOException {
    Parsed parsed = Parsed.parse(language, Expected.read(example), rule);
    if (!parsed.errors().isEmpty()) {
      throw new AssertionFailedError(
          "syntax errors:\n"
              + String.join("\n", parsed.errors())
              + "\ntree:\n"
              + parsed.treeText());
    }
  }

  /** The parser builds the tree in {@code example.tree}. */
  void tree(Path example) throws IOException {
    String actual = Parsed.parse(language, Expected.read(example), rule).treeText();
    Expected.text(Expected.of(example, Expected.TREE), actual, update, "the grammar is wrong");
  }

  /**
   * The tree becomes a model that survives XMI and equals the one in {@code example.xmi}, if that
   * file exists.
   */
  void model(Path example, Path temporaryFolder) throws IOException {
    Parsed parsed = Parsed.parse(language, Expected.read(example), rule);
    EObject model = language.model(parsed.tree());
    Path saved = Files.createTempFile(temporaryFolder, "model", Expected.MODEL);
    XmiFiles.save(EcoreUtil.copy(model), saved);
    if (!EcoreUtil.equals(model, XmiFiles.load(saved, model.eClass().getEPackage()))) {
      throw new AssertionFailedError("the model changed when saved as XMI and loaded again");
    }
    Path file = Expected.of(example, Expected.MODEL);
    String actual = Expected.read(saved);
    if (update) {
      Expected.text(file, actual, true, "");
    } else if (Files.exists(file)
        && !EcoreUtil.equals(model, XmiFiles.load(file, model.eClass().getEPackage()))) {
      throw Expected.mismatch(
          file,
          "the mapping is wrong; the parse tree is\n" + parsed.treeText(),
          Expected.read(file),
          actual);
    }
  }
}
