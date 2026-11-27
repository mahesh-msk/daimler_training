package com.daimler.addressbook.ui.view;

import java.util.Collections;
import java.util.List;
import java.util.function.Function;

import org.eclipse.jface.action.Action;
import org.eclipse.jface.action.GroupMarker;
import org.eclipse.jface.action.IMenuManager;
import org.eclipse.jface.action.MenuManager;
import org.eclipse.jface.action.Separator;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.viewers.ArrayContentProvider;
import org.eclipse.jface.viewers.ColumnLabelProvider;
import org.eclipse.jface.viewers.ISelection;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.jface.viewers.TableViewer;
import org.eclipse.jface.viewers.TableViewerColumn;
import org.eclipse.jface.window.Window;
import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Menu;
import org.eclipse.swt.widgets.Table;
import org.eclipse.ui.ISelectionListener;
import org.eclipse.ui.ISharedImages;
import org.eclipse.ui.IWorkbenchActionConstants;
import org.eclipse.ui.IWorkbenchPart;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.part.ViewPart;

import org.eclipse.jface.preference.IPreferenceStore;
import org.eclipse.jface.util.IPropertyChangeListener;

import com.daimler.addressbook.ui.Activator;
import com.daimler.addressbook.ui.dialogs.ContactDialog;
import com.daimler.addressbook.ui.preferences.PreferenceConstants;
import com.daimler.addressbook.ui.editors.ContactEditor;
import com.daimler.addressbook.ui.model.AddressBook;
import com.daimler.addressbook.ui.model.Contact;
import com.daimler.addressbook.ui.model.Group;

/**
 * Shows contact details in a table. Listens to the selection of
 * AddressBookTreeView:
 * <ul>
 * <li>root (AddressBook) selected -> all contacts</li>
 * <li>Group selected -> contacts of that group</li>
 * <li>Contact selected -> only that contact</li>
 * </ul>
 * Right-click menu:
 * <ul>
 * <li>programmatic context menu actions: Add Contact / Remove Contact</li>
 * <li>declarative popup contributions from plugin.xml (inserted at "additions")</li>
 * </ul>
 */
public class ContactTableView extends ViewPart {

	public static final String ID = "com.daimler.addressbook.ui.view.ContactTableView";

	private TableViewer viewer;
	private Action addAction;
	private Action removeAction;

	/** What is currently selected in the tree (decides what the table shows). */
	private Object treeSelection = AddressBook.getInstance();

	/** Called by the workbench whenever the selection in the tree view changes. */
	private final ISelectionListener treeSelectionListener = new ISelectionListener() {
		@Override
		public void selectionChanged(IWorkbenchPart part, ISelection selection) {
			if (selection instanceof IStructuredSelection) {
				treeSelection = ((IStructuredSelection) selection).getFirstElement();
				refreshTable();
			}
		}
	};

	/** Called by the model when contacts are added or removed. */
	private final Runnable modelListener = this::refreshTable;

	/** Called when a preference changes (e.g. Apply on the AddressBook preference page). */
	private final IPropertyChangeListener preferenceListener = event -> {
		if (PreferenceConstants.SHOW_GRID_LINES.equals(event.getProperty())
				&& viewer != null && !viewer.getControl().isDisposed()) {
			viewer.getTable().setLinesVisible(
					Activator.getDefault().getPreferenceStore().getBoolean(PreferenceConstants.SHOW_GRID_LINES));
		}
	};

	@Override
	public void createPartControl(Composite parent) {
		viewer = new TableViewer(parent, SWT.MULTI | SWT.H_SCROLL | SWT.V_SCROLL | SWT.FULL_SELECTION | SWT.BORDER);
		Table table = viewer.getTable();
		table.setHeaderVisible(true);
		// Stable id for UI tests: SWTBot finds the table with bot.tableWithId("addressbook.contacts")
		table.setData("org.eclipse.swtbot.widget.key", "addressbook.contacts"); //$NON-NLS-1$ //$NON-NLS-2$
		// Preference "Show grid lines": initial value + live update on Apply/OK
		IPreferenceStore store = Activator.getDefault().getPreferenceStore();
		table.setLinesVisible(store.getBoolean(PreferenceConstants.SHOW_GRID_LINES));
		store.addPropertyChangeListener(preferenceListener);

		createColumn("Name", 120, Contact::getName);
		createColumn("Group", 100, c -> c.getGroup() != null ? c.getGroup().getName() : "");
		createColumn("Phone", 130, Contact::getPhone);
		createColumn("Email", 180, Contact::getEmail);
		createColumn("City", 100, Contact::getCity);

		viewer.setContentProvider(ArrayContentProvider.getInstance());
		refreshTable();

		getSite().setSelectionProvider(viewer);

		// Double-click opens the contact in the Contact Editor
		viewer.addDoubleClickListener(event -> {
			Object first = viewer.getStructuredSelection().getFirstElement();
			if (first instanceof Contact) {
				ContactEditor.open(getSite().getPage(), (Contact) first);
			}
		});

		createActions();
		createContextMenu();

		// Listen only to selections coming from the tree view
		getSite().getPage().addSelectionListener(AddressBookTreeView.ID, treeSelectionListener);
		AddressBook.getInstance().addChangeListener(modelListener);
	}

	private void createColumn(String title, int width, Function<Contact, String> valueFn) {
		TableViewerColumn column = new TableViewerColumn(viewer, SWT.NONE);
		column.getColumn().setText(title);
		column.getColumn().setWidth(width);
		column.getColumn().setResizable(true);
		column.setLabelProvider(new ColumnLabelProvider() {
			@Override
			public String getText(Object element) {
				return valueFn.apply((Contact) element);
			}
		});
	}

	// ---------------------------------------------------------------------
	// Context menu (programmatic actions + plugin.xml contributions)
	// ---------------------------------------------------------------------

	private void createActions() {
		ISharedImages images = PlatformUI.getWorkbench().getSharedImages();

		addAction = new Action("Add Contact...") {
			@Override
			public void run() {
				addContact();
			}
		};
		addAction.setImageDescriptor(images.getImageDescriptor(ISharedImages.IMG_OBJ_ADD));

		removeAction = new Action("Remove Contact") {
			@Override
			public void run() {
				removeSelectedContacts();
			}
		};
		removeAction.setImageDescriptor(images.getImageDescriptor(ISharedImages.IMG_TOOL_DELETE));
	}

	private void createContextMenu() {
		MenuManager menuManager = new MenuManager("#PopupMenu", ID);
		// Rebuild the menu each time it opens so enablement matches the current selection
		menuManager.setRemoveAllWhenShown(true);
		menuManager.addMenuListener(this::fillContextMenu);

		Menu menu = menuManager.createContextMenu(viewer.getControl());
		viewer.getControl().setMenu(menu);
		// Makes popup:com.daimler.addressbook.ui.view.ContactTableView contributions appear
		getSite().registerContextMenu(ID, menuManager, viewer);
	}

	private void fillContextMenu(IMenuManager manager) {
		// 1. Programmatic context menu items
		manager.add(addAction);
		removeAction.setEnabled(!viewer.getStructuredSelection().isEmpty());
		manager.add(removeAction);
		manager.add(new Separator());
		// 2. Slot for declarative popup contributions from plugin.xml.
		// Must be re-added every time because setRemoveAllWhenShown(true) clears the menu.
		manager.add(new GroupMarker(IWorkbenchActionConstants.MB_ADDITIONS));
	}

	private void addContact() {
		AddressBook book = AddressBook.getInstance();
		ContactDialog dialog = new ContactDialog(getSite().getShell(), book.getGroups(), getCurrentGroup());
		if (dialog.open() == Window.OK) {
			Contact contact = dialog.getContact();
			dialog.getSelectedGroup().addContact(contact); // model fires change -> table & tree refresh
			viewer.setSelection(new StructuredSelection(contact), true);
		}
	}

	private void removeSelectedContacts() {
		IStructuredSelection selection = viewer.getStructuredSelection();
		if (selection.isEmpty()) {
			return;
		}
		// Preference "Confirm before removing contacts"
		boolean confirm = Activator.getDefault().getPreferenceStore().getBoolean(PreferenceConstants.CONFIRM_REMOVE);
		if (confirm && !MessageDialog.openConfirm(getSite().getShell(), "Remove Contact",
				"Remove " + selection.size() + " selected contact(s)?")) {
			return;
		}
		for (Object element : selection.toList()) {
			Contact contact = (Contact) element;
			if (contact.getGroup() != null) {
				contact.getGroup().removeContact(contact); // model fires change -> refresh
			}
		}
	}

	/** Group to preselect in the Add dialog, based on the tree selection. */
	private Group getCurrentGroup() {
		if (treeSelection instanceof Group) {
			return (Group) treeSelection;
		}
		if (treeSelection instanceof Contact) {
			return ((Contact) treeSelection).getGroup();
		}
		return null;
	}

	// ---------------------------------------------------------------------

	private void refreshTable() {
		if (viewer == null || viewer.getControl().isDisposed()) {
			return;
		}
		List<Contact> contacts = getContactsFor(treeSelection);
		if (contacts.equals(viewer.getInput())) {
			// Same rows, only values changed (e.g. edited in the Properties view):
			// refresh() updates the labels and keeps the selection without firing events
			viewer.refresh();
		} else {
			viewer.setInput(contacts);
		}
	}

	private List<Contact> getContactsFor(Object selected) {
		if (selected instanceof AddressBook) {
			return ((AddressBook) selected).getAllContacts();
		}
		if (selected instanceof Group) {
			return ((Group) selected).getContacts();
		}
		if (selected instanceof Contact && ((Contact) selected).getGroup() != null) {
			return Collections.singletonList((Contact) selected);
		}
		return Collections.emptyList();
	}

	@Override
	public void dispose() {
		// Always remove listeners registered with the workbench page / model
		getSite().getPage().removeSelectionListener(AddressBookTreeView.ID, treeSelectionListener);
		AddressBook.getInstance().removeChangeListener(modelListener);
		Activator.getDefault().getPreferenceStore().removePropertyChangeListener(preferenceListener);
		super.dispose();
	}

	@Override
	public void setFocus() {
		viewer.getControl().setFocus();
	}
}
