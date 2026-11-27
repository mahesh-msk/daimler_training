package com.daimler.addressbook.ui.wizards;

import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.jface.wizard.Wizard;
import org.eclipse.ui.INewWizard;
import org.eclipse.ui.IWorkbench;
import org.eclipse.ui.IWorkbenchPage;
import org.eclipse.ui.IWorkbenchWindow;

import com.daimler.addressbook.ui.Activator;
import com.daimler.addressbook.ui.editors.ContactEditor;
import com.daimler.addressbook.ui.preferences.PreferenceConstants;
import com.daimler.addressbook.ui.model.AddressBook;
import com.daimler.addressbook.ui.model.Contact;
import com.daimler.addressbook.ui.model.Group;

/**
 * "New Contact" wizard with two pages.
 * <p>
 * Implements INewWizard so it can be registered with the
 * org.eclipse.ui.newWizards extension point (File > New > Other...). The
 * workbench then calls init(workbench, selection) before opening it.
 * NewContactWizardHandler opens the same wizard from menus.
 */
public class NewContactWizard extends Wizard implements INewWizard {

	private IWorkbench workbench;
	private Group preselectedGroup;

	private ContactGroupPage groupPage;
	private ContactDetailsPage detailsPage;

	public NewContactWizard() {
		setWindowTitle("New Contact");
		setNeedsProgressMonitor(false);
	}

	/** Called by the workbench (or our handler) before the wizard opens. */
	@Override
	public void init(IWorkbench workbench, IStructuredSelection selection) {
		this.workbench = workbench;
		Object first = selection != null ? selection.getFirstElement() : null;
		if (first instanceof Group) {
			preselectedGroup = (Group) first;
		} else if (first instanceof Contact) {
			preselectedGroup = ((Contact) first).getGroup();
		}
		if (preselectedGroup == null) {
			// Nothing useful selected: use the preference "Default group for new contacts"
			String defaultGroup = Activator.getDefault().getPreferenceStore()
					.getString(PreferenceConstants.DEFAULT_GROUP);
			for (Group group : AddressBook.getInstance().getGroups()) {
				if (group.getName().equals(defaultGroup)) {
					preselectedGroup = group;
				}
			}
		}
	}

	/** Creates the pages in the order they are shown. */
	@Override
	public void addPages() {
		groupPage = new ContactGroupPage(AddressBook.getInstance().getGroups(), preselectedGroup);
		detailsPage = new ContactDetailsPage();
		addPage(groupPage);
		addPage(detailsPage);
	}

	/**
	 * Finish is enabled when all pages are complete (default canFinish()).
	 * Return true to close the wizard, false to keep it open.
	 */
	@Override
	public boolean performFinish() {
		Group group = groupPage.getSelectedGroup();
		if (group == null) {
			return false;
		}
		Contact contact = new Contact(groupPage.getContactName(), detailsPage.getPhone(),
				detailsPage.getEmail(), detailsPage.getCity());
		group.addContact(contact); // model fires change -> tree and table refresh

		if (detailsPage.isOpenEditor() && workbench != null) {
			IWorkbenchWindow window = workbench.getActiveWorkbenchWindow();
			IWorkbenchPage page = window != null ? window.getActivePage() : null;
			if (page != null) {
				ContactEditor.open(page, contact);
			}
		}
		return true;
	}
}
