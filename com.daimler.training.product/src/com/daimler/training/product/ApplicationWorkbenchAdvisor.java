package com.daimler.training.product;

import org.eclipse.ui.application.IWorkbenchConfigurer;
import org.eclipse.ui.application.IWorkbenchWindowConfigurer;
import org.eclipse.ui.application.WorkbenchAdvisor;
import org.eclipse.ui.application.WorkbenchWindowAdvisor;

/**
 * Configures the whole workbench: which perspective is shown first and
 * whether the window layout is saved between sessions.
 */
public class ApplicationWorkbenchAdvisor extends WorkbenchAdvisor {

	/** The AddressBook perspective from plug-in com.daimler.addressbook.ui. */
	private static final String PERSPECTIVE_ID = "com.daimler.addressbook.ui.perspective.DaimlerTrainingPerspective"; //$NON-NLS-1$

	@Override
	public void initialize(IWorkbenchConfigurer configurer) {
		super.initialize(configurer);
		// Remember window size, open views and perspective layout on exit
		configurer.setSaveAndRestore(true);
	}

	@Override
	public WorkbenchWindowAdvisor createWorkbenchWindowAdvisor(IWorkbenchWindowConfigurer configurer) {
		return new ApplicationWorkbenchWindowAdvisor(configurer);
	}

	@Override
	public String getInitialWindowPerspectiveId() {
		return PERSPECTIVE_ID;
	}
}
