package com.daimler.addressbook.ui.handlers;

import org.eclipse.core.commands.AbstractHandler;
import org.eclipse.core.commands.ExecutionEvent;
import org.eclipse.core.commands.ExecutionException;
import org.eclipse.jface.viewers.ISelection;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.ui.handlers.HandlerUtil;

import com.daimler.addressbook.ui.editors.ContactEditor;
import com.daimler.addressbook.ui.model.Contact;

/** Opens the selected contact in the Contact Editor. */
public class OpenContactEditorHandler extends AbstractHandler {

	@Override
	public Object execute(ExecutionEvent event) throws ExecutionException {
		ISelection selection = HandlerUtil.getCurrentSelection(event);
		if (selection instanceof IStructuredSelection) {
			Object first = ((IStructuredSelection) selection).getFirstElement();
			if (first instanceof Contact) {
				ContactEditor.open(HandlerUtil.getActiveWorkbenchWindowChecked(event).getActivePage(),
						(Contact) first);
			}
		}
		return null;
	}
}
