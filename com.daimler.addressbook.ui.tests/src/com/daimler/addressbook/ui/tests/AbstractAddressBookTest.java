package com.daimler.addressbook.ui.tests;

import org.eclipse.swtbot.eclipse.finder.SWTWorkbenchBot;
import org.eclipse.swtbot.eclipse.finder.widgets.SWTBotView;
import org.eclipse.swtbot.swt.finder.junit.SWTBotJunit4ClassRunner;
import org.eclipse.swtbot.swt.finder.utils.SWTBotPreferences;
import org.eclipse.swtbot.swt.finder.widgets.SWTBotTable;
import org.eclipse.swtbot.swt.finder.widgets.SWTBotTree;
import org.eclipse.swtbot.swt.finder.widgets.SWTBotTreeItem;
import org.junit.After;
import org.junit.BeforeClass;
import org.junit.runner.RunWith;

import com.daimler.addressbook.ui.tests.util.TestData;

/**
 * Base class of all AddressBook UI tests.
 * <ul>
 * <li>SWTBotJunit4ClassRunner: like the normal JUnit 4 runner, plus a
 * screenshot of the screen when a test fails (folder "screenshots").</li>
 * <li>One SWTWorkbenchBot for all tests: the "robot" that finds widgets and
 * clicks, types and selects like a user.</li>
 * <li>After every test: close left-over dialogs and editors, remove test
 * contacts - every test starts from the same state.</li>
 * </ul>
 */
@RunWith(SWTBotJunit4ClassRunner.class)
public abstract class AbstractAddressBookTest {

	protected static final String PERSPECTIVE_ID = "com.daimler.addressbook.ui.perspective.DaimlerTrainingPerspective"; //$NON-NLS-1$
	protected static final String TREE_VIEW = "AddressBook Tree"; //$NON-NLS-1$
	protected static final String CONTACTS_VIEW = "Contacts"; //$NON-NLS-1$
	protected static final String ROOT = "AddressBook"; //$NON-NLS-1$

	protected static SWTWorkbenchBot bot;

	@BeforeClass
	public static void setUpBot() {
		bot = new SWTWorkbenchBot();
		// How long bot.xyz(...) searches for a widget and waitUntil(...) waits (default 5 s)
		SWTBotPreferences.TIMEOUT = 10_000;
		// Show the AddressBook perspective (already active when the training product is started)
		bot.perspectiveById(PERSPECTIVE_ID).activate();
	}

	@After
	public void cleanUp() {
		TestData.closeDialogsAndEditors();
		TestData.removeTestContacts();
	}

	// ---------------------------------------------------------------- helpers

	/** The tree of the "AddressBook Tree" view. */
	protected SWTBotTree addressBookTree() {
		SWTBotView view = bot.viewByTitle(TREE_VIEW);
		view.show();
		return view.bot().tree();
	}

	/** The table of the "Contacts" view. */
	protected SWTBotTable contactsTable() {
		SWTBotView view = bot.viewByTitle(CONTACTS_VIEW);
		view.show();
		return view.bot().table();
	}

	/** Expands AddressBook > group and returns the group node. */
	protected SWTBotTreeItem groupNode(String groupName) {
		return addressBookTree().getTreeItem(ROOT).expand().getNode(groupName).expand();
	}

	/** Selects a group in the tree - the Contacts table then shows its contacts. */
	protected void selectGroup(String groupName) {
		groupNode(groupName).select();
	}
}
