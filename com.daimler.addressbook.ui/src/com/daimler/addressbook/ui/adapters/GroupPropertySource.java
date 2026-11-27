package com.daimler.addressbook.ui.adapters;

import java.util.stream.Collectors;

import org.eclipse.ui.views.properties.IPropertyDescriptor;
import org.eclipse.ui.views.properties.IPropertySource;
import org.eclipse.ui.views.properties.PropertyDescriptor;

import com.daimler.addressbook.ui.model.Contact;
import com.daimler.addressbook.ui.model.Group;

/** Read-only description of a Group for the Properties view. */
public class GroupPropertySource implements IPropertySource {

	private static final String NAME = "name";
	private static final String COUNT = "count";
	private static final String MEMBERS = "members";

	private final Group group;

	public GroupPropertySource(Group group) {
		this.group = group;
	}

	@Override
	public IPropertyDescriptor[] getPropertyDescriptors() {
		return new IPropertyDescriptor[] {
				new PropertyDescriptor(NAME, "Group Name"),
				new PropertyDescriptor(COUNT, "Number of Contacts"),
				new PropertyDescriptor(MEMBERS, "Members") };
	}

	@Override
	public Object getPropertyValue(Object id) {
		switch ((String) id) {
		case NAME:
			return group.getName();
		case COUNT:
			return String.valueOf(group.getContacts().size());
		case MEMBERS:
			return group.getContacts().stream().map(Contact::getName).collect(Collectors.joining(", "));
		default:
			return null;
		}
	}

	@Override
	public Object getEditableValue() {
		return group;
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
