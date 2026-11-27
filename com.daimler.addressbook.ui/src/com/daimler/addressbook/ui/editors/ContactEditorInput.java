package com.daimler.addressbook.ui.editors;

import org.eclipse.jface.resource.ImageDescriptor;
import org.eclipse.ui.IEditorInput;
import org.eclipse.ui.IPersistableElement;
import org.eclipse.ui.ISharedImages;
import org.eclipse.ui.PlatformUI;

import com.daimler.addressbook.ui.model.Contact;

/**
 * Editor input = "what is being edited". It wraps the Contact.
 * <p>
 * equals()/hashCode() are important: when the user opens the same contact
 * again, the workbench finds the already open editor (same input) and
 * activates it instead of opening a second one.
 */
public class ContactEditorInput implements IEditorInput {

	private final Contact contact;

	public ContactEditorInput(Contact contact) {
		this.contact = contact;
	}

	public Contact getContact() {
		return contact;
	}

	/** false: the input is not shown in the File > recent files list. */
	@Override
	public boolean exists() {
		return false;
	}

	@Override
	public ImageDescriptor getImageDescriptor() {
		return PlatformUI.getWorkbench().getSharedImages().getImageDescriptor(ISharedImages.IMG_OBJ_ELEMENT);
	}

	@Override
	public String getName() {
		return contact.getName();
	}

	/** null: the editor is not restored after restarting the application. */
	@Override
	public IPersistableElement getPersistable() {
		return null;
	}

	@Override
	public String getToolTipText() {
		String group = contact.getGroup() != null ? contact.getGroup().getName() : "-";
		return "Contact " + contact.getName() + " (" + group + ")";
	}

	@Override
	public <T> T getAdapter(Class<T> adapter) {
		return null;
	}

	@Override
	public boolean equals(Object obj) {
		return obj instanceof ContactEditorInput && ((ContactEditorInput) obj).contact == contact;
	}

	@Override
	public int hashCode() {
		return System.identityHashCode(contact);
	}
}
