package io.github.timeraider4u.antlr4emf.testing;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.opentest4j.AssertionFailedError;

/**
 * The files next to an example that hold what its stages expect, and the update mode that writes
 * them from the current output.
 */
final class Expected {

  /** The expected tokens: a JSON array of {@code {"type": ..., "text": ...}}. Optional. */
  static final String TOKENS = ".tokens.json";

  /** The expected parse tree, as {@link TreeText} writes it. Optional. */
  static final String TREE = ".tree";

  /** The expected model, as XMI. */
  static final String MODEL = ".xmi";

  private Expected() {}

  /** Whether a file is an example: not an expectation file, and not a dot-file such as .gitkeep. */
  static boolean isExample(Path file) {
    String name = file.getFileName().toString();
    return !name.startsWith(".")
        && !name.endsWith(TOKENS)
        && !name.endsWith(TREE)
        && !name.endsWith(MODEL);
  }

  /** The file next to an example that holds one of its expectations. */
  static Path of(Path example, String suffix) {
    return example.resolveSibling(example.getFileName() + suffix);
  }

  static String read(Path file) throws IOException {
    return Files.readString(file, StandardCharsets.UTF_8);
  }

  /**
   * Compares text with the expected file, or writes the file in update mode.
   *
   * @param message what a difference means, such as "the grammar is wrong"
   */
  static void text(Path file, String actual, boolean update, String message) throws IOException {
    if (update) {
      Files.writeString(file, actual, StandardCharsets.UTF_8);
      return;
    }
    String expected = read(file);
    if (!expected.equals(actual)) {
      throw mismatch(file, message, expected, actual);
    }
  }

  static AssertionFailedError mismatch(Path file, String message, String expected, String actual) {
    return new AssertionFailedError(
        message
            + ": "
            + file.getFileName()
            + " does not match. If the change is intended, run the tests with -D"
            + LanguageSuites.UPDATE_PROPERTY
            + "=true and review the diff.",
        expected,
        actual);
  }
}
