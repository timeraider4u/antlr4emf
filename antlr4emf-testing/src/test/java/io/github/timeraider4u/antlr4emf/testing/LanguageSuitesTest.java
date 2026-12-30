package io.github.timeraider4u.antlr4emf.testing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.timeraider4u.antlr4emf.testing.pairs.PairsLanguage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.DynamicContainer;
import org.junit.jupiter.api.DynamicNode;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.opentest4j.AssertionFailedError;

/** The folder conventions: valid/, groups, rules/ and the expectation files. */
class LanguageSuitesTest {

  @TempDir Path folder;

  private LanguageSuites suitesIn(Path root) {
    return new LanguageSuites() {
      @Override
      protected Language language() {
        return new PairsLanguage();
      }

      @Override
      protected Path suitesRoot() {
        return root;
      }
    };
  }

  /** The tree of display names, such as {@code valid[a.pairs[syntax model]]}. */
  private static String names(List<? extends DynamicNode> nodes) {
    return nodes.stream()
        .map(node ->
            node instanceof DynamicContainer container
                ? node.getDisplayName() + "[" + names(container.getChildren().toList()) + "]"
                : node.getDisplayName())
        .collect(Collectors.joining(" "));
  }

  private void write(String path, String text) throws IOException {
    Path file = folder.resolve(path);
    Files.createDirectories(file.getParent());
    Files.writeString(file, text);
  }

  @Test
  void foldersBecomeContainersAndExpectationFilesStages() throws IOException {
    write("valid/a.pairs", "a=1");
    write("valid/a.pairs.tokens.json", "[]");
    write("valid/a.pairs.tree", "");
    write("valid/a.pairs.xmi", "");
    write("valid/.gitkeep", "");
    write("basic/valid/b.pairs", "b=2");
    write("basic/notes.txt", "not an example: outside valid/");
    write("rules/pair/valid/c.pairs", "c=3");

    assertEquals(
        "basic[valid[b.pairs[syntax model]]] rules[pair[valid[c.pairs[syntax model]]]]"
            + " valid[a.pairs[tokens syntax parse tree model]]",
        names(suitesIn(folder).suites().toList()));
  }

  @Test
  void examplesUnderRulesAreParsedFromThatRule() throws Throwable {
    write("rules/pair/valid/c.pairs", "c=3");
    DynamicContainer rules = (DynamicContainer) suitesIn(folder).suites().toList().get(0);
    DynamicNode syntax = first(first(first(first(rules))));
    ((DynamicTest) syntax).getExecutable().execute();
  }

  private static DynamicNode first(DynamicNode node) {
    return ((DynamicContainer) node).getChildren().findFirst().orElseThrow();
  }

  @Test
  void missingFolderFails() throws IOException {
    Path missing = folder.resolve("none");
    DynamicTest test = (DynamicTest) suitesIn(missing).suites().toList().get(0);
    AssertionFailedError error =
        assertThrows(AssertionFailedError.class, () -> test.getExecutable().execute());
    assertEquals("no examples folder at " + missing.toAbsolutePath(), error.getMessage());
  }

  @Test
  void defaultsFollowTheConventions() {
    LanguageSuites suites =
        new LanguageSuites() {
          @Override
          protected Language language() {
            return new PairsLanguage();
          }
        };
    assertEquals(Path.of("src/test/antlr4emf/pairs"), suites.suitesRoot());
    assertEquals(Boolean.getBoolean(LanguageSuites.UPDATE_PROPERTY), suites.updateExpected());
  }
}
