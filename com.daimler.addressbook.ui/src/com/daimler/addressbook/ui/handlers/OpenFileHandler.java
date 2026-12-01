package com.daimler.addressbook.ui.handlers;

import java.io.File;
import java.util.List;

import org.eclipse.core.commands.AbstractHandler;
import org.eclipse.core.commands.ExecutionEvent;
import org.eclipse.core.commands.ExecutionException;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.FileDialog;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.ui.handlers.HandlerUtil;

import com.daimler.filetype.FileTypeDescriptor;
import com.daimler.filetype.FileTypeRegistry;
import com.daimler.filetype.IFileType;

/**
 * EXTENSION POINT CONSUMER EXAMPLE: the file dialog offers every file type
 * contributed to com.daimler.filetype.fileType; the selected file is opened by
 * the contribution registered for its extension.
 */
public class OpenFileHandler extends AbstractHandler {

	@Override
	public Object execute(ExecutionEvent event) throws ExecutionException {
		Shell shell = HandlerUtil.getActiveShell(event);
		List<FileTypeDescriptor> fileTypes = FileTypeRegistry.getInstance().getFileTypes();
		if (fileTypes.isEmpty()) {
			MessageDialog.openInformation(shell, "Open File", "No file types are registered.");
			return null;
		}

		// One filter per contribution, plus "all supported" first
		String[] names = new String[fileTypes.size() + 1];
		String[] extensions = new String[fileTypes.size() + 1];
		StringBuilder all = new StringBuilder();
		for (int i = 0; i < fileTypes.size(); i++) {
			FileTypeDescriptor d = fileTypes.get(i);
			names[i + 1] = d.toString();
			extensions[i + 1] = "*." + d.getType();
			all.append(i > 0 ? ";" : "").append(extensions[i + 1]);
		}
		names[0] = "All supported files";
		extensions[0] = all.toString();

		FileDialog dialog = new FileDialog(shell, SWT.OPEN);
		dialog.setText("Open File");
		dialog.setFilterNames(names);
		dialog.setFilterExtensions(extensions);
		String path = dialog.open();
		if (path == null) {
			return null; // cancelled
		}

		File file = new File(path);
		FileTypeDescriptor descriptor = FileTypeRegistry.getInstance().findForFile(file);
		if (descriptor == null) {
			MessageDialog.openWarning(shell, "Open File", "No file type is registered for " + file.getName());
			return null;
		}
		// Only now the contributed class is created (and its plug-in activated)
		IFileType fileType = descriptor.getFileType();
		if (fileType == null) {
			MessageDialog.openError(shell, "Open File",
					"File type '" + descriptor.getId() + "' could not be created. See the Error Log.");
			return null;
		}
		try {
			fileType.open(shell, file);
		} catch (Exception e) {
			MessageDialog.openError(shell, "Open File", "Cannot open " + file.getName() + ":\n" + e.getMessage());
		}
		return null;
	}
}
