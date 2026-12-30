package io.github.timeraider4u.antlr4emf.gradle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;
import org.gradle.api.Project;
import org.gradle.api.artifacts.Dependency;
import org.gradle.testfixtures.ProjectBuilder;
import org.junit.jupiter.api.Test;

class Antlr4EmfPluginTest {

  @Test
  void setsUpJavaLibraryWithAntlr() {
    Project project = ProjectBuilder.builder().build();

    project.getPluginManager().apply("io.github.timeraider4u.antlr4emf");

    assertTrue(project.getPluginManager().hasPlugin("java-library"));
    assertTrue(project.getPluginManager().hasPlugin("antlr"));
    List<String> tools =
        project.getConfigurations().getByName("antlr").getDependencies().stream()
            .map(Antlr4EmfPluginTest::coordinates)
            .toList();
    assertEquals(List.of(Antlr4EmfPlugin.ANTLR_TOOL), tools);
  }

  @Test
  void antlrVersionComesFromTheVersionCatalog() {
    assertTrue(Antlr4EmfPlugin.antlrVersion().matches("4\\.\\d+\\.\\d+"));
  }

  @Test
  void missingResourceIsReported() {
    IllegalStateException error =
        assertThrows(IllegalStateException.class, () -> Antlr4EmfPlugin.load("missing.properties"));
    assertEquals("missing.properties is missing from the plugin jar", error.getMessage());
  }

  @Test
  void readErrorIsReported() {
    InputStream broken =
        new InputStream() {
          @Override
          public int read() throws IOException {
            throw new IOException("disk gone");
          }

          @Override
          public int read(byte[] buffer, int offset, int length) throws IOException {
            return read();
          }
        };

    UncheckedIOException error =
        assertThrows(UncheckedIOException.class, () -> Antlr4EmfPlugin.read(broken));
    assertEquals("disk gone", error.getCause().getMessage());
  }

  private static String coordinates(Dependency dependency) {
    return dependency.getGroup() + ":" + dependency.getName() + ":" + dependency.getVersion();
  }
}
