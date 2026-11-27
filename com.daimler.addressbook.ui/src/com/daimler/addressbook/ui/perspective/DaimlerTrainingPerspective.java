package com.daimler.addressbook.ui.perspective;

import org.eclipse.ui.IFolderLayout;
import org.eclipse.ui.IPageLayout;
import org.eclipse.ui.IPerspectiveFactory;
import org.eclipse.ui.PlatformUI;

public class DaimlerTrainingPerspective implements IPerspectiveFactory {

	@Override
	public void createInitialLayout(IPageLayout layout) {
		String editorArea = layout.getEditorArea();
		layout.setEditorAreaVisible(true);
		IFolderLayout createFolder = layout.createFolder("left", IPageLayout.LEFT, 0.5F, editorArea);
		createFolder.addView("com.daimler.addressbook.ui.view.AddressBookTreeView");
		createFolder.addView("com.daimler.addressbook.ui.view.TrainingView");
		// Contacts table below the tree (relative to the "left" folder)
		layout.addView("com.daimler.addressbook.ui.view.ContactTableView", IPageLayout.BOTTOM, 0.5F, "left");
		// Location (map) view below the editor area, where the contacts table used to be,
		// with the standard Properties view as a second tab (shows adapter factory example)
		IFolderLayout bottomRight = layout.createFolder("bottomRight", IPageLayout.BOTTOM, 0.3F, editorArea);
		bottomRight.addView("com.daimler.addressbook.ui.view.LocationView");
		bottomRight.addView(IPageLayout.ID_PROP_SHEET);
		// Progress view (jobs example) as third tab - shows running background jobs.
		// It comes from org.eclipse.ui.ide, which a pure RCP product does not contain:
		// add it only if it is installed.
		if (isProgressViewAvailable()) {
			bottomRight.addView(IPageLayout.ID_PROGRESS_VIEW);
		}
		layout.addPerspectiveShortcut("com.daimler.addressbook.ui.perspective.DaimlerTrainingPerspective");
		layout.addShowViewShortcut("com.daimler.addressbook.ui.view.TrainingView");
		layout.addShowViewShortcut("com.daimler.addressbook.ui.view.AddressBookTreeView");
		layout.addShowViewShortcut("com.daimler.addressbook.ui.view.ContactTableView");
		layout.addShowViewShortcut("com.daimler.addressbook.ui.view.LocationView");
		layout.addShowViewShortcut(IPageLayout.ID_PROP_SHEET);
		if (isProgressViewAvailable()) {
			layout.addShowViewShortcut(IPageLayout.ID_PROGRESS_VIEW);
		}
	}

	private static boolean isProgressViewAvailable() {
		return PlatformUI.getWorkbench().getViewRegistry().find(IPageLayout.ID_PROGRESS_VIEW) != null;
	}

}
