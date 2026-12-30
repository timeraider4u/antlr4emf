package io.github.timeraider4u.antlr4emf.testing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.google.gson.JsonParser;
import io.github.timeraider4u.antlr4emf.testing.pairs.PairsLanguage;
import java.util.List;
import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.EReference;
import org.eclipse.emf.ecore.EcoreFactory;
import org.eclipse.emf.ecore.EcorePackage;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.junit.jupiter.api.Test;

class ModelJsonTest {

  private static final EcoreFactory ECORE = EcoreFactory.eINSTANCE;

  @Test
  @SuppressWarnings("unchecked")
  void subclassIsNamedAndUnsetFeaturesAreLeftOut() {
    EObject list = PairsLanguage.create("List");
    EObject special = PairsLanguage.create("SpecialPair");
    special.eSet(special.eClass().getEStructuralFeature("key"), "k");
    ((List<EObject>) list.eGet(list.eClass().getEStructuralFeature("pair"))).add(special);

    assertEquals(
        JsonParser.parseString(
            "{\"class\": \"List\", \"pair\": [{\"class\": \"SpecialPair\", \"key\": \"k\"}]}"),
        ModelJson.of(list));
  }

  @Test
  @SuppressWarnings("unchecked")
  void manyValuedAttributeIsAnArray() {
    EClass words = ECORE.createEClass();
    words.setName("Words");
    EAttribute word = ECORE.createEAttribute();
    word.setName("word");
    word.setUpperBound(-1);
    word.setEType(EcorePackage.Literals.ESTRING);
    words.getEStructuralFeatures().add(word);
    ECORE.createEPackage().getEClassifiers().add(words);
    EObject object = EcoreUtil.create(words);
    ((List<Object>) object.eGet(word)).addAll(List.of("one", "two"));

    assertEquals(
        JsonParser.parseString("{\"class\": \"Words\", \"word\": [\"one\", \"two\"]}"),
        ModelJson.of(object));
  }

  @Test
  void crossReferenceIsRejected() {
    EClass node = ECORE.createEClass();
    node.setName("Node");
    EReference next = ECORE.createEReference();
    next.setName("next");
    next.setEType(node);
    node.getEStructuralFeatures().add(next);
    EPackage ePackage = ECORE.createEPackage();
    ePackage.getEClassifiers().add(node);
    EObject first = EcoreUtil.create(node);
    first.eSet(next, EcoreUtil.create(node));

    IllegalArgumentException error =
        assertThrows(IllegalArgumentException.class, () -> ModelJson.of(first));
    assertEquals("cross-reference next cannot be compared yet", error.getMessage());
  }
}
