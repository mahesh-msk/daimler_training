package com.daimler.addressbook.ui.tests;

import static org.junit.Assert.assertEquals;

import java.util.Arrays;

import org.eclipse.swtbot.eclipse.finder.widgets.SWTBotEditor;
import org.eclipse.swtbot.swt.finder.waits.Conditions;
import org.eclipse.swtbot.swt.finder.widgets.SWTBotTable;
import org.junit.Test;

import com.daimler.addressbook.ui.tests.util.TestData;

/**
 * TOPIC 2 - Interacting with trees and tables (basic).
 * <p>
 * Select tree nodes like a user and check the reaction of another view:
 * the Contacts table follows the tree selection.
 */
public class Topic2_TreeAndTableTest extends AbstractAddressBookTest {

	/** 2.1 Column headers of the table. */
	@Test
	public void tableHasExpectedColumns() {
		SWTBotTable table = contactsTable();
		assertEquals(Arrays.asList("Name", "Group", "Phone", "Email", "City"), table.columns());
	}

	/** 2.2 Selecting a group shows only its contacts. */
	@Test
	public void selectingGroupShowsItsContacts() {
		selectGroup("Ancitc");

		SWTBotTable table = contactsTable();
		// The table is refreshed by a selection listener: WAIT for the result instead of sleeping
		bot.waitUntil(Conditions.tableHasRows(table, 2));

		assertEquals("Arul", table.cell(0, "Name"));
		assertEquals("Mahesh", table.cell(1, "Name"));
		assertEquals("Ancitc", table.cell(0, "Group"));
	}

	/** 2.3 Selecting the root shows all contacts - expected value read from the model, not hard-coded. */
	@Test
	public void selectingRootShowsAllContacts() {
		int expected = TestData.totalContactCount();

		addressBookTree().getTreeItem(ROOT).select();

		bot.waitUntil(Conditions.tableHasRows(contactsTable(), expected));
	}

	/** 2.4 Double-click on a contact opens the Contact Editor. */
	@Test
	public void doubleClickOpensEditor() {
		groupNode("Ancitc").getNode("Arul").doubleClick();

		SWTBotEditor editor = bot.editorByTitle("Arul");
		assertEquals("Arul", editor.bot().textWithLabel("Name:").getText());
		assertEquals("Ancitc", editor.bot().label("Ancitc").getText());
	}
}
