package com.daimler.addressbook.ui.handlers;

import org.eclipse.core.commands.AbstractHandler;
import org.eclipse.core.commands.ExecutionEvent;
import org.eclipse.core.commands.ExecutionException;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.viewers.ISelection;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.ui.handlers.HandlerUtil;

import com.daimler.addressbook.ui.model.Contact;

/**
 * Shows the details of the selected contact. The menu item is only visible for
 * contacts of the Daimler group (plugin.xml: groupName test with value="Daimler").
 */
public class ContactDetailsHandler extends AbstractHandler {

	@Override
	public Object execute(ExecutionEvent event) throws ExecutionException {
		ISelection selection = HandlerUtil.getCurrentSelection(event);
		if (!(selection instanceof IStructuredSelection)
				|| !(((IStructuredSelection) selection).getFirstElement() instanceof Contact)) {
			return null;
		}
		Contact c = (Contact) ((IStructuredSelection) selection).getFirstElement();
		MessageDialog.openInformation(HandlerUtil.getActiveShell(event), "Daimler Contact Details",
				"Name:\t" + c.getName()
				+ "\nGroup:\t" + (c.getGroup() != null ? c.getGroup().getName() : "-")
				+ "\nPhone:\t" + c.getPhone()
				+ "\nEmail:\t" + c.getEmail()
				+ "\nCity:\t" + c.getCity());
		return null;
	}
}
