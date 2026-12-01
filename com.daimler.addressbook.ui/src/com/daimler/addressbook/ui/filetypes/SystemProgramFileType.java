package com.daimler.addressbook.ui.filetypes;

import java.io.File;

import org.eclipse.swt.program.Program;
import org.eclipse.swt.widgets.Shell;

import com.daimler.filetype.IFileType;

/**
 * Contributed to com.daimler.filetype.fileType for "pdf" and "doc" (see
 * plugin.xml): opens the file with the program the operating system
 * associates with it (e.g. Acrobat Reader, Word).
 */
public class SystemProgramFileType implements IFileType {

	@Override
	public String getDescription() {
		return "Opens the file with the program registered in the operating system.";
	}

	@Override
	public void open(Shell shell, File file) throws Exception {
		if (!Program.launch(file.getAbsolutePath())) {
			throw new Exception("No program is registered for " + file.getName());
		}
	}
}
