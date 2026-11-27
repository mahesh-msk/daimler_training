package com.daimler.addressbook.ui.editors;

import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.ModifyListener;
import org.eclipse.swt.graphics.Font;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Text;
import org.eclipse.jface.resource.JFaceResources;
import org.eclipse.ui.IEditorInput;
import org.eclipse.ui.IEditorSite;
import org.eclipse.ui.IWorkbenchPage;
import org.eclipse.ui.PartInitException;
import org.eclipse.ui.part.EditorPart;

import com.daimler.addressbook.ui.model.AddressBook;
import com.daimler.addressbook.ui.model.Contact;

/**
 * Editor for one Contact, demonstrating the dirty state:
 * <ul>
 * <li>typing in a field -> setDirty(true) -> "*" in the tab, Save enabled</li>
 * <li>Ctrl+S / File > Save -> doSave() writes into the model -> not dirty</li>
 * <li>closing a dirty editor -> workbench asks "Save changes?"</li>
 * <li>contact changed elsewhere (e.g. Properties view) -> reload, but only if not dirty</li>
 * <li>contact removed -> editor closes</li>
 * </ul>
 */
public class ContactEditor extends EditorPart {

	public static final String ID = "com.daimler.addressbook.ui.editors.ContactEditor";

	private Contact contact;
	private boolean dirty;
	/** true while fields are filled from the model: those changes must not make the editor dirty */
	private boolean updatingFields;

	private Label groupLabel;
	private Text nameText;
	private Text phoneText;
	private Text emailText;
	private Text cityText;

	/** Model listener: reload or close when the contact changes outside this editor. */
	private final Runnable modelListener = () -> Display.getDefault().asyncExec(this::modelChanged);

	/** Opens the editor for a contact, or activates it if it is already open. */
	public static void open(IWorkbenchPage page, Contact contact) {
		try {
			page.openEditor(new ContactEditorInput(contact), ID);
		} catch (PartInitException e) {
			MessageDialog.openError(page.getWorkbenchWindow().getShell(), "Contact Editor",
					"Could not open editor: " + e.getMessage());
		}
	}

	// ------------------------------------------------------------------ lifecycle

	/** Called first, before createPartControl: check and remember the input. */
	@Override
	public void init(IEditorSite site, IEditorInput input) throws PartInitException {
		if (!(input instanceof ContactEditorInput)) {
			throw new PartInitException("Invalid input: expected ContactEditorInput");
		}
		setSite(site);
		setInput(input);
		contact = ((ContactEditorInput) input).getContact();
		setPartName(contact.getName());
		setTitleToolTip(input.getToolTipText());
		AddressBook.getInstance().addChangeListener(modelListener);
	}

	@Override
	public void createPartControl(Composite parent) {
		Composite container = new Composite(parent, SWT.NONE);
		container.setLayout(new GridLayout(2, false));

		Label title = new Label(container, SWT.NONE);
		title.setText("Contact Details");
		Font headerFont = JFaceResources.getHeaderFont();
		title.setFont(headerFont);
		title.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false, 2, 1));

		new Label(container, SWT.NONE).setText("Group:");
		groupLabel = new Label(container, SWT.NONE);
		groupLabel.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));

		nameText = createField(container, "Name:");
		phoneText = createField(container, "Phone:");
		emailText = createField(container, "Email:");
		cityText = createField(container, "City:");

		Label hint = new Label(container, SWT.WRAP);
		hint.setText("Change a field: the tab shows '*' (dirty). Save with Ctrl+S.");
		hint.setLayoutData(new GridData(SWT.FILL, SWT.TOP, true, false, 2, 1));

		fillFields();

		// Any user change in a field makes the editor dirty
		ModifyListener markDirty = e -> {
			if (!updatingFields) {
				setDirty(true);
			}
		};
		nameText.addModifyListener(markDirty);
		phoneText.addModifyListener(markDirty);
		emailText.addModifyListener(markDirty);
		cityText.addModifyListener(markDirty);
	}

	private Text createField(Composite container, String label) {
		new Label(container, SWT.NONE).setText(label);
		Text text = new Text(container, SWT.BORDER);
		GridData data = new GridData(SWT.FILL, SWT.CENTER, true, false);
		data.widthHint = 300;
		text.setLayoutData(data);
		return text;
	}

	/** Copies the model values into the fields (without making the editor dirty). */
	private void fillFields() {
		updatingFields = true;
		try {
			groupLabel.setText(contact.getGroup() != null ? contact.getGroup().getName() : "-");
			nameText.setText(nonNull(contact.getName()));
			phoneText.setText(nonNull(contact.getPhone()));
			emailText.setText(nonNull(contact.getEmail()));
			cityText.setText(nonNull(contact.getCity()));
		} finally {
			updatingFields = false;
		}
	}

	// ------------------------------------------------------------------ dirty state

	/** The workbench asks this to show "*" and to enable Save. */
	@Override
	public boolean isDirty() {
		return dirty;
	}

	private void setDirty(boolean dirty) {
		if (this.dirty != dirty) {
			this.dirty = dirty;
			// Tells the workbench to call isDirty() again: updates "*" and the Save action
			firePropertyChange(PROP_DIRTY);
		}
	}

	/** Called by Ctrl+S, File > Save, and "Yes" in the "Save changes?" dialog. */
	@Override
	public void doSave(IProgressMonitor monitor) {
		String name = nameText.getText().trim();
		if (name.isEmpty()) {
			MessageDialog.openError(getSite().getShell(), "Save", "Name must not be empty.");
			if (monitor != null) {
				monitor.setCanceled(true); // tells the workbench that saving failed (e.g. on close)
			}
			return;
		}
		// Write fields into the model; each setter notifies the views
		contact.setName(name);
		contact.setPhone(phoneText.getText().trim());
		contact.setEmail(emailText.getText().trim());
		contact.setCity(cityText.getText().trim());

		setPartName(name);
		setTitleToolTip(getEditorInput().getToolTipText());
		setDirty(false);
	}

	/** No "Save As..." for this editor. */
	@Override
	public boolean isSaveAsAllowed() {
		return false;
	}

	@Override
	public void doSaveAs() {
		// not supported
	}

	// ------------------------------------------------------------------ model changes

	private void modelChanged() {
		if (nameText == null || nameText.isDisposed()) {
			return;
		}
		if (contact.getGroup() == null) {
			// Contact was removed (e.g. Remove Contact in the table): close without asking
			getSite().getPage().closeEditor(this, false);
			return;
		}
		if (!dirty) {
			// Not edited here: show changes made elsewhere (e.g. in the Properties view)
			fillFields();
			setPartName(contact.getName());
		}
		// If dirty, keep the user's unsaved edits
	}

	@Override
	public void dispose() {
		AddressBook.getInstance().removeChangeListener(modelListener);
		super.dispose();
	}

	@Override
	public void setFocus() {
		nameText.setFocus();
	}

	private static String nonNull(String value) {
		return value != null ? value : "";
	}
}
