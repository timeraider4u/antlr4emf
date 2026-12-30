package io.github.timeraider4u.antlr4emf.testing;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.DynamicContainer;
import org.junit.jupiter.api.DynamicNode;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.io.TempDir;

/**
 * Runs the test suites of a language. Extend it once per language:
 *
 * <pre>
 * class DotconfigSuitesTest extends LanguageSuites {
 *   &#64;Override
 *   protected Language language() {
 *     return new DotconfigLanguage();
 *   }
 * }
 * </pre>
 *
 * <p>A suite is a file {@code *.suite.json} in {@code src/test/suites/} or a folder below it, next
 * to the input files it names. It gives the rule to parse from and a list of tests:
 *
 * <pre>
 * { "rule": "file",
 *   "tests": [
 *     { "name": "one assignment", "input": "A=y\n",
 *       "tokens": [{"NAME": "A"}, {"EQ": "="}, {"Y": "y"}, {"NEWLINE": "\n"}],
 *       "tree": "(file ...)",
 *       "model": {"class": "File", "line": [...]} } ] }
 * </pre>
 *
 * <p>Each test runs in stages, so a failure shows which step is wrong: tokens, if expected; syntax,
 * always; parse tree, if expected; and model, always. See {@link Example} for the keys of a test.
 */
public abstract class LanguageSuites {

  /** For the XMI files of the model stage. */
  @TempDir protected Path temporaryFolder;

  /**
   * The language under test.
   *
   * @return the language
   */
  protected abstract Language language();

  /**
   * The folder of suites, {@code src/test/suites} unless overridden. Relative paths start at the
   * module, where Gradle runs the tests.
   *
   * @return the folder
   */
  protected Path suiteFolder() {
    return Path.of("src/test/suites");
  }

  /**
   * One container per suite and per test, with one test per stage.
   *
   * @return the tests
   * @throws IOException if a suite cannot be read
   */
  @TestFactory
  public Stream<DynamicNode> suites() throws IOException {
    Path root = suiteFolder();
    List<Path> files;
    try (Stream<Path> walk = Files.walk(root)) {
      files = walk.filter(p -> p.toString().endsWith(".suite.json")).sorted().toList();
    }
    if (files.isEmpty()) {
      throw new IOException("no *.suite.json in " + root.toAbsolutePath());
    }
    List<DynamicNode> suites = new ArrayList<>();
    for (Path file : files) {
      String name = root.relativize(file).toString();
      suites.add(DynamicContainer.dynamicContainer(name, file.toUri(), tests(file).stream()));
    }
    return suites.stream();
  }

  private List<DynamicNode> tests(Path file) throws IOException {
    JsonObject suite;
    try {
      suite = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
    } catch (JsonParseException | IllegalStateException e) {
      throw new IOException(file + " is not a JSON object", e);
    }
    String rule = suite.has("rule") ? suite.get("rule").getAsString() : null;
    List<DynamicNode> tests = new ArrayList<>();
    for (JsonElement entry : suite.getAsJsonArray("tests")) {
      try {
        Example example = Example.read(entry.getAsJsonObject(), rule, file.getParent());
        tests.add(DynamicContainer.dynamicContainer(example.name(), stages(example)));
      } catch (JsonParseException e) {
        throw new IOException(file + ": " + e.getMessage(), e);
      }
    }
    return tests;
  }

  private Stream<DynamicNode> stages(Example example) {
    if (example.rule() == null) {
      throw new JsonParseException(example.name() + ": no rule, in the test or the suite");
    }
    Language language = language();
    List<DynamicNode> stages = new ArrayList<>();
    if (example.tokens() != null) {
      stages.add(DynamicTest.dynamicTest("tokens", () -> Stages.tokens(language, example)));
    }
    stages.add(DynamicTest.dynamicTest("syntax", () -> Stages.syntax(language, example)));
    if (example.tree() != null) {
      stages.add(DynamicTest.dynamicTest("parse tree", () -> Stages.tree(language, example)));
    }
    stages.add(
        DynamicTest.dynamicTest("model", () -> Stages.model(language, example, temporaryFolder)));
    return stages.stream();
  }
}
