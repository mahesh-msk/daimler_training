package com.daimler.training.product;

import org.eclipse.core.runtime.IProduct;
import org.eclipse.core.runtime.Platform;
import org.eclipse.swt.graphics.Point;
import org.eclipse.ui.application.ActionBarAdvisor;
import org.eclipse.ui.application.IActionBarConfigurer;
import org.eclipse.ui.application.IWorkbenchWindowConfigurer;
import org.eclipse.ui.application.WorkbenchWindowAdvisor;

/**
 * Configures one workbench window: size, title, tool bar, status line,
 * progress indicator.
 */
public class ApplicationWorkbenchWindowAdvisor extends WorkbenchWindowAdvisor {

	public ApplicationWorkbenchWindowAdvisor(IWorkbenchWindowConfigurer configurer) {
		super(configurer);
	}

	@Override
	public ActionBarAdvisor createActionBarAdvisor(IActionBarConfigurer configurer) {
		return new ApplicationActionBarAdvisor(configurer);
	}

	/** Called before the window is created - set the window properties here. */
	@Override
	public void preWindowOpen() {
		IWorkbenchWindowConfigurer configurer = getWindowConfigurer();
		configurer.setInitialSize(new Point(1280, 860)); // only used on the very first start
		configurer.setShowCoolBar(true);                 // main tool bar
		configurer.setShowStatusLine(true);              // status line at the bottom
		configurer.setShowProgressIndicator(true);       // progress of jobs in the status line
		configurer.setShowPerspectiveBar(true);          // perspective switcher

		// Window title = product name (product property "name" in plugin.xml)
		IProduct product = Platform.getProduct();
		configurer.setTitle(product != null ? product.getName() : "Daimler RCP Training"); //$NON-NLS-1$
	}

	/** Called after the window has been opened. */
	@Override
	public void postWindowOpen() {
		getWindowConfigurer().getActionBarConfigurer().getStatusLineManager()
				.setMessage("Welcome to the Daimler RCP Training product"); //$NON-NLS-1$
	}
}
