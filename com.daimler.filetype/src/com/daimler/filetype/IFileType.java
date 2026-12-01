package com.daimler.filetype;

import java.io.File;

import org.eclipse.swt.widgets.Shell;

/**
 * Implemented by the class given in the {@code class} attribute of a
 * {@code <fileType>} element of the extension point
 * {@code com.daimler.filetype.fileType}.
 * <p>
 * The class must have a public no-argument constructor: Eclipse creates it with
 * {@code IConfigurationElement.createExecutableExtension("class")}.
 */
public interface IFileType {

	/** Short text describing what this file type does, shown to the user. */
	String getDescription();

	/**
	 * Opens the given file. Called in the UI thread.
	 *
	 * @param shell parent shell for dialogs
	 * @param file  an existing file whose extension matches the {@code type} attribute
	 * @throws Exception if the file cannot be opened; the caller shows the error
	 */
	void open(Shell shell, File file) throws Exception;
}
