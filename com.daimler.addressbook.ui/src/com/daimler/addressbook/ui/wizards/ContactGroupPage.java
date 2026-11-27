package com.daimler.addressbook.ui.wizards;

import java.util.List;

import org.eclipse.jface.dialogs.IMessageProvider;
import org.eclipse.jface.wizard.WizardPage;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Text;

import com.daimler.addressbook.ui.model.Contact;
import com.daimler.addressbook.ui.model.Group;

/**
 * Page 1 of the New Contact wizard: group and name.
 * Shows how a page validates its input and controls the Next/Finish buttons
 * with setPageComplete(), setErrorMessage() and setMessage().
 */
public class ContactGroupPage extends WizardPage {

	private final List<Group> groups;
	private final Group preselectedGroup;

	private Combo groupCombo;
	private Text nameText;

	public ContactGroupPage(List<Group> groups, Group preselectedGroup) {
		super("contactGroupPage");          // page name (internal id)
		setTitle("Group and Name");          // bold title in the banner
		setDescription("Select the group and enter the name of the new contact.");
		this.groups = groups;
		this.preselectedGroup = preselectedGroup;
	}

	/** Builds the page UI. Must call setControl(...) with the top-level composite. */
	@Override
	public void createControl(Composite parent) {
		Composite container = new Composite(parent, SWT.NONE);
		container.setLayout(new GridLayout(2, false));

		new Label(container, SWT.NONE).setText("Group:");
		groupCombo = new Combo(container, SWT.READ_ONLY);
		groupCombo.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
		for (Group group : groups) {
			groupCombo.add(group.getName());
		}
		int index = preselectedGroup != null ? groups.indexOf(preselectedGroup) : 0;
		groupCombo.select(Math.max(index, 0));

		new Label(container, SWT.NONE).setText("Name:");
		nameText = new Text(container, SWT.BORDER);
		nameText.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));

		// Re-validate on every change
		groupCombo.addModifyListener(e -> validate());
		nameText.addModifyListener(e -> validate());

		setControl(container);
		validate();
		// Do not show an error before the user typed anything
		setErrorMessage(null);
	}

	private void validate() {
		String name = getContactName();
		if (name.isEmpty()) {
			setErrorMessage("Name must not be empty.");
			setPageComplete(false);              // disables Next and Finish
			return;
		}
		setErrorMessage(null);
		setPageComplete(true);

		// A warning does not block the page
		Group group = getSelectedGroup();
		boolean exists = group != null && group.getContacts().stream()
				.map(Contact::getName).anyMatch(name::equalsIgnoreCase);
		if (exists) {
			setMessage("A contact named '" + name + "' already exists in " + group.getName() + ".",
					IMessageProvider.WARNING);
		} else {
			setMessage(null);                     // back to the description
		}
	}

	public String getContactName() {
		return nameText.getText().trim();
	}

	public Group getSelectedGroup() {
		int index = groupCombo.getSelectionIndex();
		return index >= 0 ? groups.get(index) : null;
	}

	@Override
	public void setVisible(boolean visible) {
		super.setVisible(visible);
		if (visible) {
			nameText.setFocus();
		}
	}
}
