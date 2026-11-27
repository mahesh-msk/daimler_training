package com.daimler.addressbook.ui.dialogs;

import java.util.List;

import org.eclipse.jface.dialogs.Dialog;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Text;

import org.eclipse.jface.preference.IPreferenceStore;

import com.daimler.addressbook.ui.Activator;
import com.daimler.addressbook.ui.preferences.PreferenceConstants;
import com.daimler.addressbook.ui.model.Contact;
import com.daimler.addressbook.ui.model.Group;

/** Dialog to enter a new contact and choose its group. */
public class ContactDialog extends Dialog {

	private final List<Group> groups;
	private final Group preselectedGroup;

	private Combo groupCombo;
	private Text nameText;
	private Text phoneText;
	private Text emailText;
	private Text cityText;

	private Contact contact;
	private Group selectedGroup;

	public ContactDialog(Shell parentShell, List<Group> groups, Group preselectedGroup) {
		super(parentShell);
		this.groups = groups;
		this.preselectedGroup = preselectedGroup;
	}

	@Override
	protected void configureShell(Shell shell) {
		super.configureShell(shell);
		shell.setText("Add Contact");
	}

	@Override
	protected Control createDialogArea(Composite parent) {
		Composite area = (Composite) super.createDialogArea(parent);
		Composite container = new Composite(area, SWT.NONE);
		container.setLayout(new GridLayout(2, false));
		container.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));

		new Label(container, SWT.NONE).setText("Group:");
		groupCombo = new Combo(container, SWT.READ_ONLY);
		groupCombo.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
		for (Group group : groups) {
			groupCombo.add(group.getName());
		}
		IPreferenceStore store = Activator.getDefault().getPreferenceStore();
		int index = preselectedGroup != null ? groups.indexOf(preselectedGroup) : -1;
		if (index < 0) {
			// No group selected: use the preference "Default group for new contacts"
			index = groupCombo.indexOf(store.getString(PreferenceConstants.DEFAULT_GROUP));
		}
		groupCombo.select(Math.max(index, 0));

		nameText = createField(container, "Name:");
		phoneText = createField(container, "Phone:");
		emailText = createField(container, "Email:");
		cityText = createField(container, "City:");
		// Preference "Default city for new contacts"
		cityText.setText(store.getString(PreferenceConstants.DEFAULT_CITY));
		return area;
	}

	private Text createField(Composite container, String label) {
		new Label(container, SWT.NONE).setText(label);
		Text text = new Text(container, SWT.BORDER);
		GridData data = new GridData(SWT.FILL, SWT.CENTER, true, false);
		data.widthHint = 250;
		text.setLayoutData(data);
		return text;
	}

	@Override
	protected void okPressed() {
		String name = nameText.getText().trim();
		if (name.isEmpty()) {
			MessageDialog.openError(getShell(), "Add Contact", "Name must not be empty.");
			return; // keep dialog open
		}
		if (groupCombo.getSelectionIndex() < 0) {
			MessageDialog.openError(getShell(), "Add Contact", "Please select a group.");
			return;
		}
		selectedGroup = groups.get(groupCombo.getSelectionIndex());
		contact = new Contact(name, phoneText.getText().trim(), emailText.getText().trim(),
				cityText.getText().trim());
		super.okPressed();
	}

	/** The new contact, or null if the dialog was cancelled. */
	public Contact getContact() {
		return contact;
	}

	public Group getSelectedGroup() {
		return selectedGroup;
	}
}
