package io.github.timeraider4u.antlr4emf.testing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.timeraider4u.antlr4emf.testing.pairs.PairsLanguage;
import io.github.timeraider4u.antlr4emf.testing.pairs.PairsParser;
import java.nio.file.Path;
import org.antlr.v4.runtime.Parser;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.TokenStream;
import org.antlr.v4.runtime.tree.ParseTree;
import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EcoreFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.opentest4j.AssertionFailedError;

/** Each stage says which step is wrong. */
class StagesTest {

  private static final Language PAIRS = new PairsLanguage();
  private static final JsonObject MODEL =
      JsonParser.parseString("{\"class\": \"Pair\", \"key\": \"a\", \"value\": \"1\"}")
          .getAsJsonObject();

  @TempDir Path folder;

  private static Example example(String input, JsonArray tokens, String tree, JsonObject model) {
    return new Example("test", "pair", input, tokens, tree, model);
  }

  @Test
  void otherTokensBlameTheLexer() {
    JsonArray tokens = JsonParser.parseString("[{\"KEY\": \"a\"}]").getAsJsonArray();
    AssertionFailedError error =
        assertThrows(
            AssertionFailedError.class,
            () -> Stages.tokens(PAIRS, example("a=1", tokens, null, MODEL)));
    assertTrue(error.getMessage().startsWith("the lexer is wrong"), error.getMessage());
    assertTrue(error.getActual().getStringRepresentation().contains("\"VALUE\": \"1\""));
  }

  @Test
  void syntaxErrorsAreListedWithTheTree() {
    AssertionFailedError error =
        assertThrows(
            AssertionFailedError.class,
            () -> Stages.syntax(PAIRS, example("a=", null, null, MODEL)));
    assertTrue(
        error.getMessage().startsWith("syntax errors:\n1:2 missing VALUE"), error.getMessage());
    assertTrue(error.getMessage().endsWith("tree: (pair a = <missing VALUE>)"), error.getMessage());
  }

  @Test
  void otherTreeBlamesTheGrammar() {
    AssertionFailedError error =
        assertThrows(
            AssertionFailedError.class,
            () -> Stages.tree(PAIRS, example("a=1", null, "(pair b = 1)", MODEL)));
    assertTrue(error.getMessage().startsWith("the grammar is wrong"));
    assertEquals("(pair a = 1)", error.getActual().getValue());
  }

  @Test
  void otherModelBlamesTheMappingAndShowsTheTree() {
    AssertionFailedError error =
        assertThrows(
            AssertionFailedError.class,
            () -> Stages.model(PAIRS, example("a=2", null, null, MODEL), folder));
    assertTrue(error.getMessage().startsWith("the mapping is wrong"));
    assertTrue(error.getMessage().contains("(pair a = 2)"));
  }

  @Test
  void modelThatChangesInXmiFails() {
    // A transient attribute is not saved, so the loaded model lacks it.
    EAttribute note = EcoreFactory.eINSTANCE.createEAttribute();
    note.setName("note");
    note.setTransient(true);
    note.setEType(org.eclipse.emf.ecore.EcorePackage.Literals.ESTRING);
    PairsLanguage.METAMODEL.getEClassifiers().stream()
        .filter(c -> c.getName().equals("SpecialPair"))
        .map(org.eclipse.emf.ecore.EClass.class::cast)
        .findFirst()
        .orElseThrow()
        .getEStructuralFeatures()
        .add(note);
    Language withNote =
        new PairsLanguage() {
          @Override
          public EObject model(ParseTree tree) {
            EObject pair = PairsLanguage.create("SpecialPair");
            pair.eSet(note, "kept in memory only");
            return pair;
          }
        };
    JsonObject expected =
        JsonParser.parseString("{\"class\": \"SpecialPair\", \"note\": \"kept in memory only\"}")
            .getAsJsonObject();
    AssertionFailedError error =
        assertThrows(
            AssertionFailedError.class,
            () -> Stages.model(withNote, example("a=1", null, null, expected), folder));
    assertEquals("the model changed in XMI", error.getMessage());
  }

  @Test
  void unknownRuleIsReported() {
    Example example = new Example("test", "nothing", "a=1", null, null, MODEL);
    IllegalArgumentException error =
        assertThrows(IllegalArgumentException.class, () -> Stages.syntax(PAIRS, example));
    assertEquals("PairsParser has no rule nothing", error.getMessage());
  }

  @Test
  void ruleThatThrowsIsReported() {
    Language failing =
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
        };
    IllegalStateException error =
        assertThrows(
            IllegalStateException.class,
            () -> Stages.syntax(failing, example("a=1", null, null, MODEL)));
    assertEquals("rule pair failed", error.getMessage());
    assertEquals("broken", error.getCause().getMessage());
  }
}
