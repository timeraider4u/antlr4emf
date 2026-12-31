package io.github.timeraider4u.antlr4emf.example.dotconfig;

import at.jku.weiner.kefax.dotconfig.DotconfigLexer;
import at.jku.weiner.kefax.dotconfig.DotconfigParser;
import io.github.timeraider4u.antlr4emf.runtime.Metamodels;
import java.io.IOException;
import java.io.UncheckedIOException;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;

/** The Linux kernel's {@code .config} files as EMF models, in dynamic EMF. */
public final class Dotconfig {

  private static final EPackage METAMODEL = loadMetamodel("dotconfig.ecore");

  private Dotconfig() {}

  /**
   * The metamodel, loaded from {@code dotconfig.ecore}.
   *
   * @return the metamodel's package
   */
  public static EPackage metamodel() {
    return METAMODEL;
  }

  /**
   * Parses a {@code .config} file into a model. Syntax errors are recovered from as ANTLR does; the
   * model holds what was recognised.
   *
   * @param text the file's text
   * @return the model's root, a {@code File}
   */
  public static EObject parse(String text) {
    DotconfigParser parser =
        new DotconfigParser(
            new CommonTokenStream(new DotconfigLexer(CharStreams.fromString(text))));
    return model(parser.file());
  }

  /**
   * Turns a parse tree into a model.
   *
   * @param tree the tree of any rule of {@code DotconfigParser}
   * @return the model's root, of the class of that rule
   */
  public static EObject model(ParseTree tree) {
    return tree.accept(new ModelBuilder(METAMODEL));
  }

  static EPackage loadMetamodel(String resource) {
    try {
      return Metamodels.load(Dotconfig.class, resource);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
