package com.daimler.filetype;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.eclipse.core.runtime.IConfigurationElement;
import org.eclipse.core.runtime.IStatus;
import org.eclipse.core.runtime.Platform;

/**
 * Reads all contributions to the extension point
 * {@value #EXTENSION_POINT_ID} from the Eclipse extension registry.
 * <p>
 * Usage:
 *
 * <pre>
 * for (FileTypeDescriptor d : FileTypeRegistry.getInstance().getFileTypes()) { ... }
 * FileTypeDescriptor d = FileTypeRegistry.getInstance().findForFile(file);
 * </pre>
 */
public final class FileTypeRegistry {

	/** Bundle-SymbolicName + "." + id of the extension-point in plugin.xml */
	public static final String EXTENSION_POINT_ID = "com.daimler.filetype.fileType"; //$NON-NLS-1$

	private static final String ELEMENT_FILE_TYPE = "fileType"; //$NON-NLS-1$

	private static final FileTypeRegistry INSTANCE = new FileTypeRegistry();

	/** type (extension) -> descriptor, in contribution order. Read on first use. */
	private Map<String, FileTypeDescriptor> fileTypes;

	private FileTypeRegistry() {
	}

	public static FileTypeRegistry getInstance() {
		return INSTANCE;
	}

	/** All valid contributed file types. */
	public synchronized List<FileTypeDescriptor> getFileTypes() {
		return Collections.unmodifiableList(new ArrayList<>(getMap().values()));
	}

	/** The file type for an extension such as "pdf" or ".PDF", or {@code null}. */
	public synchronized FileTypeDescriptor findByType(String type) {
		String key = FileTypeDescriptor.normalizeType(type);
		return key != null ? getMap().get(key) : null;
	}

	/** The file type matching the extension of the file name, or {@code null}. */
	public FileTypeDescriptor findForFile(File file) {
		String fileName = file.getName();
		int dot = fileName.lastIndexOf('.');
		return dot >= 0 ? findByType(fileName.substring(dot + 1)) : null;
	}

	private Map<String, FileTypeDescriptor> getMap() {
		if (fileTypes == null) {
			fileTypes = readExtensions();
		}
		return fileTypes;
	}

	/**
	 * Reads the plugin.xml contributions. Only the XML is read here: no
	 * contributed class is loaded, so no contributing plug-in gets activated.
	 */
	private static Map<String, FileTypeDescriptor> readExtensions() {
		Map<String, FileTypeDescriptor> result = new LinkedHashMap<>();
		IConfigurationElement[] elements = Platform.getExtensionRegistry()
				.getConfigurationElementsFor(EXTENSION_POINT_ID);
		for (IConfigurationElement element : elements) {
			if (!ELEMENT_FILE_TYPE.equals(element.getName())) {
				continue;
			}
			String contributor = element.getContributor().getName();
			if (!isValid(element, contributor)) {
				continue;
			}
			FileTypeDescriptor descriptor = new FileTypeDescriptor(element);
			FileTypeDescriptor existing = result.get(descriptor.getType());
			if (existing != null) {
				Activator.log(IStatus.WARNING, "File type '" + descriptor.getId() + "' from " + contributor
						+ " ignored: type '" + descriptor.getType() + "' is already registered by '"
						+ existing.getId() + "' from " + existing.getContributor(), null);
				continue;
			}
			result.put(descriptor.getType(), descriptor);
		}
		return result;
	}

	/** Required attributes must be present; otherwise log and skip the element. */
	private static boolean isValid(IConfigurationElement element, String contributor) {
		for (String attribute : new String[] { FileTypeDescriptor.ATT_ID, FileTypeDescriptor.ATT_NAME,
				FileTypeDescriptor.ATT_TYPE, FileTypeDescriptor.ATT_CLASS }) {
			String value = element.getAttribute(attribute);
			if (value == null || value.trim().isEmpty()) {
				Activator.logError("Invalid fileType contribution from " + contributor + ": attribute '"
						+ attribute + "' is missing", null);
				return false;
			}
		}
		return true;
	}
}
