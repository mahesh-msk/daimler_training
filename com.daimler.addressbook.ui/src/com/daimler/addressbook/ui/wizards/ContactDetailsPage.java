package com.daimler.addressbook.ui.wizards;

import java.util.regex.Pattern;

import org.eclipse.jface.wizard.WizardPage;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Text;

import com.daimler.addressbook.ui.Activator;
import com.daimler.addressbook.ui.preferences.PreferenceConstants;

/**
 * Page 2 of the New Contact wizard: phone, email, city.
 * All fields are optional, but a given email must be valid.
 */
public class ContactDetailsPage extends WizardPage {

	private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

	private Text phoneText;
	private Text emailText;
	private Text cityText;
	private Button openEditorCheck;

	public ContactDetailsPage() {
		super("contactDetailsPage");
		setTitle("Contact Details");
		setDescription("Enter phone, email and city (optional).");
	}

	@Override
	public void createControl(Composite parent) {
		Composite container = new Composite(parent, SWT.NONE);
		container.setLayout(new GridLayout(2, false));

		phoneText = createField(container, "Phone:");
		emailText = createField(container, "Email:");
		cityText = createField(container, "City:");
		// Preference "Default city for new contacts"
		cityText.setText(Activator.getDefault().getPreferenceStore().getString(PreferenceConstants.DEFAULT_CITY));

		openEditorCheck = new Button(container, SWT.CHECK);
		openEditorCheck.setText("Open the new contact in the editor");
		openEditorCheck.setSelection(true);
		openEditorCheck.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false, 2, 1));

		emailText.addModifyListener(e -> validate());

		setControl(container);
		// Page starts complete: all fields are optional
		setPageComplete(true);
	}

	private Text createField(Composite container, String label) {
		new Label(container, SWT.NONE).setText(label);
		Text text = new Text(container, SWT.BORDER);
		text.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
		return text;
	}

	private void validate() {
		String email = getEmail();
		if (!email.isEmpty() && !EMAIL.matcher(email).matches()) {
			setErrorMessage("'" + email + "' is not a valid email address.");
			setPageComplete(false);
		} else {
			setErrorMessage(null);
			setPageComplete(true);
		}
	}

	@Override
	public void setVisible(boolean visible) {
		super.setVisible(visible);
		if (visible) {
			phoneText.setFocus();
		}
	}

	// Values are read by the wizard in performFinish(). Finish can be clicked on
	// page 1, so this page may never have been shown: the fields are then empty.
	// (By default WizardDialog creates the controls of all pages when it opens;
	// the null checks only matter if a wizard creates its pages lazily.)

	public String getPhone() {
		return phoneText != null ? phoneText.getText().trim() : "";
	}

	public String getEmail() {
		return emailText != null ? emailText.getText().trim() : "";
	}

	public String getCity() {
		return cityText != null ? cityText.getText().trim() : "";
	}

	public boolean isOpenEditor() {
		return openEditorCheck == null || openEditorCheck.getSelection();
	}
}
