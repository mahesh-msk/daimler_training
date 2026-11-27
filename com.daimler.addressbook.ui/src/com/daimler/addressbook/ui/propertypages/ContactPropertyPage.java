package com.daimler.addressbook.ui.propertypages;

import java.util.regex.Pattern;

import org.eclipse.core.runtime.Adapters;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Text;
import org.eclipse.ui.dialogs.PropertyPage;

import com.daimler.addressbook.ui.model.Contact;

/**
 * Property page "Contact Info", shown in the Properties dialog
 * (right-click a contact > Properties, or Alt+Enter).
 * <p>
 * The workbench passes the selected object with setElement(IAdaptable). Our
 * Contact is not IAdaptable, so Eclipse wraps it; Adapters.adapt(...) gets
 * the Contact back.
 */
public class ContactPropertyPage extends PropertyPage {

	private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

	private Text phoneText;
	private Text emailText;
	private Text cityText;

	private Contact getContact() {
		return Adapters.adapt(getElement(), Contact.class);
	}

	@Override
	protected Control createContents(Composite parent) {
		Contact contact = getContact();
		Composite container = new Composite(parent, SWT.NONE);
		container.setLayout(new GridLayout(2, false));
		container.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));

		// read-only information
		createInfo(container, "Name:", contact.getName());
		createInfo(container, "Group:", contact.getGroup() != null ? contact.getGroup().getName() : "-");

		Label separator = new Label(container, SWT.SEPARATOR | SWT.HORIZONTAL);
		separator.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false, 2, 1));

		// editable values
		phoneText = createField(container, "Phone:");
		emailText = createField(container, "Email:");
		cityText = createField(container, "City:");
		loadValues();

		emailText.addModifyListener(e -> validate());
		return container;
	}

	private void createInfo(Composite container, String label, String value) {
		new Label(container, SWT.NONE).setText(label);
		new Label(container, SWT.NONE).setText(value != null ? value : "");
	}

	private Text createField(Composite container, String label) {
		new Label(container, SWT.NONE).setText(label);
		Text text = new Text(container, SWT.BORDER);
		GridData data = new GridData(SWT.FILL, SWT.CENTER, true, false);
		data.widthHint = 250;
		text.setLayoutData(data);
		return text;
	}

	private void loadValues() {
		Contact contact = getContact();
		phoneText.setText(nonNull(contact.getPhone()));
		emailText.setText(nonNull(contact.getEmail()));
		cityText.setText(nonNull(contact.getCity()));
	}

	/** setValid(false) disables OK and Apply; the error is shown at the top of the dialog. */
	private void validate() {
		String email = emailText.getText().trim();
		if (!email.isEmpty() && !EMAIL.matcher(email).matches()) {
			setErrorMessage("'" + email + "' is not a valid email address.");
			setValid(false);
		} else {
			setErrorMessage(null);
			setValid(true);
		}
	}

	/** OK or Apply: write the values into the model. Return true to allow closing. */
	@Override
	public boolean performOk() {
		Contact contact = getContact();
		contact.setPhone(phoneText.getText().trim());
		contact.setEmail(emailText.getText().trim());
		contact.setCity(cityText.getText().trim());
		return true;
	}

	/** "Restore Defaults": here = discard the changes and show the stored values again. */
	@Override
	protected void performDefaults() {
		loadValues();
		super.performDefaults();
	}

	private static String nonNull(String value) {
		return value != null ? value : "";
	}
}
