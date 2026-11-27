package com.daimler.addressbook.ui.adapters;

import org.eclipse.ui.views.properties.IPropertyDescriptor;
import org.eclipse.ui.views.properties.IPropertySource;
import org.eclipse.ui.views.properties.PropertyDescriptor;
import org.eclipse.ui.views.properties.TextPropertyDescriptor;

import com.daimler.addressbook.ui.model.Contact;

/**
 * Describes a Contact for the Properties view.
 * PropertyDescriptor = read-only, TextPropertyDescriptor = editable text cell.
 */
public class ContactPropertySource implements IPropertySource {

	private static final String NAME = "name";
	private static final String GROUP = "group";
	private static final String PHONE = "phone";
	private static final String EMAIL = "email";
	private static final String CITY = "city";

	private static final String CATEGORY_GENERAL = "General";
	private static final String CATEGORY_CONTACT = "Contact Info";

	private final Contact contact;

	public ContactPropertySource(Contact contact) {
		this.contact = contact;
	}

	@Override
	public IPropertyDescriptor[] getPropertyDescriptors() {
		return new IPropertyDescriptor[] {
				descriptor(new PropertyDescriptor(NAME, "Name"), CATEGORY_GENERAL),
				descriptor(new PropertyDescriptor(GROUP, "Group"), CATEGORY_GENERAL),
				descriptor(new TextPropertyDescriptor(PHONE, "Phone"), CATEGORY_CONTACT),
				descriptor(new TextPropertyDescriptor(EMAIL, "Email"), CATEGORY_CONTACT),
				descriptor(new TextPropertyDescriptor(CITY, "City"), CATEGORY_CONTACT) };
	}

	private static PropertyDescriptor descriptor(PropertyDescriptor descriptor, String category) {
		descriptor.setCategory(category);
		return descriptor;
	}

	@Override
	public Object getPropertyValue(Object id) {
		switch ((String) id) {
		case NAME:
			return contact.getName();
		case GROUP:
			return contact.getGroup() != null ? contact.getGroup().getName() : "";
		case PHONE:
			return nonNull(contact.getPhone());
		case EMAIL:
			return nonNull(contact.getEmail());
		case CITY:
			return nonNull(contact.getCity());
		default:
			return null;
		}
	}

	/** Called when the user edits a TextPropertyDescriptor cell in the Properties view. */
	@Override
	public void setPropertyValue(Object id, Object value) {
		String text = value != null ? value.toString().trim() : "";
		switch ((String) id) {
		case PHONE:
			contact.setPhone(text);
			break;
		case EMAIL:
			contact.setEmail(text);
			break;
		case CITY:
			contact.setCity(text);
			break;
		default:
			break;
		}
	}

	private static String nonNull(String value) {
		return value != null ? value : "";
	}

	@Override
	public Object getEditableValue() {
		return contact;
	}

	@Override
	public boolean isPropertySet(Object id) {
		return false;
	}

	@Override
	public void resetPropertyValue(Object id) {
		// "Restore default value" not supported
	}
}
