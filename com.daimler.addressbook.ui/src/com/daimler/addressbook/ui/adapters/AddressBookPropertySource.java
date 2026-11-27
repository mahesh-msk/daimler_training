package com.daimler.addressbook.ui.adapters;

import org.eclipse.ui.views.properties.IPropertyDescriptor;
import org.eclipse.ui.views.properties.IPropertySource;
import org.eclipse.ui.views.properties.PropertyDescriptor;

import com.daimler.addressbook.ui.model.AddressBook;

/** Read-only description of the AddressBook root for the Properties view. */
public class AddressBookPropertySource implements IPropertySource {

	private static final String NAME = "name";
	private static final String GROUPS = "groups";
	private static final String CONTACTS = "contacts";

	private final AddressBook addressBook;

	public AddressBookPropertySource(AddressBook addressBook) {
		this.addressBook = addressBook;
	}

	@Override
	public IPropertyDescriptor[] getPropertyDescriptors() {
		return new IPropertyDescriptor[] {
				new PropertyDescriptor(NAME, "Name"),
				new PropertyDescriptor(GROUPS, "Number of Groups"),
				new PropertyDescriptor(CONTACTS, "Number of Contacts") };
	}

	@Override
	public Object getPropertyValue(Object id) {
		switch ((String) id) {
		case NAME:
			return addressBook.getName();
		case GROUPS:
			return String.valueOf(addressBook.getGroups().size());
		case CONTACTS:
			return String.valueOf(addressBook.getAllContacts().size());
		default:
			return null;
		}
	}

	@Override
	public Object getEditableValue() {
		return addressBook;
	}

	@Override
	public boolean isPropertySet(Object id) {
		return false;
	}

	@Override
	public void resetPropertyValue(Object id) {
	}

	@Override
	public void setPropertyValue(Object id, Object value) {
		// read-only
	}
}
