package io.github.timeraider4u.antlr4emf.testing;

import org.antlr.v4.runtime.Parser;
import org.antlr.v4.runtime.misc.Utils;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.Trees;

/**
 * A parse tree as text, one node per line, indented two spaces a level, so that a changed tree
 * shows as a changed line. Rules show their name, tokens their text with line breaks and tabs
 * escaped.
 */
final class TreeText {

  private TreeText() {}

  static String of(ParseTree tree, Parser parser) {
    StringBuilder text = new StringBuilder();
    append(text, tree, parser, 0);
    return text.toString();
  }

  private static void append(StringBuilder text, ParseTree tree, Parser parser, int depth) {
    String node = Utils.escapeWhitespace(Trees.getNodeText(tree, parser), false);
    text.append("  ".repeat(depth)).append(node).append('\n');
    for (int i = 0; i < tree.getChildCount(); i++) {
      append(text, tree.getChild(i), parser, depth + 1);
    }
  }
}
