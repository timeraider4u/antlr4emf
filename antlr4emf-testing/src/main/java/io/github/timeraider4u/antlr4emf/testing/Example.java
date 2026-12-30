package io.github.timeraider4u.antlr4emf.testing;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * One test of a suite: an input and what each stage expects of it.
 *
 * @param name the test's name
 * @param rule the rule to parse from
 * @param input the text to parse
 * @param tokens the expected tokens as {@code {"TYPE": "text"}}, or null to skip the stage
 * @param tree the expected parse tree in ANTLR's notation, or null to skip the stage
 * @param model the expected model in the form of {@link ModelJson}
 */
record Example(
    String name, String rule, String input, JsonArray tokens, String tree, JsonObject model) {

  /**
   * Reads a test from its JSON entry.
   *
   * <p>An entry has a {@code name}; the input, either as text in {@code input} or as a file next to
   * the suite in {@code file}; the expected {@code model}; and optionally {@code rule}, which
   * overrides the suite's, the expected {@code tokens} and the expected {@code tree}.
   */
  static Example read(JsonObject entry, String suiteRule, Path folder) throws IOException {
    String name = text(entry, "name");
    if (name == null) {
      throw new JsonParseException("a test has no name");
    }
    String rule = text(entry, "rule");
    String inline = text(entry, "input");
    String file = text(entry, "file");
    if ((inline == null) == (file == null)) {
      throw new JsonParseException(name + ": give either input or file");
    }
    String input = inline != null ? inline : Files.readString(folder.resolve(file));
    if (!(entry.get("model") instanceof JsonObject model)) {
      throw new JsonParseException(name + ": the expected model is missing");
    }
    JsonArray tokens = entry.get("tokens") instanceof JsonArray array ? array : null;
    return new Example(
        name, rule != null ? rule : suiteRule, input, tokens, text(entry, "tree"), model);
  }

  private static String text(JsonObject entry, String key) {
    JsonElement value = entry.get(key);
    return value == null || value.isJsonNull() ? null : value.getAsString();
  }
}
