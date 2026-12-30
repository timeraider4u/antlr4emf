package io.github.timeraider4u.antlr4emf.gradle;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Properties;
import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.plugins.JavaLibraryPlugin;
import org.gradle.api.plugins.antlr.AntlrPlugin;

/**
 * Sets up a language module: a Java library whose grammars ANTLR compiles. The metamodel, the EMF
 * classes and the tests follow in phase 4 of the plan.
 */
public final class Antlr4EmfPlugin implements Plugin<Project> {

  /** The ANTLR tool the plugin adds, at the version antlr4emf is built and tested with. */
  static final String ANTLR_TOOL = "org.antlr:antlr4:" + antlrVersion();

  @Override
  public void apply(Project project) {
    project.getPluginManager().apply(JavaLibraryPlugin.class);
    project.getPluginManager().apply(AntlrPlugin.class);
    project.getDependencies().add(AntlrPlugin.ANTLR_CONFIGURATION_NAME, ANTLR_TOOL);
  }

  static String antlrVersion() {
    return load("plugin.properties").getProperty("antlrVersion");
  }

  static Properties load(String resource) {
    InputStream in = Antlr4EmfPlugin.class.getResourceAsStream(resource);
    if (in == null) {
      throw new IllegalStateException(resource + " is missing from the plugin jar");
    }
    return read(in);
  }

  static Properties read(InputStream in) {
    Properties properties = new Properties();
    try (in) {
      properties.load(in);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
    return properties;
  }
}
