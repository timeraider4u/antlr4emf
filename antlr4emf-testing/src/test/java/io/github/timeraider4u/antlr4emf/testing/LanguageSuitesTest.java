package io.github.timeraider4u.antlr4emf.testing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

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

/** The folder conventions: examples by file pattern, groups and the expectation files. */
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

      @Override
      protected Path actualRoot() {
        return folder.resolve("actual");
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
  void examplesMatchThePatternsAndFoldersAreGroups() throws IOException {
    write("a.pairs", "a=1");
    write("a.pairs.tokens.json", "[]");
    write("a.pairs.tree", "");
    write("a.pairs.xmi", "");
    write(".gitkeep", "");
    write(".hidden/d.pairs", "d=4");
    write(".e.pairs", "e=5");
    write("notes.txt", "not an example");
    write("basic/b.pairs", "b=2");
    write("basic/deeper/c.pairs", "c=3");
    Files.createDirectories(folder.resolve("empty"));

    assertEquals(
        "a.pairs[tokens syntax parse tree model] basic[b.pairs[syntax model]"
            + " deeper[c.pairs[syntax model]]] empty[]",
        names(suitesIn(folder).suites().toList()));
  }

  @Test
  void examplesAreParsedFromTheStartRule() throws Throwable {
    write("c.pairs", "c=3, d=4");
    DynamicNode syntax = first(suitesIn(folder).suites().toList().get(0));
    ((DynamicTest) syntax).getExecutable().execute();
  }

  private static DynamicNode first(DynamicNode node) {
    return ((DynamicContainer) node).getChildren().findFirst().orElseThrow();
  }

  @Test
  void missingFolderMeansNoExamples() throws IOException {
    assertEquals(List.of(), suitesIn(folder.resolve("none")).suites().toList());
  }

  @Test
  void startRuleIsTheFirstParserRule() {
    assertEquals("list", new PairsLanguage().startRule());
  }

  @Test
  void actualFilesOfTheLastRunAreRemovedFirst() throws IOException {
    write("actual/old/a.pairs.xmi", "");
    assertEquals(List.of(), suitesIn(folder.resolve("none")).suites().toList());
    assertFalse(Files.exists(folder.resolve("actual")));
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
    assertEquals(Path.of("build/antlr4emf/actual/pairs"), suites.actualRoot());
  }
}
