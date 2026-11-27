package com.daimler.training.product;

import org.eclipse.jface.action.GroupMarker;
import org.eclipse.jface.action.ICoolBarManager;
import org.eclipse.jface.action.IMenuManager;
import org.eclipse.jface.action.IToolBarManager;
import org.eclipse.jface.action.MenuManager;
import org.eclipse.jface.action.Separator;
import org.eclipse.jface.action.ToolBarContributionItem;
import org.eclipse.jface.action.ToolBarManager;
import org.eclipse.swt.SWT;
import org.eclipse.ui.IWorkbenchActionConstants;
import org.eclipse.ui.IWorkbenchWindow;
import org.eclipse.ui.actions.ActionFactory;
import org.eclipse.ui.actions.ActionFactory.IWorkbenchAction;
import org.eclipse.ui.actions.ContributionItemFactory;
import org.eclipse.ui.application.ActionBarAdvisor;
import org.eclipse.ui.application.IActionBarConfigurer;

/**
 * Creates the main menu and tool bar of the product.
 * <p>
 * An RCP application starts with an EMPTY menu bar - unlike the Eclipse IDE.
 * Standard actions such as Exit, Save, Preferences or About come from
 * ActionFactory. The menu ids ("file", "window", "help") and the
 * "additions" groups allow other plug-ins (e.g. com.daimler.addressbook.ui with
 * its "Daimler" menu "before=file") to contribute to the menus.
 */
public class ApplicationActionBarAdvisor extends ActionBarAdvisor {

	private IWorkbenchAction newAction;
	private IWorkbenchAction saveAction;
	private IWorkbenchAction saveAllAction;
	private IWorkbenchAction exitAction;
	private IWorkbenchAction resetPerspectiveAction;
	private IWorkbenchAction preferencesAction;
	private IWorkbenchAction aboutAction;

	public ApplicationActionBarAdvisor(IActionBarConfigurer configurer) {
		super(configurer);
	}

	/** Create the actions. register(...) also activates their key bindings (Ctrl+S, ...). */
	@Override
	protected void makeActions(IWorkbenchWindow window) {
		newAction = ActionFactory.NEW.create(window);            // File > New... (newWizards)
		register(newAction);
		saveAction = ActionFactory.SAVE.create(window);          // Ctrl+S (Contact Editor)
		register(saveAction);
		saveAllAction = ActionFactory.SAVE_ALL.create(window);
		register(saveAllAction);
		exitAction = ActionFactory.QUIT.create(window);
		register(exitAction);
		resetPerspectiveAction = ActionFactory.RESET_PERSPECTIVE.create(window);
		register(resetPerspectiveAction);
		preferencesAction = ActionFactory.PREFERENCES.create(window);
		register(preferencesAction);
		aboutAction = ActionFactory.ABOUT.create(window);        // shows aboutText / aboutImage
		register(aboutAction);
	}

	@Override
	protected void fillMenuBar(IMenuManager menuBar) {
		MenuManager fileMenu = new MenuManager("&File", IWorkbenchActionConstants.M_FILE); //$NON-NLS-1$
		fileMenu.add(newAction);
		fileMenu.add(new Separator());
		fileMenu.add(saveAction);
		fileMenu.add(saveAllAction);
		fileMenu.add(new GroupMarker(IWorkbenchActionConstants.MB_ADDITIONS));
		fileMenu.add(new Separator());
		fileMenu.add(exitAction);

		MenuManager windowMenu = new MenuManager("&Window", IWorkbenchActionConstants.M_WINDOW); //$NON-NLS-1$
		MenuManager showViewMenu = new MenuManager("Show &View"); //$NON-NLS-1$
		showViewMenu.add(ContributionItemFactory.VIEWS_SHORTLIST.create(getActionBarConfigurer().getWindowConfigurer().getWindow()));
		windowMenu.add(showViewMenu);
		windowMenu.add(resetPerspectiveAction);
		windowMenu.add(new GroupMarker(IWorkbenchActionConstants.MB_ADDITIONS));
		windowMenu.add(new Separator());
		windowMenu.add(preferencesAction);

		MenuManager helpMenu = new MenuManager("&Help", IWorkbenchActionConstants.M_HELP); //$NON-NLS-1$
		helpMenu.add(new GroupMarker(IWorkbenchActionConstants.MB_ADDITIONS));
		helpMenu.add(new Separator());
		helpMenu.add(aboutAction);

		menuBar.add(fileMenu);
		// other plug-ins can add whole menus here (between File/Window)
		menuBar.add(new GroupMarker(IWorkbenchActionConstants.MB_ADDITIONS));
		menuBar.add(windowMenu);
		menuBar.add(helpMenu);
	}

	@Override
	protected void fillCoolBar(ICoolBarManager coolBar) {
		IToolBarManager toolbar = new ToolBarManager(SWT.FLAT | SWT.RIGHT);
		toolbar.add(newAction);
		toolbar.add(saveAction);
		coolBar.add(new ToolBarContributionItem(toolbar, "main")); //$NON-NLS-1$
	}
}
