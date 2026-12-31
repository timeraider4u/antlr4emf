package io.github.timeraider4u.antlr4emf.testing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParseException;
import io.github.timeraider4u.antlr4emf.testing.pairs.PairsLanguage;
import io.github.timeraider4u.antlr4emf.testing.pairs.PairsParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.antlr.v4.runtime.Parser;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.TokenStream;
import org.antlr.v4.runtime.tree.ParseTree;
import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EcoreFactory;
import org.eclipse.emf.ecore.EcorePackage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.api.io.TempDir;
import org.opentest4j.AssertionFailedError;

/** Each stage says which step is wrong, and the actual files are written by the rules. */
class ExampleTest {

  private static final String TOKENS =
      """
      [
        {"type":"KEY","text":"a"},
        {"type":"'='","text":"="},
        {"type":"VALUE","text":"1"}
      ]
      """;

  private static final String TREE = "list\n  pair\n    a\n    =\n    1\n  <EOF>\n";

  @TempDir Path folder;

  private Example example(String text) throws IOException {
    return example(new PairsLanguage(), text);
  }

  private Example example(PairsLanguage language, String text) throws IOException {
    Path file = folder.resolve("examples").resolve("a.pairs");
    Files.createDirectories(file.getParent());
    Files.writeString(file, text);
    return new Example(language, "list", file, folder.resolve("actual").resolve("a.pairs"));
  }

  private void expected(String suffix, String text) throws IOException {
    Path file = folder.resolve("examples").resolve("a.pairs" + suffix);
    Files.createDirectories(file.getParent());
    Files.writeString(file, text);
  }

  private Path actual(String suffix) {
    return folder.resolve("actual").resolve("a.pairs" + suffix);
  }

  private static String failure(Executable stage) {
    return assertThrows(AssertionFailedError.class, stage).getMessage();
  }

  @Test
  void actualFilesCopiedNextToTheExamplePass() throws IOException {
    Example example = example("a=1");
    example.syntax();
    assertTrue(failure(example::model).startsWith("no expected model a.pairs.xmi: copy "));
    assertEquals(TOKENS, Expected.read(actual(Expected.TOKENS)));
    assertEquals(TREE, Expected.read(actual(Expected.TREE)));
    assertTrue(Expected.read(actual(Expected.MODEL)).contains("key=\"a\""));
    assertFalse(Expected.read(actual(Expected.MODEL)).contains("\r"));

    for (String suffix : List.of(Expected.TOKENS, Expected.TREE, Expected.MODEL)) {
      expected(suffix, Expected.read(actual(suffix)));
    }
    Example again = example("a=1");
    again.tokens();
    again.syntax();
    again.tree();
    again.model();
  }

  @Test
  void handwrittenModelIsComparedAsAModel() throws IOException {
    expected(
        Expected.MODEL,
        """
        <?xml version="1.0" encoding="UTF-8"?>
        <pairs:List xmlns:pairs="https://example.com/antlr4emf/pairs"
            xmlns:xmi="http://www.omg.org/XMI" xmi:version="2.0">
          <pair value="1" key="a"/>
        </pairs:List>
        """);
    example("a=1").model();
  }

  @Test
  void otherTokensBlameTheLexer() throws IOException {
    expected(Expected.TOKENS, "[{\"type\": \"KEY\", \"text\": \"a\"}]");
    AssertionFailedError error = assertThrows(AssertionFailedError.class, example("a=1")::tokens);
    assertEquals(
        "the lexer is wrong: a.pairs.tokens.json does not match. If "
            + actual(Expected.TOKENS)
            + " is right, copy it over.",
        error.getMessage());
    assertEquals(TOKENS, error.getActual().getValue());
  }

  @Test
  void brokenTokensFileIsReported() throws IOException {
    Example example = example("a=1");
    for (String json : List.of("null", "[{\"text\": \"a\"}]", "[null]")) {
      expected(Expected.TOKENS, json);
      assertThrows(JsonParseException.class, example::tokens);
    }
    assertEquals("[\n]\n", Tokens.write(List.of()));
  }

  @Test
  void otherTreeBlamesTheGrammar() throws IOException {
    expected(Expected.TREE, "list\n");
    AssertionFailedError error = assertThrows(AssertionFailedError.class, example("a=1")::tree);
    assertTrue(error.getMessage().startsWith("the grammar is wrong: a.pairs.tree does not match."));
    assertEquals(TREE, error.getActual().getValue());
  }

  @Test
  void otherModelBlamesTheMappingAndShowsTheTree() throws IOException {
    Example first = example("a=1");
    first.syntax();
    expected(Expected.MODEL, Expected.read(actual(Expected.MODEL)));
    AssertionFailedError error = assertThrows(AssertionFailedError.class, example("a=2")::model);
    assertTrue(error.getMessage().startsWith("the mapping is wrong; the parse tree is\nlist\n"));
    assertTrue(error.getActual().getStringRepresentation().contains("value=\"2\""));
  }

  @Test
  void syntaxErrorsWriteNoActualFiles() throws IOException {
    Example example = example("a=");
    expected(Expected.TOKENS, "[]");
    expected(Expected.TREE, "");
    assertTrue(failure(example::syntax).startsWith("syntax errors:\n1:2 missing VALUE"));
    assertTrue(failure(example::syntax).endsWith("<missing VALUE>\n  <EOF>\n"));
    assertEquals("no model, as the example has syntax errors", failure(example::model));
    assertTrue(
        failure(example::tree)
            .endsWith("there is no actual file, as the example has syntax errors."));
    assertTrue(failure(example::tokens).startsWith("the lexer is wrong"));
    assertFalse(Files.exists(folder.resolve("actual")));
  }

  @Test
  void modelThatCannotBeBuiltWritesTokensAndTree() throws IOException {
    Example example =
        example(
            new PairsLanguage() {
              @Override
              public EObject model(ParseTree tree) {
                throw new UnsupportedOperationException("not yet");
              }
            },
            "a=1");
    AssertionFailedError error = assertThrows(AssertionFailedError.class, example::model);
    assertEquals("building the model failed; the parse tree is\n" + TREE, error.getMessage());
    assertEquals("not yet", error.getCause().getMessage());
    assertTrue(Files.exists(actual(Expected.TOKENS)));
    assertTrue(Files.exists(actual(Expected.TREE)));
    assertFalse(Files.exists(actual(Expected.MODEL)));
  }

  @Test
  void modelThatChangesInXmiFails() throws IOException {
    // A transient attribute is not saved, so the loaded model lacks it.
    EAttribute note = EcoreFactory.eINSTANCE.createEAttribute();
    note.setName("note");
    note.setTransient(true);
    note.setEType(EcorePackage.Literals.ESTRING);
    ((EClass) PairsLanguage.METAMODEL.getEClassifier("SpecialPair"))
        .getEStructuralFeatures()
        .add(note);
    Example example =
        example(
            new PairsLanguage() {
              @Override
              public EObject model(ParseTree tree) {
                EObject pair = PairsLanguage.create("SpecialPair");
                pair.eSet(note, "kept in memory only");
                return pair;
              }
            },
            "a=1");
    assertEquals(
        "the model changed when saved as XMI and loaded again; see " + actual(Expected.MODEL),
        failure(example::model));
  }

  @Test
  void unknownRuleIsReported() throws IOException {
    Path file = folder.resolve("a.pairs");
    Files.writeString(file, "a=1");
    Example example = new Example(new PairsLanguage(), "nothing", file, folder.resolve("x"));
    IllegalArgumentException error = assertThrows(IllegalArgumentException.class, example::syntax);
    assertEquals("PairsParser has no rule nothing", error.getMessage());
  }

  @Test
  void ruleThatThrowsIsReported() throws IOException {
    Example example =
        example(
            new PairsLanguage() {
              @Override
              public Parser parser(TokenStream tokens) {
                return new PairsParser(tokens) {
                  @Override
                  public void enterRule(ParserRuleContext context, int state, int rule) {
                    throw new UnsupportedOperationException("broken");
                  }
                };
              }
            },
            "a=1");
    IllegalStateException error = assertThrows(IllegalStateException.class, example::syntax);
    assertEquals("rule list failed", error.getMessage());
    assertEquals("broken", error.getCause().getMessage());
  }
}
