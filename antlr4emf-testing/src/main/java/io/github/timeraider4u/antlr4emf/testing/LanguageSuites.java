package io.github.timeraider4u.antlr4emf.testing;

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
import org.opentest4j.AssertionFailedError;

/**
 * Runs the examples of a language. Extend it once per language:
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
 * <p>The examples live in {@code src/test/antlr4emf/<language id>/}, one file per test, in a folder
 * {@code valid/}: each must parse from the start rule without errors. Any other folder there is a
 * group that holds {@code valid/} and groups again, such as {@code basic/valid/}. Under {@code
 * rules/<rule>/}, examples are parsed from that rule instead, such as {@code
 * rules/assignment/valid/hex.config}. Other files, such as {@code .gitkeep}, are left alone.
 *
 * <p>Each example runs in stages, so a failure shows which step is wrong. Next to {@code
 * foo.config}:
 *
 * <ol>
 *   <li>{@code foo.config.tokens.json}, if it exists, holds the expected tokens;
 *   <li>the syntax is always checked;
 *   <li>{@code foo.config.tree}, if it exists, holds the expected parse tree;
 *   <li>the model must survive XMI, and equal {@code foo.config.xmi} if that exists.
 * </ol>
 *
 * <p>Run the tests with {@code -Dantlr4emf.updateExpected=true} to write the expectation files from
 * the current output: this rewrites those that exist and creates the model files for every example.
 * Review the diff before committing.
 */
public abstract class LanguageSuites {

  /** The system property that turns on writing the expectation files. */
  public static final String UPDATE_PROPERTY = "antlr4emf.updateExpected";

  private static final String VALID = "valid";
  private static final String RULES = "rules";

  /** For the XMI files of the model stage. */
  @TempDir protected Path temporaryFolder;

  /**
   * The language under test.
   *
   * @return the language
   */
  protected abstract Language language();

  /**
   * The language's folder of examples, {@code src/test/antlr4emf/<language id>} unless overridden.
   * Relative paths start at the module, where Gradle runs the tests.
   *
   * @return the folder
   */
  protected Path suitesRoot() {
    return Path.of("src", "test", "antlr4emf", language().id());
  }

  /**
   * Whether to write the expectation files instead of comparing with them.
   *
   * @return the value of the system property {@value #UPDATE_PROPERTY}
   */
  protected boolean updateExpected() {
    return Boolean.getBoolean(UPDATE_PROPERTY);
  }

  /**
   * One container per folder and per example, with one test per stage.
   *
   * @return the tests
   * @throws IOException if a folder cannot be listed
   */
  @TestFactory
  public Stream<DynamicNode> suites() throws IOException {
    Path root = suitesRoot();
    if (!Files.isDirectory(root)) {
      return Stream.of(
          DynamicTest.dynamicTest(
              "examples folder exists",
              () -> {
                throw new AssertionFailedError("no examples folder at " + root.toAbsolutePath());
              }));
    }
    List<DynamicNode> nodes = new ArrayList<>();
    for (Path dir : directories(root)) {
      String name = dir.getFileName().toString();
      if (name.equals(RULES)) {
        List<DynamicNode> rules = new ArrayList<>();
        for (Path rule : directories(dir)) {
          String ruleName = rule.getFileName().toString();
          rules.add(container(ruleName, rule, folder(rule, ruleName)));
        }
        nodes.add(container(name, dir, rules));
      } else {
        nodes.add(container(name, dir, folder(dir, language().startRule())));
      }
    }
    return nodes.stream();
  }

  /** The examples in {@code valid/}, or the groups of a folder. */
  private List<DynamicNode> folder(Path dir, String rule) throws IOException {
    List<DynamicNode> nodes = new ArrayList<>();
    if (dir.getFileName().toString().equals(VALID)) {
      Stages stages = new Stages(language(), rule, updateExpected());
      for (Path example :
          list(dir).filter(Files::isRegularFile).filter(Expected::isExample).toList()) {
        nodes.add(container(example.getFileName().toString(), example, tests(stages, example)));
      }
      return nodes;
    }
    for (Path sub : directories(dir)) {
      nodes.add(container(sub.getFileName().toString(), sub, folder(sub, rule)));
    }
    return nodes;
  }

  private List<DynamicNode> tests(Stages stages, Path example) {
    List<DynamicNode> tests = new ArrayList<>();
    if (Files.exists(Expected.of(example, Expected.TOKENS))) {
      tests.add(DynamicTest.dynamicTest("tokens", () -> stages.tokens(example)));
    }
    tests.add(DynamicTest.dynamicTest("syntax", () -> stages.syntax(example)));
    if (Files.exists(Expected.of(example, Expected.TREE))) {
      tests.add(DynamicTest.dynamicTest("parse tree", () -> stages.tree(example)));
    }
    tests.add(DynamicTest.dynamicTest("model", () -> stages.model(example, temporaryFolder)));
    return tests;
  }

  private static DynamicContainer container(String name, Path path, List<DynamicNode> children) {
    return DynamicContainer.dynamicContainer(name, path.toUri(), children.stream());
  }

  private static List<Path> directories(Path dir) throws IOException {
    return list(dir).filter(Files::isDirectory).toList();
  }

  private static Stream<Path> list(Path dir) throws IOException {
    try (Stream<Path> entries = Files.list(dir)) {
      return entries.sorted().toList().stream();
    }
  }
}
