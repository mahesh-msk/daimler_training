package com.daimler.addressbook.ui.tests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.List;

import org.eclipse.swtbot.eclipse.finder.widgets.SWTBotView;
import org.eclipse.swtbot.swt.finder.widgets.SWTBotMenu;
import org.eclipse.swtbot.swt.finder.widgets.SWTBotTree;
import org.eclipse.swtbot.swt.finder.widgets.SWTBotTreeItem;
import org.junit.Test;

/**
 * TOPIC 1 - First steps (basic).
 * <p>
 * Find workbench parts and widgets and check what the user sees:
 * menus, views, tree nodes. No clicking yet.
 */
public class Topic1_FirstStepsTest extends AbstractAddressBookTest {

	/** 1.1 A menu in the main menu bar - found by its text, like the user sees it. */
	@Test
	public void daimlerMenuIsAvailable() {
		SWTBotMenu daimler = bot.menu("Daimler");
		assertTrue("Daimler menu enabled", daimler.isEnabled());

		SWTBotMenu newContact = daimler.menu("New Contact (Wizard)...");
		assertTrue("New Contact enabled", newContact.isEnabled());
	}

	/** 1.2 Views are found by their title (the text on the tab). */
	@Test
	public void addressBookViewsAreOpen() {
		SWTBotView tree = bot.viewByTitle("AddressBook Tree");
		SWTBotView contacts = bot.viewByTitle("Contacts");
		assertEquals("AddressBook Tree", tree.getTitle());
		assertEquals("Contacts", contacts.getTitle());

		// alternative: by view id (does not change when the title is translated)
		assertEquals("Location", bot.viewById("com.daimler.addressbook.ui.view.LocationView").getTitle());
	}

	/** 1.3 Read the tree: root node, groups, contacts. */
	@Test
	public void treeShowsGroupsAndContacts() {
		SWTBotTree tree = bot.viewByTitle("AddressBook Tree").bot().tree();
		SWTBotTreeItem root = tree.getTreeItem("AddressBook").expand();

		List<String> groups = root.getNodes();
		assertTrue("Ancitc group", groups.contains("Ancitc"));
		assertTrue("Daimler group", groups.contains("Daimler"));

		List<String> ancitc = root.getNode("Ancitc").expand().getNodes();
		assertEquals(Arrays.asList("Arul", "Mahesh"), ancitc);
	}

	/**
	 * 1.4 Find a widget by its id instead of its position or label.
	 * The view sets it with tree.setData("org.eclipse.swtbot.widget.key", "addressbook.tree").
	 */
	@Test
	public void findTreeById() {
		bot.viewByTitle("AddressBook Tree").show();
		SWTBotTree tree = bot.treeWithId("addressbook.tree");
		assertEquals("AddressBook", tree.getAllItems()[0].getText());
	}
}
