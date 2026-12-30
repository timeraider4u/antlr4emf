package io.github.timeraider4u.antlr4emf.generator.altnum;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Lexer;
import org.antlr.v4.runtime.Parser;
import org.antlr.v4.runtime.RuleContext;
import org.antlr.v4.runtime.TokenStream;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.TerminalNode;
import org.junit.jupiter.api.Test;

/**
 * Records which alternative ANTLR reports as matched, with the option {@code
 * contextSuperClass=org.antlr.v4.runtime.RuleContextWithAltNum} set in the build file instead of
 * the grammars. The trees read {@code rule#alternative(children)}; 0 means unknown. These are the
 * hard cases of the plan; a new ANTLR version that changes them fails here.
 */
class AltNumberTest {

  @Test
  void sameTokensInAnotherOrder() {
    assertEquals(
        "unit#1(line#1(a#1(public static) main ;) line#1(a#2(static public) print ;) <EOF>)",
        tree(
            "public static main; static public print;",
            ModifiersLexer::new,
            ModifiersParser::new,
            p -> ((ModifiersParser) p).unit()));
  }

  @Test
  void repeatedGroupsHaveNoNumberOfTheirOwn() {
    assertEquals(
        "unit#1(b#1(b) c#1(c) b#1(b) d#1(d) b#1(b) c#1(c) <EOF>)",
        tree("b c b d b c", GroupsLexer::new, GroupsParser::new, p -> ((GroupsParser) p).unit()));
  }

  @Test
  void leftRecursiveList() {
    assertEquals(
        "start#1(lefty#0(lefty#0(lefty#1(something#1(A)) something#1(B)) something#1(C)) <EOF>)",
        tree("A B C", LeftyLexer::new, LeftyParser::new, p -> ((LeftyParser) p).start()));
  }

  @Test
  void leftRecursiveOperators() {
    assertEquals(
        "start#1(e#0(e#1(1) + e#0(e#1(2) * e#1(3))) <EOF>)",
        tree("1+2*3", ExprLexer::new, ExprParser::new, p -> ((ExprParser) p).start()));
  }

  @Test
  void prefixOperatorAndNumberShareOneNumber() {
    assertEquals(
        "start#1(e#1(- e#1(1)) <EOF>)",
        tree("-1", ExprLexer::new, ExprParser::new, p -> ((ExprParser) p).start()));
  }

  private static String tree(
      String input,
      Function<org.antlr.v4.runtime.CharStream, Lexer> lexer,
      Function<TokenStream, Parser> parser,
      Function<Parser, ParseTree> startRule) {
    Parser p = parser.apply(new CommonTokenStream(lexer.apply(CharStreams.fromString(input))));
    ParseTree root = startRule.apply(p);
    assertEquals(0, p.getNumberOfSyntaxErrors(), "syntax errors in " + input);
    return render(root, p.getRuleNames());
  }

  private static String render(ParseTree node, String[] ruleNames) {
    if (node instanceof TerminalNode) {
      return node.getText();
    }
    RuleContext context = (RuleContext) node;
    List<String> children = new ArrayList<>();
    for (int i = 0; i < node.getChildCount(); i++) {
      children.add(render(node.getChild(i), ruleNames));
    }
    return ruleNames[context.getRuleIndex()]
        + "#"
        + context.getAltNumber()
        + "("
        + String.join(" ", children)
        + ")";
  }
}
