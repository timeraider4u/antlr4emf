package io.github.timeraider4u.antlr4emf.testing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.timeraider4u.antlr4emf.testing.pairs.PairsLanguage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.DynamicContainer;
import org.junit.jupiter.api.DynamicNode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Broken suites are reported with the file and the test. */
class LanguageSuitesTest {

  @TempDir Path folder;

  private LanguageSuites suitesIn(Path suites) {
    return new LanguageSuites() {
      @Override
      protected Language language() {
        return new PairsLanguage();
      }

      @Override
      protected Path suiteFolder() {
        return suites;
      }
    };
  }

  private String errorFor(String suite) throws IOException {
    Path file = folder.resolve("broken.suite.json");
    Files.writeString(file, suite);
    IOException error = assertThrows(IOException.class, () -> suitesIn(folder).suites());
    return error.getMessage().replace(file.toString(), "broken.suite.json");
  }

  @Test
  void folderWithoutSuitesFails() {
    IOException error = assertThrows(IOException.class, () -> suitesIn(folder).suites());
    assertEquals("no *.suite.json in " + folder.toAbsolutePath(), error.getMessage());
  }

  @Test
  void suiteThatIsNoObjectFails() throws IOException {
    assertEquals("broken.suite.json is not a JSON object", errorFor("[]"));
    assertEquals("broken.suite.json is not a JSON object", errorFor("{"));
  }

  @Test
  void brokenTestsAreNamed() throws IOException {
    assertEquals(
        "broken.suite.json: a test has no name",
        errorFor("{\"rule\": \"list\", \"tests\": [{\"input\": \"a=1\", \"model\": {}}]}"));
    assertEquals(
        "broken.suite.json: t: give either input or file",
        errorFor("{\"rule\": \"list\", \"tests\": [{\"name\": \"t\", \"model\": {}}]}"));
    assertEquals(
        "broken.suite.json: t: the expected model is missing",
        errorFor("{\"rule\": \"list\", \"tests\": [{\"name\": \"t\", \"input\": \"a=1\"}]}"));
    assertEquals(
        "broken.suite.json: t: no rule, in the test or the suite",
        errorFor("{\"tests\": [{\"name\": \"t\", \"input\": \"a=1\", \"model\": {}}]}"));
  }

  @Test
  void stagesWithoutExpectationsAreLeftOut() throws IOException {
    Files.writeString(
        folder.resolve("short.suite.json"),
        "{\"rule\": \"list\", \"tests\": [{\"name\": \"t\", \"input\": \"a=1\", \"tree\": null,"
            + " \"model\": {}}]}");
    List<DynamicNode> suites = suitesIn(folder).suites().toList();
    DynamicContainer suite = (DynamicContainer) suites.get(0);
    DynamicContainer test = (DynamicContainer) suite.getChildren().findFirst().orElseThrow();

    assertEquals("short.suite.json", suite.getDisplayName());
    assertEquals(
        List.of("syntax", "model"), test.getChildren().map(DynamicNode::getDisplayName).toList());
  }
}
