package io.github.timeraider4u.antlr4emf.runtime;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;
import org.eclipse.emf.ecore.xmi.XMLResource;
import org.eclipse.emf.ecore.xmi.impl.XMIResourceFactoryImpl;

/** Saves EMF models as XMI files and loads them again, without Eclipse running. */
public final class XmiFiles {

  private XmiFiles() {}

  /**
   * Saves a model to an XMI file, with lines ending in {@code \n} on every platform.
   *
   * @param root the model's root object; it is moved into the new resource
   * @param file the file to write
   * @throws IOException if the file cannot be written
   */
  public static void save(EObject root, Path file) throws IOException {
    Resource resource = newResourceSet().createResource(uriOf(file));
    resource.getContents().add(root);
    resource.save(Map.of(XMLResource.OPTION_LINE_DELIMITER, "\n"));
  }

  /**
   * Loads a model with one root object from an XMI file.
   *
   * @param file the file to read
   * @param ePackage the metamodel the file's objects belong to
   * @return the model's root object
   * @throws IOException if the file cannot be read or does not hold exactly one root object
   */
  public static EObject load(Path file, EPackage ePackage) throws IOException {
    ResourceSet resourceSet = newResourceSet();
    resourceSet.getPackageRegistry().put(ePackage.getNsURI(), ePackage);
    Resource resource = resourceSet.createResource(uriOf(file));
    resource.load(null);
    List<EObject> contents = resource.getContents();
    if (contents.size() != 1) {
      throw new IOException(file + " has " + contents.size() + " root objects instead of 1");
    }
    return contents.get(0);
  }

  private static ResourceSet newResourceSet() {
    ResourceSet resourceSet = new ResourceSetImpl();
    resourceSet
        .getResourceFactoryRegistry()
        .getExtensionToFactoryMap()
        .put(Resource.Factory.Registry.DEFAULT_EXTENSION, new XMIResourceFactoryImpl());
    return resourceSet;
  }

  private static URI uriOf(Path file) {
    return URI.createFileURI(file.toAbsolutePath().toString());
  }
}
