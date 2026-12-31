package io.github.timeraider4u.antlr4emf.testing;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.opentest4j.AssertionFailedError;

/** The files next to an example that hold what its stages expect, and the actual files. */
final class Expected {

  /** The expected tokens: a JSON array of {@code {"type": ..., "text": ...}}. Optional. */
  static final String TOKENS = ".tokens.json";

  /** The expected parse tree, as {@link TreeText} writes it. Optional. */
  static final String TREE = ".tree";

  /** The expected model, as XMI. Required. */
  static final String MODEL = ".xmi";

  private Expected() {}

  /** The file next to a file that holds one of its expectations, such as {@code foo.config.xmi}. */
  static Path of(Path file, String suffix) {
    return file.resolveSibling(file.getFileName() + suffix);
  }

  static String read(Path file) throws IOException {
    return Files.readString(file, StandardCharsets.UTF_8);
  }

  /**
   * A failure for an expected file that differs from what the example gave.
   *
   * @param file the expected file
   * @param actual the actual file, named in the message if it was written
   * @param message what a difference means, such as "the grammar is wrong"
   */
  static AssertionFailedError mismatch(
      Path file, Path actual, String message, String expected, String actualText) {
    String copy =
        Files.exists(actual)
            ? ". If " + actual + " is right, copy it over"
            : "; there is no actual file, as the example has syntax errors";
    return new AssertionFailedError(
        message + ": " + file.getFileName() + " does not match" + copy + ".", expected, actualText);
  }
}
