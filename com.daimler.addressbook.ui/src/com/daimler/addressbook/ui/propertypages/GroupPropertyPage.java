package com.daimler.addressbook.ui.propertypages;

import org.eclipse.core.runtime.Adapters;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.List;
import org.eclipse.ui.dialogs.PropertyPage;

import com.daimler.addressbook.ui.model.Contact;
import com.daimler.addressbook.ui.model.Group;

/**
 * Read-only property page "Group Info" for groups.
 * Shows that plugin.xml (enabledWhen) decides which pages appear for which object.
 */
public class GroupPropertyPage extends PropertyPage {

	public GroupPropertyPage() {
		noDefaultAndApplyButton(); // read-only page: no "Restore Defaults" / "Apply"
	}

	@Override
	protected Control createContents(Composite parent) {
		Group group = Adapters.adapt(getElement(), Group.class);

		Composite container = new Composite(parent, SWT.NONE);
		container.setLayout(new GridLayout(2, false));
		container.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));

		new Label(container, SWT.NONE).setText("Group:");
		new Label(container, SWT.NONE).setText(group.getName());

		new Label(container, SWT.NONE).setText("Contacts:");
		new Label(container, SWT.NONE).setText(String.valueOf(group.getContacts().size()));

		Label membersLabel = new Label(container, SWT.NONE);
		membersLabel.setText("Members:");
		membersLabel.setLayoutData(new GridData(SWT.LEFT, SWT.TOP, false, false));
		List members = new List(container, SWT.BORDER | SWT.V_SCROLL);
		GridData data = new GridData(SWT.FILL, SWT.FILL, true, true);
		data.heightHint = 100;
		members.setLayoutData(data);
		for (Contact contact : group.getContacts()) {
			members.add(contact.getName() + "  (" + contact.getCity() + ")");
		}
		return container;
	}
}
