package io.github.timeraider4u.antlr4emf.example.dotconfig;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import io.github.timeraider4u.antlr4emf.runtime.XmiFiles;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.io.TempDir;

class DotconfigTest {

  @TempDir Path folder;

  private static List<?> lines(EObject file) {
    return (List<?>) file.eGet(file.eClass().getEStructuralFeature("line"));
  }

  @Test
  void brokenLineKeepsTheRest() {
    EObject file = Dotconfig.parse("CONFIG_A=yes\nCONFIG_B=y\n");

    assertEquals(3, lines(file).size());
    EObject second = (EObject) lines(file).get(1);
    assertTrue(second.eIsSet(second.eClass().getEStructuralFeature("entry")));
  }

  @Test
  void metamodelIsTheHandwrittenOne() {
    assertEquals("dotconfig", Dotconfig.metamodel().getName());
    assertFalse(Dotconfig.metamodel().getEClassifiers().isEmpty());
  }

  @Test
  void missingMetamodelFailsUnchecked() {
    UncheckedIOException error =
        assertThrows(UncheckedIOException.class, () -> Dotconfig.loadMetamodel("none.ecore"));
    assertTrue(error.getMessage().contains("none.ecore is missing"), error.getMessage());
  }

  /**
   * Parses the kernel configurations installed on this machine, such as
   * /boot/config-6.8.0-31-generic on Ubuntu: thousands of lines of real kconfig output, without
   * copying any into the repository. Each becomes a model with one line per line of the file, which
   * survives XMI. Skipped where none exist.
   */
  @TestFactory
  Stream<DynamicTest> installedKernelConfigsBecomeModels() throws IOException {
    Path boot = Path.of("/boot");
    List<Path> configs = List.of();
    if (Files.isDirectory(boot)) {
      try (Stream<Path> files = Files.list(boot)) {
        configs =
            files
                .filter(p -> p.getFileName().toString().startsWith("config-"))
                .filter(Files::isReadable)
                .sorted()
                .toList();
      }
    }
    assumeTrue(!configs.isEmpty(), "no /boot/config-* on this machine");
    return configs.stream()
        .map(path -> DynamicTest.dynamicTest(path.toString(), () -> check(path)));
  }

  private void check(Path config) throws IOException {
    String text = Files.readString(config);
    EObject model = Dotconfig.parse(text);
    assertEquals(text.split("\n", -1).length, lines(model).size());
    Path xmi = folder.resolve(config.getFileName() + ".xmi");
    XmiFiles.save(EcoreUtil.copy(model), xmi);
    assertTrue(EcoreUtil.equals(model, XmiFiles.load(xmi, Dotconfig.metamodel())));
  }
}
