package com.daimler.addressbook.ui.handlers;

import org.eclipse.core.commands.AbstractHandler;
import org.eclipse.core.commands.ExecutionEvent;
import org.eclipse.core.commands.ExecutionException;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.viewers.ISelection;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.ui.handlers.HandlerUtil;

/**
 * Handler for the popup (context menu) command of TrainingView.
 * Shows the items currently selected in the viewer.
 */
public class ShowSelectionHandler extends AbstractHandler {

	@Override
	public Object execute(ExecutionEvent event) throws ExecutionException {
		ISelection selection = HandlerUtil.getCurrentSelection(event);
		String message = "Nothing selected";
		if (selection instanceof IStructuredSelection && !selection.isEmpty()) {
			message = "Selected: " + ((IStructuredSelection) selection).toList();
		}
		MessageDialog.openInformation(HandlerUtil.getActiveShell(event), "Popup", message);
		return null;
	}
}
