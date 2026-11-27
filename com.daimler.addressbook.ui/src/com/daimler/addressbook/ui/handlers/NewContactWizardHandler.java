package com.daimler.addressbook.ui.handlers;

import org.eclipse.core.commands.AbstractHandler;
import org.eclipse.core.commands.ExecutionEvent;
import org.eclipse.core.commands.ExecutionException;
import org.eclipse.jface.viewers.ISelection;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.jface.wizard.WizardDialog;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.handlers.HandlerUtil;

import com.daimler.addressbook.ui.wizards.NewContactWizard;

/** Opens the New Contact wizard in a WizardDialog. */
public class NewContactWizardHandler extends AbstractHandler {

	@Override
	public Object execute(ExecutionEvent event) throws ExecutionException {
		ISelection selection = HandlerUtil.getCurrentSelection(event);
		IStructuredSelection structured = selection instanceof IStructuredSelection
				? (IStructuredSelection) selection
				: StructuredSelection.EMPTY;

		NewContactWizard wizard = new NewContactWizard();
		wizard.init(PlatformUI.getWorkbench(), structured); // same call the workbench makes for File > New
		WizardDialog dialog = new WizardDialog(HandlerUtil.getActiveShell(event), wizard);
		dialog.open(); // blocks until Finish or Cancel
		return null;
	}
}
