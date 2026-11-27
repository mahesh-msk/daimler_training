package com.daimler.addressbook.ui.view;

import java.util.Arrays;
import java.util.List;

import org.eclipse.jface.action.Action;
import org.eclipse.jface.action.GroupMarker;
import org.eclipse.jface.action.MenuManager;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.resource.ImageDescriptor;
import org.eclipse.jface.viewers.ArrayContentProvider;
import org.eclipse.jface.viewers.LabelProvider;
import org.eclipse.jface.viewers.TableViewer;
import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Menu;
import org.eclipse.ui.ISharedImages;
import org.eclipse.ui.IWorkbenchActionConstants;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.part.ViewPart;

public class TrainingView extends ViewPart {

	public static final String ID = "com.daimler.addressbook.ui.view.TrainingView";

	private TableViewer viewer;

	public TrainingView() {
	}

	@Override
	public void createPartControl(Composite parent) {
		// 1. Viewer
		viewer = new TableViewer(parent, SWT.MULTI | SWT.H_SCROLL | SWT.V_SCROLL | SWT.FULL_SELECTION);
		viewer.setContentProvider(ArrayContentProvider.getInstance());
		viewer.setLabelProvider(new LabelProvider());
		viewer.setInput(createSampleData());

		// 2. Make the viewer's selection available to commands/handlers
		getSite().setSelectionProvider(viewer);

		// 3. Context (popup) menu - required for popup:<viewId> menuContributions
		createContextMenu();

		// 4. Existing toolbar / view-menu action
		Action action = new Action("Click Me") {
			@Override
			public void run() {
				MessageDialog.openInformation(getSite().getShell(), "Welcome", "RCP Training");
			}
		};
		ISharedImages sharedImages = PlatformUI.getWorkbench().getSharedImages();
		ImageDescriptor imageDescriptor = sharedImages.getImageDescriptor(ISharedImages.IMG_OBJ_ADD);
		action.setImageDescriptor(imageDescriptor);
		getViewSite().getActionBars().getToolBarManager().add(action);
		getViewSite().getActionBars().getMenuManager().add(action);
	}

	private void createContextMenu() {
		MenuManager menuManager = new MenuManager("#PopupMenu", ID);
		// Placeholder where plugin.xml contributions are inserted
		menuManager.add(new GroupMarker(IWorkbenchActionConstants.MB_ADDITIONS));
		Menu menu = menuManager.createContextMenu(viewer.getControl());
		viewer.getControl().setMenu(menu);
		// Registering with the view ID makes "popup:com.daimler.addressbook.ui.view.TrainingView" work
		getSite().registerContextMenu(ID, menuManager, viewer);
	}

	private List<String> createSampleData() {
		return Arrays.asList("Alice", "Bob", "Charlie", "Diana", "Eve");
	}

	@Override
	public void setFocus() {
		viewer.getControl().setFocus();
	}
}
