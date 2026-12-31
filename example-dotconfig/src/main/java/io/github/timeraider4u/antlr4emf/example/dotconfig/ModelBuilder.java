package io.github.timeraider4u.antlr4emf.example.dotconfig;

import at.jku.weiner.kefax.dotconfig.DotconfigParser;
import at.jku.weiner.kefax.dotconfig.DotconfigParserBaseVisitor;
import java.util.List;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.tree.TerminalNode;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.util.EcoreUtil;

/**
 * Fills the metamodel from a parse tree, one method per parser rule, as the generator will. Parts
 * missing after a syntax error stay unset.
 */
final class ModelBuilder extends DotconfigParserBaseVisitor<EObject> {

  private final EPackage metamodel;

  ModelBuilder(EPackage metamodel) {
    this.metamodel = metamodel;
  }

  @Override
  public EObject visitFile(DotconfigParser.FileContext context) {
    EObject file = create("File");
    for (DotconfigParser.LineContext line : context.line()) {
      add(file, "line", visit(line));
    }
    return file;
  }

  @Override
  public EObject visitLine(DotconfigParser.LineContext context) {
    EObject line = create("Line");
    contain(line, "entry", context.entry());
    return line;
  }

  @Override
  public EObject visitEntry(DotconfigParser.EntryContext context) {
    EObject entry = create("Entry");
    contain(entry, "assignment", context.assignment());
    contain(entry, "notSet", context.notSet());
    return entry;
  }

  @Override
  public EObject visitAssignment(DotconfigParser.AssignmentContext context) {
    EObject assignment = create("Assignment");
    text(assignment, "name", context.NAME());
    contain(assignment, "value", context.value());
    return assignment;
  }

  @Override
  public EObject visitNotSet(DotconfigParser.NotSetContext context) {
    EObject notSet = create("NotSet");
    text(notSet, "not_set", context.NOT_SET());
    return notSet;
  }

  @Override
  public EObject visitValue(DotconfigParser.ValueContext context) {
    EObject value = create("Value");
    contain(value, "tristate", context.tristate());
    text(value, "hex", context.HEX());
    text(value, "int", context.INT());
    text(value, "string", context.STRING());
    return value;
  }

  @Override
  public EObject visitTristate(DotconfigParser.TristateContext context) {
    EObject tristate = create("Tristate");
    text(tristate, "y", context.Y());
    text(tristate, "n", context.N());
    text(tristate, "m", context.M());
    return tristate;
  }

  private EObject create(String className) {
    return EcoreUtil.create((EClass) metamodel.getEClassifier(className));
  }

  private void contain(EObject owner, String feature, ParserRuleContext child) {
    if (child != null) {
      owner.eSet(owner.eClass().getEStructuralFeature(feature), visit(child));
    }
  }

  private static void text(EObject owner, String feature, TerminalNode token) {
    if (token != null) {
      owner.eSet(owner.eClass().getEStructuralFeature(feature), token.getText());
    }
  }

  @SuppressWarnings("unchecked")
  private static void add(EObject owner, String feature, EObject child) {
    ((List<EObject>) owner.eGet(owner.eClass().getEStructuralFeature(feature))).add(child);
  }
}
