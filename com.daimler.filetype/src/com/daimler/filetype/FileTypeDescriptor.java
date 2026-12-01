package com.daimler.filetype;

import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.IConfigurationElement;

/**
 * One {@code <fileType>} element contributed to the extension point.
 * <p>
 * Holds the plain attributes (id, name, type) and creates the {@code class}
 * lazily: the contributing plug-in is not loaded (activated) until
 * {@link #getFileType()} is called for the first time.
 */
public final class FileTypeDescriptor {

	static final String ATT_ID = "id"; //$NON-NLS-1$
	static final String ATT_NAME = "name"; //$NON-NLS-1$
	static final String ATT_TYPE = "type"; //$NON-NLS-1$
	static final String ATT_CLASS = "class"; //$NON-NLS-1$

	private final IConfigurationElement element;
	private final String id;
	private final String name;
	private final String type;

	/** Created on first use, then cached. */
	private IFileType fileType;
	private boolean creationFailed;

	FileTypeDescriptor(IConfigurationElement element) {
		this.element = element;
		this.id = element.getAttribute(ATT_ID);
		this.name = element.getAttribute(ATT_NAME);
		this.type = normalizeType(element.getAttribute(ATT_TYPE));
	}

	/** "PDF", ".pdf" and " pdf " all become "pdf". */
	static String normalizeType(String type) {
		if (type == null) {
			return null;
		}
		String t = type.trim().toLowerCase();
		return t.startsWith(".") ? t.substring(1) : t;
	}

	public String getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	/** File extension without the dot, lower case, e.g. "pdf". */
	public String getType() {
		return type;
	}

	/** Fully qualified class name from the {@code class} attribute (does not load the class). */
	public String getClassName() {
		return element.getAttribute(ATT_CLASS);
	}

	/** Symbolic name of the plug-in that contributed this file type. */
	public String getContributor() {
		return element.getContributor().getName();
	}

	/**
	 * Creates (once) and returns the {@link IFileType} implementation.
	 *
	 * @return the implementation, or {@code null} if it could not be created
	 *         (the reason is written to the Error Log)
	 */
	public synchronized IFileType getFileType() {
		if (fileType == null && !creationFailed) {
			try {
				Object object = element.createExecutableExtension(ATT_CLASS);
				if (object instanceof IFileType) {
					fileType = (IFileType) object;
				} else {
					creationFailed = true;
					Activator.logError("File type '" + id + "' from " + getContributor() + ": class "
							+ getClassName() + " does not implement " + IFileType.class.getName(), null);
				}
			} catch (CoreException e) {
				creationFailed = true;
				Activator.logError("File type '" + id + "' from " + getContributor()
						+ ": cannot create class " + getClassName(), e);
			}
		}
		return fileType;
	}

	@Override
	public String toString() {
		return name + " (*." + type + ")";
	}
}
