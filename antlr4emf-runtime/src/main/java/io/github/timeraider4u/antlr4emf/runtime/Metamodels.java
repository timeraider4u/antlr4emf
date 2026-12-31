package io.github.timeraider4u.antlr4emf.runtime;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.EcorePackage;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;
import org.eclipse.emf.ecore.xmi.impl.EcoreResourceFactoryImpl;

/** Loads a metamodel from an {@code .ecore} file on the class path, without Eclipse running. */
public final class Metamodels {

  private Metamodels() {}

  /**
   * Loads the metamodel in a class path resource, for use with dynamic EMF.
   *
   * @param anchor the class the resource name is relative to, as in {@link Class#getResource}
   * @param resource the name of the {@code .ecore} file
   * @return the metamodel's package
   * @throws IOException if the resource is missing, cannot be read or does not hold one package
   */
  public static EPackage load(Class<?> anchor, String resource) throws IOException {
    URL url = anchor.getResource(resource);
    if (url == null) {
      throw new IOException(resource + " is missing next to " + anchor.getName());
    }
    // Registers Ecore's own package, which every .ecore file refers to for its data types.
    EPackage ecore = EcorePackage.eINSTANCE;
    ResourceSet resourceSet = new ResourceSetImpl();
    resourceSet.getPackageRegistry().put(ecore.getNsURI(), ecore);
    resourceSet
        .getResourceFactoryRegistry()
        .getExtensionToFactoryMap()
        .put("ecore", new EcoreResourceFactoryImpl());
    // EMF reads file: and jar: URLs alike, so the metamodel loads from a jar too.
    Resource file = resourceSet.createResource(URI.createURI(url.toString()));
    file.load(null);
    List<EObject> contents = file.getContents();
    if (contents.size() != 1 || !(contents.get(0) instanceof EPackage ePackage)) {
      throw new IOException(resource + " does not hold exactly one EPackage");
    }
    return ePackage;
  }
}
