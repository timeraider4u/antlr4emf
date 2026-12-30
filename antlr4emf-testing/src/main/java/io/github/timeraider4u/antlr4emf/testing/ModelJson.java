package io.github.timeraider4u.antlr4emf.testing;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.util.List;
import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EReference;
import org.eclipse.emf.ecore.EStructuralFeature;

/**
 * Writes an EMF model as JSON, the form the suites expect models in. An object lists the features
 * that are set, by name: attributes as strings, contained objects as objects, lists as arrays. Its
 * class is named under {@code "class"} only where the feature's type does not say it: at the root,
 * and for subclasses.
 */
final class ModelJson {

  /** The key that names an object's class. */
  static final String CLASS = "class";

  private static final Gson PRETTY = new GsonBuilder().setPrettyPrinting().create();

  private ModelJson() {}

  /** The JSON form of a model. */
  static JsonObject of(EObject root) {
    JsonObject json = new JsonObject();
    json.addProperty(CLASS, root.eClass().getName());
    addFeatures(root, json);
    return json;
  }

  /** Indented JSON, for failure messages. */
  static String pretty(JsonElement json) {
    return PRETTY.toJson(json);
  }

  private static JsonObject contained(EObject object, EClass declared) {
    JsonObject json = new JsonObject();
    if (!object.eClass().equals(declared)) {
      json.addProperty(CLASS, object.eClass().getName());
    }
    addFeatures(object, json);
    return json;
  }

  private static void addFeatures(EObject object, JsonObject json) {
    for (EStructuralFeature feature : object.eClass().getEAllStructuralFeatures()) {
      if (object.eIsSet(feature)) {
        json.add(feature.getName(), value(object, feature));
      }
    }
  }

  private static JsonElement value(EObject object, EStructuralFeature feature) {
    Object value = object.eGet(feature);
    if (!feature.isMany()) {
      return single(feature, value);
    }
    JsonArray array = new JsonArray();
    for (Object element : (List<?>) value) {
      array.add(single(feature, element));
    }
    return array;
  }

  private static JsonElement single(EStructuralFeature feature, Object value) {
    if (feature instanceof EAttribute) {
      return new JsonPrimitive(String.valueOf(value));
    }
    EReference reference = (EReference) feature;
    if (!reference.isContainment()) {
      throw new IllegalArgumentException(
          "cross-reference " + reference.getName() + " cannot be compared yet");
    }
    return contained((EObject) value, reference.getEReferenceType());
  }
}
