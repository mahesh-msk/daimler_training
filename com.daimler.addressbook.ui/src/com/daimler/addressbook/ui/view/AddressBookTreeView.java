package com.daimler.addressbook.ui.view;

import org.eclipse.jface.action.Action;
import org.eclipse.jface.action.GroupMarker;
import org.eclipse.jface.action.MenuManager;
import org.eclipse.jface.action.Separator;
import org.eclipse.jface.viewers.ITreeContentProvider;
import org.eclipse.jface.viewers.LabelProvider;
import org.eclipse.jface.viewers.TreeViewer;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Menu;
import org.eclipse.ui.ISharedImages;
import org.eclipse.ui.IWorkbenchActionConstants;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.part.ViewPart;

import com.daimler.addressbook.ui.editors.ContactEditor;
import com.daimler.addressbook.ui.model.AddressBook;
import com.daimler.addressbook.ui.model.Contact;
import com.daimler.addressbook.ui.model.Group;

/**
 * Shows the address book as a tree: AddressBook -> Groups -> Contacts.
 * Its selection is published to the workbench so ContactTableView can react.
 */
public class AddressBookTreeView extends ViewPart {

	public static final String ID = "com.daimler.addressbook.ui.view.AddressBookTreeView";

	private TreeViewer viewer;

	@Override
	public void createPartControl(Composite parent) {
		viewer = new TreeViewer(parent, SWT.SINGLE | SWT.H_SCROLL | SWT.V_SCROLL);
		viewer.setContentProvider(new AddressBookContentProvider());
		viewer.setLabelProvider(new AddressBookLabelProvider());
		// Stable id for UI tests: SWTBot finds the tree with bot.treeWithId("addressbook.tree")
		viewer.getTree().setData("org.eclipse.swtbot.widget.key", "addressbook.tree"); //$NON-NLS-1$ //$NON-NLS-2$
		// IMPORTANT: the input must NOT be one of the tree's nodes. JFace calls
		// getElements(input) for any node equal to the input, so using the
		// AddressBook itself as input would give it itself as child forever
		// (endless tree -> StackOverflowError -> workbench closes).
		// So we wrap the root node in an array that is only used as input.
		viewer.setInput(new Object[] { AddressBook.getInstance() });
		viewer.expandAll();

		// Publish the tree selection to the workbench selection service
		getSite().setSelectionProvider(viewer);

		// Double-click: contact -> open editor, group/root -> expand/collapse
		viewer.addDoubleClickListener(event -> {
			Object first = viewer.getStructuredSelection().getFirstElement();
			if (first instanceof Contact) {
				ContactEditor.open(getSite().getPage(), (Contact) first);
			} else if (first != null) {
				viewer.setExpandedState(first, !viewer.getExpandedState(first));
			}
		});

		createContextMenu();

		// Refresh the tree when contacts are added/removed (e.g. from the table)
		AddressBook.getInstance().addChangeListener(modelListener);
	}

	private final Runnable modelListener = () -> {
		if (viewer != null && !viewer.getControl().isDisposed()) {
			viewer.refresh();
		}
	};

	private void createContextMenu() {
		Action expandAll = new Action("Expand All") {
			@Override
			public void run() {
				viewer.expandAll();
			}
		};
		Action collapseAll = new Action("Collapse All") {
			@Override
			public void run() {
				viewer.collapseAll();
			}
		};

		MenuManager menuManager = new MenuManager("#PopupMenu", ID);
		menuManager.setRemoveAllWhenShown(true);
		menuManager.addMenuListener(manager -> {
			// 1. Programmatic context menu items
			manager.add(expandAll);
			manager.add(collapseAll);
			manager.add(new Separator());
			// 2. Slot for plugin.xml popup contributions (popup:...AddressBookTreeView)
			manager.add(new GroupMarker(IWorkbenchActionConstants.MB_ADDITIONS));
		});
		Menu menu = menuManager.createContextMenu(viewer.getControl());
		viewer.getControl().setMenu(menu);
		getSite().registerContextMenu(ID, menuManager, viewer);
	}

	@Override
	public void dispose() {
		AddressBook.getInstance().removeChangeListener(modelListener);
		super.dispose();
	}

	@Override
	public void setFocus() {
		viewer.getControl().setFocus();
	}

	/** Tells the TreeViewer which objects are roots, children and parents. */
	private static class AddressBookContentProvider implements ITreeContentProvider {

		@Override
		public Object[] getElements(Object input) {
			// Input is the wrapper array; its content (the AddressBook) is the root node
			if (input instanceof Object[]) {
				return (Object[]) input;
			}
			return new Object[0];
		}

		@Override
		public Object[] getChildren(Object parent) {
			if (parent instanceof AddressBook) {
				return ((AddressBook) parent).getGroups().toArray();
			}
			if (parent instanceof Group) {
				return ((Group) parent).getContacts().toArray();
			}
			return new Object[0];
		}

		@Override
		public Object getParent(Object element) {
			if (element instanceof Group) {
				return ((Group) element).getAddressBook();
			}
			if (element instanceof Contact) {
				return ((Contact) element).getGroup();
			}
			return null;
		}

		@Override
		public boolean hasChildren(Object element) {
			return getChildren(element).length > 0;
		}
	}

	/** Text and icon for each tree node. */
	private static class AddressBookLabelProvider extends LabelProvider {

		@Override
		public String getText(Object element) {
			if (element instanceof AddressBook) {
				return ((AddressBook) element).getName();
			}
			if (element instanceof Group) {
				return ((Group) element).getName();
			}
			if (element instanceof Contact) {
				return ((Contact) element).getName();
			}
			return super.getText(element);
		}

		@Override
		public Image getImage(Object element) {
			ISharedImages images = PlatformUI.getWorkbench().getSharedImages();
			if (element instanceof AddressBook || element instanceof Group) {
				return images.getImage(ISharedImages.IMG_OBJ_FOLDER);
			}
			return images.getImage(ISharedImages.IMG_OBJ_ELEMENT);
		}
	}
}
