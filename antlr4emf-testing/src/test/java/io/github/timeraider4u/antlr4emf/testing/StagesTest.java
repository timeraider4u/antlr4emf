package io.github.timeraider4u.antlr4emf.testing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.timeraider4u.antlr4emf.testing.pairs.PairsLanguage;
import io.github.timeraider4u.antlr4emf.testing.pairs.PairsParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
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
import org.junit.jupiter.api.io.TempDir;
import org.opentest4j.AssertionFailedError;

/** Each stage says which step is wrong, and update mode writes what it expects. */
class StagesTest {

  private static final Stages PAIR = new Stages(new PairsLanguage(), "pair", false);
  private static final Stages UPDATE = new Stages(new PairsLanguage(), "pair", true);

  @TempDir Path folder;

  private Path example(String text) throws IOException {
    return Files.writeString(folder.resolve("a.pairs"), text);
  }

  private Path expected(String suffix, String text) throws IOException {
    return Files.writeString(folder.resolve("a.pairs" + suffix), text);
  }

  @Test
  void updateWritesWhatTheStagesThenExpect() throws IOException {
    Path example = example("a=1");
    UPDATE.tokens(example);
    UPDATE.tree(example);
    UPDATE.model(example, folder);

    assertEquals(
        """
        [
          {"type":"KEY","text":"a"},
          {"type":"'='","text":"="},
          {"type":"VALUE","text":"1"}
        ]
        """,
        Expected.read(Expected.of(example, Expected.TOKENS)));
    assertEquals("pair\n  a\n  =\n  1\n", Expected.read(Expected.of(example, Expected.TREE)));
    assertTrue(Expected.read(Expected.of(example, Expected.MODEL)).contains("key=\"a\""));
    PAIR.tokens(example);
    PAIR.tree(example);
    PAIR.model(example, folder);
  }

  @Test
  void noTokensAreAnEmptyArray() throws IOException {
    Path example = example(" ");
    expected(Expected.TOKENS, "[{\"type\": \"WS\", \"text\": \" \"}]");
    PAIR.tokens(example);
    assertEquals("[\n]\n", Tokens.write(java.util.List.of()));
  }

  @Test
  void otherTokensBlameTheLexer() throws IOException {
    Path example = example("a=1");
    expected(Expected.TOKENS, "[{\"type\": \"KEY\", \"text\": \"a\"}]");
    AssertionFailedError error =
        assertThrows(AssertionFailedError.class, () -> PAIR.tokens(example));
    assertTrue(
        error.getMessage().startsWith("the lexer is wrong: a.pairs.tokens.json does not match."),
        error.getMessage());
    assertTrue(error.getMessage().contains("-Dantlr4emf.updateExpected=true"));
    assertTrue(error.getActual().getStringRepresentation().contains("{\"type\":\"VALUE\""));
  }

  @Test
  void brokenTokensFileIsReported() throws IOException {
    Path example = example("a=1");
    expected(Expected.TOKENS, "null");
    assertThrows(com.google.gson.JsonParseException.class, () -> PAIR.tokens(example));
    expected(Expected.TOKENS, "[{\"text\": \"a\"}]");
    assertThrows(com.google.gson.JsonParseException.class, () -> PAIR.tokens(example));
    expected(Expected.TOKENS, "[null]");
    assertThrows(com.google.gson.JsonParseException.class, () -> PAIR.tokens(example));
  }

  @Test
  void syntaxErrorsAreListedWithTheTree() throws IOException {
    Path example = example("a=");
    AssertionFailedError error =
        assertThrows(AssertionFailedError.class, () -> PAIR.syntax(example));
    assertTrue(
        error.getMessage().startsWith("syntax errors:\n1:2 missing VALUE"), error.getMessage());
    assertTrue(error.getMessage().endsWith("tree:\npair\n  a\n  =\n  <missing VALUE>\n"));
  }

  @Test
  void otherTreeBlamesTheGrammar() throws IOException {
    Path example = example("a=1");
    expected(Expected.TREE, "pair\n  b\n  =\n  1\n");
    AssertionFailedError error = assertThrows(AssertionFailedError.class, () -> PAIR.tree(example));
    assertTrue(error.getMessage().startsWith("the grammar is wrong: a.pairs.tree"));
    assertEquals("pair\n  a\n  =\n  1\n", error.getActual().getValue());
  }

  @Test
  void otherModelBlamesTheMappingAndShowsTheTree() throws IOException {
    UPDATE.model(example("a=1"), folder);
    Path example = example("a=2");
    AssertionFailedError error =
        assertThrows(AssertionFailedError.class, () -> PAIR.model(example, folder));
    assertTrue(error.getMessage().startsWith("the mapping is wrong; the parse tree is\npair\n"));
    assertTrue(error.getActual().getStringRepresentation().contains("value=\"2\""));
  }

  @Test
  void modelWithoutExpectationOnlyHasToSurviveXmi() throws IOException {
    PAIR.model(example("a=1"), folder);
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
    Stages withNote =
        new Stages(
            new PairsLanguage() {
              @Override
              public EObject model(ParseTree tree) {
                EObject pair = PairsLanguage.create("SpecialPair");
                pair.eSet(note, "kept in memory only");
                return pair;
              }
            },
            "pair",
            false);
    Path example = example("a=1");
    AssertionFailedError error =
        assertThrows(AssertionFailedError.class, () -> withNote.model(example, folder));
    assertEquals("the model changed when saved as XMI and loaded again", error.getMessage());
  }

  @Test
  void unknownRuleIsReported() throws IOException {
    Path example = example("a=1");
    Stages nothing = new Stages(new PairsLanguage(), "nothing", false);
    IllegalArgumentException error =
        assertThrows(IllegalArgumentException.class, () -> nothing.syntax(example));
    assertEquals("PairsParser has no rule nothing", error.getMessage());
  }

  @Test
  void ruleThatThrowsIsReported() throws IOException {
    Stages failing =
        new Stages(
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
            "pair",
            false);
    Path example = example("a=1");
    IllegalStateException error =
        assertThrows(IllegalStateException.class, () -> failing.syntax(example));
    assertEquals("rule pair failed", error.getMessage());
    assertEquals("broken", error.getCause().getMessage());
  }
}
