package com.daimler.addressbook.ui.filetypes;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import org.eclipse.jface.dialogs.Dialog;
import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Text;

import com.daimler.filetype.IFileType;

/**
 * Contributed to com.daimler.filetype.fileType for "txt" (see plugin.xml):
 * shows the file content in a read-only dialog.
 */
public class TextFileType implements IFileType {

	@Override
	public String getDescription() {
		return "Shows the text in a read-only viewer.";
	}

	@Override
	public void open(Shell shell, File file) throws Exception {
		String content = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
		new TextViewerDialog(shell, file.getName(), content).open();
	}

	private static final class TextViewerDialog extends Dialog {

		private final String title;
		private final String content;

		TextViewerDialog(Shell parent, String title, String content) {
			super(parent);
			this.title = title;
			this.content = content;
		}

		@Override
		protected boolean isResizable() {
			return true;
		}

		@Override
		protected void configureShell(Shell newShell) {
			super.configureShell(newShell);
			newShell.setText(title);
			newShell.setSize(700, 500);
		}

		@Override
		protected Control createDialogArea(Composite parent) {
			Composite area = (Composite) super.createDialogArea(parent);
			Text text = new Text(area, SWT.MULTI | SWT.READ_ONLY | SWT.BORDER | SWT.V_SCROLL | SWT.H_SCROLL);
			text.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));
			text.setText(content);
			return area;
		}

		@Override
		protected void createButtonsForButtonBar(Composite parent) {
			createButton(parent, IDialogConstants.OK_ID, IDialogConstants.CLOSE_LABEL, true);
		}
	}
}
