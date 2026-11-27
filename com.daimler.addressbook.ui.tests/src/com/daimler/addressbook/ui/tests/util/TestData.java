package com.daimler.addressbook.ui.tests.util;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swtbot.swt.finder.finders.UIThreadRunnable;
import org.eclipse.swtbot.swt.finder.results.Result;
import org.eclipse.ui.IWorkbenchPage;
import org.eclipse.ui.IWorkbenchWindow;
import org.eclipse.ui.PlatformUI;

import com.daimler.addressbook.ui.model.AddressBook;
import com.daimler.addressbook.ui.model.Contact;
import com.daimler.addressbook.ui.model.Group;

/**
 * Test helpers that work directly on the model and the workbench API
 * ("arrange" and "clean up" without clicking through the UI).
 * <p>
 * IMPORTANT: tests run in a NON-UI thread. Everything that touches the model
 * (the views listen to it) or SWT widgets is executed in the UI thread with
 * UIThreadRunnable.syncExec(...).
 * <p>
 * The test fragment can use the model classes although the host plug-in does
 * not export them: a fragment shares the class loader of its host.
 */
public final class TestData {

	/** All contacts created by tests start with this prefix - they are removed after each test. */
	public static final String PREFIX = "Test "; //$NON-NLS-1$

	private TestData() {
	}

	/** Runs code in the UI thread and returns its result. */
	public static <T> T read(Result<T> code) {
		return UIThreadRunnable.syncExec(code);
	}

	/** Runs code in the UI thread. */
	public static void ui(Runnable code) {
		UIThreadRunnable.syncExec(code::run);
	}

	/** Adds a contact to a group via the model (much faster than via the UI). */
	public static Contact addContact(String groupName, String name, String city) {
		return read(() -> {
			Contact contact = new Contact(name, "", "", city); //$NON-NLS-1$ //$NON-NLS-2$
			findGroup(groupName).addContact(contact);
			return contact;
		});
	}

	/** Must be called in the UI thread (or inside read/ui). */
	public static Group findGroup(String groupName) {
		for (Group group : AddressBook.getInstance().getGroups()) {
			if (group.getName().equals(groupName)) {
				return group;
			}
		}
		return null;
	}

	/** Must be called in the UI thread (or inside read/ui). */
	public static Contact findContact(String name) {
		for (Contact contact : AddressBook.getInstance().getAllContacts()) {
			if (contact.getName().equals(name)) {
				return contact;
			}
		}
		return null;
	}

	/** Number of contacts in a group, 0 if the group does not exist. */
	public static int contactCount(String groupName) {
		return read(() -> {
			Group group = findGroup(groupName);
			return group != null ? group.getContacts().size() : 0;
		});
	}

	/** Total number of contacts in the address book. */
	public static int totalContactCount() {
		return read(() -> AddressBook.getInstance().getAllContacts().size());
	}

	/** Removes every contact whose name starts with PREFIX. */
	public static void removeTestContacts() {
		ui(() -> {
			for (Group group : AddressBook.getInstance().getGroups()) {
				List<Contact> toRemove = new ArrayList<>();
				for (Contact contact : group.getContacts()) {
					if (contact.getName().startsWith(PREFIX)) {
						toRemove.add(contact);
					}
				}
				toRemove.forEach(group::removeContact);
			}
		});
	}

	/**
	 * Closes all dialogs that a failed test may have left open and all editors
	 * WITHOUT saving - so the next test starts from a clean state.
	 */
	public static void closeDialogsAndEditors() {
		ui(() -> {
			IWorkbenchWindow window = PlatformUI.getWorkbench().getWorkbenchWindows()[0];
			for (Shell shell : Display.getDefault().getShells()) {
				if (shell != window.getShell() && !shell.isDisposed() && shell.isVisible()) {
					shell.close();
				}
			}
			IWorkbenchPage page = window.getActivePage();
			if (page != null) {
				page.closeAllEditors(false); // false = do not save, do not ask
			}
		});
	}
}
