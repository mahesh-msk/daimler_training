package com.daimler.addressbook.ui.adapters;

import org.eclipse.core.runtime.IAdapterFactory;
import org.eclipse.ui.model.IWorkbenchAdapter;
import org.eclipse.ui.model.WorkbenchAdapter;
import org.eclipse.ui.views.properties.IPropertySource;

import com.daimler.addressbook.ui.model.AddressBook;
import com.daimler.addressbook.ui.model.Contact;
import com.daimler.addressbook.ui.model.Group;

/**
 * Adapter factory: turns plain model objects (AddressBook, Group, Contact) into
 * an {@link IPropertySource} so the standard Eclipse Properties view can show them.
 * <p>
 * The model classes know nothing about the Properties view. When the Properties
 * view gets a selection it calls
 * {@code Adapters.adapt(object, IPropertySource.class)}; the platform's adapter
 * manager finds this factory (registered in plugin.xml with the
 * org.eclipse.core.runtime.adapters extension point) and calls
 * {@link #getAdapter(Object, Class)}.
 */
public class AddressBookAdapterFactory implements IAdapterFactory {

	/** The adapter types this factory can create (must match plugin.xml). */
	private static final Class<?>[] ADAPTER_TYPES = { IPropertySource.class, IWorkbenchAdapter.class };

	/**
	 * IWorkbenchAdapter gives Eclipse a label for our objects, e.g. the title
	 * "Properties for Arul" of the Properties dialog (property pages).
	 */
	private static final IWorkbenchAdapter WORKBENCH_ADAPTER = new WorkbenchAdapter() {
		@Override
		public String getLabel(Object object) {
			return object.toString(); // Contact/Group/AddressBook return their name
		}
	};

	@Override
	public <T> T getAdapter(Object adaptableObject, Class<T> adapterType) {
		if (adapterType == IWorkbenchAdapter.class) {
			return adapterType.cast(WORKBENCH_ADAPTER);
		}
		if (adapterType != IPropertySource.class) {
			return null;
		}
		if (adaptableObject instanceof Contact) {
			return adapterType.cast(new ContactPropertySource((Contact) adaptableObject));
		}
		if (adaptableObject instanceof Group) {
			return adapterType.cast(new GroupPropertySource((Group) adaptableObject));
		}
		if (adaptableObject instanceof AddressBook) {
			return adapterType.cast(new AddressBookPropertySource((AddressBook) adaptableObject));
		}
		return null;
	}

	@Override
	public Class<?>[] getAdapterList() {
		return ADAPTER_TYPES;
	}
}
