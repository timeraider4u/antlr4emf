package io.github.timeraider4u.antlr4emf.testing.pairs;

import io.github.timeraider4u.antlr4emf.runtime.Metamodels;
import io.github.timeraider4u.antlr4emf.testing.Language;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.Lexer;
import org.antlr.v4.runtime.Parser;
import org.antlr.v4.runtime.TokenStream;
import org.antlr.v4.runtime.tree.ParseTree;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.util.EcoreUtil;

/** The Pairs language, with its model built by hand in dynamic EMF. */
public class PairsLanguage implements Language {

  /** The metamodel in pairs.ecore. */
  public static final EPackage METAMODEL = load();

  @Override
  public String id() {
    return "pairs";
  }

  @Override
  public List<String> filePatterns() {
    return List.of("*.pairs");
  }

  @Override
  public Lexer lexer(CharStream input) {
    return new PairsLexer(input);
  }

  @Override
  public Parser parser(TokenStream tokens) {
    return new PairsParser(tokens);
  }

  @Override
  public EObject model(ParseTree tree) {
    return tree instanceof PairsParser.ListContext list
        ? list(list)
        : pair((PairsParser.PairContext) tree);
  }

  /** Creates an object of a class of the metamodel. */
  public static EObject create(String className) {
    return EcoreUtil.create((EClass) METAMODEL.getEClassifier(className));
  }

  @SuppressWarnings("unchecked")
  private static EObject list(PairsParser.ListContext context) {
    EObject list = create("List");
    List<EObject> pairs = (List<EObject>) list.eGet(list.eClass().getEStructuralFeature("pair"));
    for (PairsParser.PairContext pair : context.pair()) {
      pairs.add(pair(pair));
    }
    return list;
  }

  private static EObject pair(PairsParser.PairContext context) {
    EObject pair = create("Pair");
    pair.eSet(pair.eClass().getEStructuralFeature("key"), context.KEY().getText());
    pair.eSet(pair.eClass().getEStructuralFeature("value"), context.VALUE().getText());
    return pair;
  }

  private static EPackage load() {
    try {
      return Metamodels.load(PairsLanguage.class, "pairs.ecore");
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
