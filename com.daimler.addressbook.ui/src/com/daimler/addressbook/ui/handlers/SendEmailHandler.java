package com.daimler.addressbook.ui.handlers;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.core.commands.AbstractHandler;
import org.eclipse.core.commands.ExecutionEvent;
import org.eclipse.core.commands.ExecutionException;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.viewers.ISelection;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.swt.program.Program;
import org.eclipse.ui.handlers.HandlerUtil;

import com.daimler.addressbook.ui.model.Contact;

/**
 * Opens the default mail program with all selected contacts as recipients.
 * It is only enabled when every selected contact has an email; that check is
 * done in plugin.xml (enabledWhen + ContactPropertyTester), not here.
 */
public class SendEmailHandler extends AbstractHandler {

	@Override
	public Object execute(ExecutionEvent event) throws ExecutionException {
		ISelection selection = HandlerUtil.getCurrentSelection(event);
		List<String> emails = new ArrayList<>();
		if (selection instanceof IStructuredSelection) {
			for (Object element : ((IStructuredSelection) selection).toList()) {
				if (element instanceof Contact) {
					emails.add(((Contact) element).getEmail());
				}
			}
		}
		if (emails.isEmpty()) {
			return null;
		}
		String mailto = "mailto:" + String.join(";", emails);
		if (!Program.launch(mailto)) {
			MessageDialog.openInformation(HandlerUtil.getActiveShell(event), "Send Email",
					"No mail program found.\nRecipients: " + String.join("; ", emails));
		}
		return null;
	}
}
