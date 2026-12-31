package io.github.timeraider4u.antlr4emf.testing;

import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.DynamicContainer;
import org.junit.jupiter.api.DynamicNode;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.io.TempDir;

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
 * <p>The examples live in {@code src/test/antlr4emf/<language id>/}, one file per test: every file
 * whose name matches one of the language's {@linkplain Language#filePatterns() file patterns}.
 * Folders below it are groups, to any depth, and only sort the examples. Each example is parsed
 * from the {@linkplain Language#startRule() start rule}. Everything else is left alone: other
 * files, files and folders whose name starts with a dot, empty folders, and a missing folder, which
 * means the language has no examples.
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
      return Stream.empty();
    }
    Language language = language();
    List<PathMatcher> patterns =
        language.filePatterns().stream()
            .map(pattern -> FileSystems.getDefault().getPathMatcher("glob:" + pattern))
            .toList();
    return folder(root, patterns, new Stages(language, language.startRule(), updateExpected()))
        .stream();
  }

  /** A container per group and per example in a folder, in the order of their names. */
  private List<DynamicNode> folder(Path dir, List<PathMatcher> patterns, Stages stages)
      throws IOException {
    List<DynamicNode> nodes = new ArrayList<>();
    for (Path entry : list(dir)) {
      Path name = entry.getFileName();
      if (name.toString().startsWith(".")) {
        continue;
      }
      if (Files.isDirectory(entry)) {
        nodes.add(container(name.toString(), entry, folder(entry, patterns, stages)));
      } else if (patterns.stream().anyMatch(pattern -> pattern.matches(name))) {
        nodes.add(container(name.toString(), entry, tests(stages, entry)));
      }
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

  private static List<Path> list(Path dir) throws IOException {
    try (Stream<Path> entries = Files.list(dir)) {
      return entries.sorted().toList();
    }
  }
}
