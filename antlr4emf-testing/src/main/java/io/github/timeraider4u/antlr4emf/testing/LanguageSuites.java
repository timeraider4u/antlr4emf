package io.github.timeraider4u.antlr4emf.testing;

import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.DynamicContainer;
import org.junit.jupiter.api.DynamicNode;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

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
 *   <li>{@code foo.config.tokens.json}, if it exists, holds the expected tokens, compared as JSON;
 *   <li>the example must lex and parse without errors;
 *   <li>{@code foo.config.tree}, if it exists, holds the expected parse tree, compared as text;
 *   <li>{@code foo.config.xmi} must exist and hold the expected model, compared as a model; the
 *       model must also survive saving and loading as XMI.
 * </ol>
 *
 * <p>Each run first empties {@linkplain #actualRoot() the folder of actual files}, then writes what
 * every example gives there, in the same layout: {@code foo.config.tokens.json}, {@code
 * foo.config.tree} and {@code foo.config.xmi}. An example with syntax errors writes none of them,
 * one whose model cannot be built writes no model. A failure names the actual file; copy it next to
 * the example if it is right. A test run never writes next to the examples.
 */
public abstract class LanguageSuites {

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
   * The folder of the actual files, {@code build/antlr4emf/actual/<language id>} unless overridden.
   * Relative paths start at the module, where Gradle runs the tests.
   *
   * @return the folder
   */
  protected Path actualRoot() {
    return Path.of("build", "antlr4emf", "actual", language().id());
  }

  /** Where the examples are, which files are examples and how they are parsed. */
  private record Suite(
      Language language, String rule, List<PathMatcher> patterns, Path root, Path actualRoot) {

    boolean isExample(Path file) {
      return patterns.stream().anyMatch(pattern -> pattern.matches(file.getFileName()));
    }

    Example example(Path file) {
      return new Example(language, rule, file, actualRoot.resolve(root.relativize(file)));
    }
  }

  /**
   * One container per folder and per example, with one test per stage.
   *
   * @return the tests
   * @throws IOException if a folder cannot be listed or the actual files cannot be removed
   */
  @TestFactory
  public Stream<DynamicNode> suites() throws IOException {
    Path actualRoot = actualRoot();
    delete(actualRoot);
    Path root = suitesRoot();
    if (!Files.isDirectory(root)) {
      return Stream.empty();
    }
    Language language = language();
    List<PathMatcher> patterns =
        language.filePatterns().stream()
            .map(pattern -> FileSystems.getDefault().getPathMatcher("glob:" + pattern))
            .toList();
    Suite suite = new Suite(language, language.startRule(), patterns, root, actualRoot);
    return folder(root, suite).stream();
  }

  /** A container per group and per example in a folder, in the order of their names. */
  private static List<DynamicNode> folder(Path dir, Suite suite) throws IOException {
    List<DynamicNode> nodes = new ArrayList<>();
    for (Path entry : list(dir)) {
      String name = entry.getFileName().toString();
      if (name.startsWith(".")) {
        continue;
      }
      if (Files.isDirectory(entry)) {
        nodes.add(container(name, entry, folder(entry, suite)));
      } else if (suite.isExample(entry)) {
        nodes.add(container(name, entry, tests(suite.example(entry))));
      }
    }
    return nodes;
  }

  private static List<DynamicNode> tests(Example example) {
    List<DynamicNode> tests = new ArrayList<>();
    if (Files.exists(example.expected(Expected.TOKENS))) {
      tests.add(DynamicTest.dynamicTest("tokens", example::tokens));
    }
    tests.add(DynamicTest.dynamicTest("syntax", example::syntax));
    if (Files.exists(example.expected(Expected.TREE))) {
      tests.add(DynamicTest.dynamicTest("parse tree", example::tree));
    }
    tests.add(DynamicTest.dynamicTest("model", example::model));
    return tests;
  }

  /** Deletes a folder with everything in it, if it exists. */
  private static void delete(Path dir) throws IOException {
    if (!Files.exists(dir)) {
      return;
    }
    try (Stream<Path> paths = Files.walk(dir)) {
      for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
        Files.delete(path);
      }
    }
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
