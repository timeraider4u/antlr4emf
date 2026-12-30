package io.github.timeraider4u.antlr4emf.runtime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Path;
import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.EReference;
import org.eclipse.emf.ecore.EcorePackage;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class MetamodelsTest {

  @TempDir Path folder;

  @Test
  void loadsClassesAndFeatures() throws IOException {
    EPackage ePackage = Metamodels.load(MetamodelsTest.class, "unit.ecore");

    assertEquals("https://example.com/antlr4emf/test", ePackage.getNsURI());
    EClass unit = (EClass) ePackage.getEClassifier("Unit");
    EReference line = (EReference) unit.getEStructuralFeature("line");
    assertTrue(line.isContainment());
    assertSame(ePackage.getEClassifier("Line"), line.getEReferenceType());
    EAttribute name = (EAttribute) ((EClass) line.getEType()).getEStructuralFeature("name");
    assertSame(EcorePackage.Literals.ESTRING, name.getEType());
  }

  @Test
  void dynamicModelSurvivesXmi() throws IOException {
    EPackage ePackage = Metamodels.load(MetamodelsTest.class, "unit.ecore");
    EClass unitClass = (EClass) ePackage.getEClassifier("Unit");
    EObject unit = EcoreUtil.create(unitClass);
    Path file = folder.resolve("unit.xmi");

    XmiFiles.save(unit, file);

    assertTrue(EcoreUtil.equals(unit, XmiFiles.load(file, ePackage)));
  }

  @Test
  void missingResourceIsReported() {
    IOException error =
        assertThrows(IOException.class, () -> Metamodels.load(MetamodelsTest.class, "none.ecore"));
    assertEquals(
        "none.ecore is missing next to " + MetamodelsTest.class.getName(), error.getMessage());
  }

  @Test
  void fileWithTwoPackagesIsRejected() {
    IOException error =
        assertThrows(IOException.class, () -> Metamodels.load(MetamodelsTest.class, "two.ecore"));
    assertEquals("two.ecore does not hold exactly one EPackage", error.getMessage());
  }

  @Test
  void fileWithClassAtTheRootIsRejected() {
    IOException error =
        assertThrows(IOException.class, () -> Metamodels.load(MetamodelsTest.class, "class.ecore"));
    assertEquals("class.ecore does not hold exactly one EPackage", error.getMessage());
  }
}
