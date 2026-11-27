package com.daimler.addressbook.ui.tests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.eclipse.swtbot.eclipse.finder.widgets.SWTBotEditor;
import org.eclipse.swtbot.swt.finder.SWTBot;
import org.eclipse.swtbot.swt.finder.waits.Conditions;
import org.eclipse.swtbot.swt.finder.widgets.SWTBotShell;
import org.eclipse.swtbot.swt.finder.widgets.SWTBotTable;
import org.junit.Test;

import com.daimler.addressbook.ui.tests.util.TableContains;
import com.daimler.addressbook.ui.tests.util.TestData;

/**
 * TOPIC 3 - Context menus, dialogs, wizards and editors (intermediate).
 * <p>
 * Complete user workflows: open a dialog, fill it in, confirm, and check the
 * result in the UI AND in the model.
 */
public class Topic3_DialogsWizardsEditorsTest extends AbstractAddressBookTest {

	/** 3.1 Context menu + dialog: Add Contact... in the Contacts table. */
	@Test
	public void addContactWithDialog() {
		selectGroup("Daimler");
		SWTBotTable table = contactsTable();

		table.contextMenu("Add Contact...").click();

		// Dialogs are separate shells: find the shell by its title and work INSIDE it
		SWTBotShell dialog = bot.shell("Add Contact");
		dialog.activate();
		SWTBot dialogBot = dialog.bot();
		assertEquals("Daimler", dialogBot.comboBoxWithLabel("Group:").selection());
		dialogBot.textWithLabel("Name:").setText("Test Anna");
		dialogBot.textWithLabel("Email:").setText("anna@example.com");
		dialogBot.textWithLabel("City:").setText("Pune");
		dialogBot.button("OK").click();

		bot.waitUntil(Conditions.shellCloses(dialog));

		// check the UI ...
		bot.waitUntil(TableContains.row(table, "Test Anna"));
		// ... and the model
		assertEquals("Pune", TestData.read(() -> TestData.findContact("Test Anna").getCity()));
	}

	/** 3.2 Context menu + confirmation dialog: Remove Contact. */
	@Test
	public void removeContactAfterConfirmation() {
		TestData.addContact("Daimler", "Test Remove", "Pune"); // arrange via the model: fast
		selectGroup("Daimler");
		SWTBotTable table = contactsTable();
		bot.waitUntil(TableContains.row(table, "Test Remove"));

		table.select("Test Remove");
		table.contextMenu("Remove Contact").click();

		SWTBotShell confirm = bot.shell("Remove Contact");
		confirm.activate();
		confirm.bot().button("OK").click();

		bot.waitUntil(TableContains.noRow(table, "Test Remove"));
	}

	/** 3.3 Wizard: buttons enabled/disabled by validation, Next, Finish. */
	@Test
	public void createContactWithWizard() {
		bot.menu("Daimler").menu("New Contact (Wizard)...").click();

		SWTBotShell wizard = bot.shell("New Contact");
		wizard.activate();
		SWTBot w = wizard.bot();

		// page 1: name is empty -> Next and Finish are disabled
		assertFalse("Finish disabled", w.button("Finish").isEnabled());
		assertFalse("Next disabled", w.button("Next >").isEnabled());

		w.comboBoxWithLabel("Group:").setSelection("Ancitc");
		w.textWithLabel("Name:").setText("Test Ben");
		assertTrue("Next enabled", w.button("Next >").isEnabled());
		w.button("Next >").click();

		// page 2: invalid email -> Finish disabled, valid email -> enabled
		w.textWithLabel("Email:").setText("ben-at-example");
		assertFalse("Finish disabled for invalid email", w.button("Finish").isEnabled());
		w.textWithLabel("Email:").setText("ben@example.com");
		assertTrue("Finish enabled", w.button("Finish").isEnabled());

		w.checkBox("Open the new contact in the editor").deselect();
		w.button("Finish").click();
		bot.waitUntil(Conditions.shellCloses(wizard));

		assertTrue(groupNode("Ancitc").getNodes().contains("Test Ben"));
	}

	/** 3.4 Editor: dirty state "*" and Save. */
	@Test
	public void editorDirtyStateAndSave() {
		TestData.addContact("Daimler", "Test Editor", "Pune");
		groupNode("Daimler").getNode("Test Editor").doubleClick();

		SWTBotEditor editor = bot.editorByTitle("Test Editor");
		assertFalse("not dirty after open", editor.isDirty());

		editor.bot().textWithLabel("City:").setText("Stuttgart");
		assertTrue("dirty after change", editor.isDirty());

		editor.save(); // same as Ctrl+S
		assertFalse("not dirty after save", editor.isDirty());
		assertEquals("Stuttgart", TestData.read(() -> TestData.findContact("Test Editor").getCity()));
	}
}
