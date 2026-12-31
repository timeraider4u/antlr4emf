package io.github.timeraider4u.antlr4emf.runtime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.EReference;
import org.eclipse.emf.ecore.EcoreFactory;
import org.eclipse.emf.ecore.EcorePackage;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class XmiFilesTest {

  private static final EcoreFactory ECORE = EcoreFactory.eINSTANCE;

  @TempDir Path folder;

  /** A metamodel such as the generator makes: unit contains lines, a line has a name. */
  private static EPackage metamodel() {
    EClass line = ECORE.createEClass();
    line.setName("Line");
    EAttribute name = ECORE.createEAttribute();
    name.setName("name");
    name.setEType(EcorePackage.Literals.ESTRING);
    line.getEStructuralFeatures().add(name);

    EClass unit = ECORE.createEClass();
    unit.setName("Unit");
    EReference lines = ECORE.createEReference();
    lines.setName("line");
    lines.setEType(line);
    lines.setContainment(true);
    lines.setUpperBound(-1);
    unit.getEStructuralFeatures().add(lines);

    EPackage ePackage = ECORE.createEPackage();
    ePackage.setName("test");
    ePackage.setNsPrefix("test");
    ePackage.setNsURI("https://example.com/antlr4emf/test");
    ePackage.getEClassifiers().add(unit);
    ePackage.getEClassifiers().add(line);
    return ePackage;
  }

  @SuppressWarnings("unchecked")
  private static EObject model(EPackage ePackage, String... names) {
    EClass unitClass = (EClass) ePackage.getEClassifier("Unit");
    EClass lineClass = (EClass) ePackage.getEClassifier("Line");
    EObject unit = EcoreUtil.create(unitClass);
    for (String name : names) {
      EObject line = EcoreUtil.create(lineClass);
      line.eSet(lineClass.getEStructuralFeature("name"), name);
      ((java.util.List<EObject>) unit.eGet(unitClass.getEStructuralFeature("line"))).add(line);
    }
    return unit;
  }

  @Test
  void savedModelLoadsAgainUnchanged() throws IOException {
    EPackage ePackage = metamodel();
    Path file = folder.resolve("unit.xmi");

    XmiFiles.save(model(ePackage, "main", "print"), file);
    EObject loaded = XmiFiles.load(file, ePackage);

    assertTrue(Files.readString(file).contains("name=\"print\""));
    assertFalse(Files.readString(file).contains("\r"), "lines end in \\n alone");
    assertTrue(EcoreUtil.equals(model(ePackage, "main", "print"), loaded));
  }

  @Test
  void fileWithoutRootObjectIsRejected() throws IOException {
    EPackage ePackage = metamodel();
    Path file = folder.resolve("empty.xmi");
    Files.writeString(
        file,
        """
        <?xml version="1.0" encoding="UTF-8"?>
        <xmi:XMI xmi:version="2.0" xmlns:xmi="http://www.omg.org/XMI"/>
        """);

    IOException error = assertThrows(IOException.class, () -> XmiFiles.load(file, ePackage));
    assertEquals(file + " has 0 root objects instead of 1", error.getMessage());
  }
}
