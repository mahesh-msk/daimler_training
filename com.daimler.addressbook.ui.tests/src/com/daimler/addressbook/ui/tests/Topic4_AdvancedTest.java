package com.daimler.addressbook.ui.tests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.eclipse.jface.preference.IPreferenceStore;
import org.eclipse.swtbot.swt.finder.waits.Conditions;
import org.eclipse.swtbot.swt.finder.widgets.SWTBotShell;
import org.eclipse.swtbot.swt.finder.widgets.SWTBotTreeItem;
import org.junit.Test;

import com.daimler.addressbook.ui.Activator;
import com.daimler.addressbook.ui.jobs.ImportContactsJob;
import com.daimler.addressbook.ui.preferences.PreferenceConstants;
import com.daimler.addressbook.ui.tests.pages.NewContactWizardBot;
import com.daimler.addressbook.ui.tests.util.JobFamilyFinished;
import com.daimler.addressbook.ui.tests.util.TestData;

/**
 * TOPIC 4 - Robust tests (moderate).
 * <ul>
 * <li>Page objects: hide UI details behind a readable API</li>
 * <li>Arrange via API, act via UI: preferences set in code, checked in the UI</li>
 * <li>Waiting for background jobs with a custom condition</li>
 * </ul>
 */
public class Topic4_AdvancedTest extends AbstractAddressBookTest {

	/** 4.1 Page object: the same wizard test as 3.3, but readable and maintainable. */
	@Test
	public void wizardWithPageObject() {
		NewContactWizardBot wizard = NewContactWizardBot.open(bot)
				.group("Daimler")
				.name("Test Clara")
				.next()
				.email("clara-at-example");
		assertFalse("invalid email blocks Finish", wizard.canFinish());

		wizard.email("clara@example.com").openEditor(false).finish();

		assertTrue(groupNode("Daimler").getNodes().contains("Test Clara"));
	}

	/** 4.2 Arrange via API: set a preference in code, check its effect in the UI, restore it. */
	@Test
	public void wizardUsesDefaultCityPreference() {
		IPreferenceStore store = Activator.getDefault().getPreferenceStore();
		String oldCity = store.getString(PreferenceConstants.DEFAULT_CITY);
		try {
			TestData.ui(() -> store.setValue(PreferenceConstants.DEFAULT_CITY, "Hamburg"));

			NewContactWizardBot wizard = NewContactWizardBot.open(bot).name("Test Dora").next();
			assertEquals("Hamburg", wizard.city());
			wizard.cancel();
		} finally {
			TestData.ui(() -> store.setValue(PreferenceConstants.DEFAULT_CITY, oldCity)); // always restore
		}
	}

	/** 4.3 Background job: start it via the menu, wait for the job and the result dialog. */
	@Test
	public void importJobAddsTenContacts() {
		int before = TestData.contactCount("Imported");

		bot.menu("Daimler").menu("Import Sample Contacts (Job)").click();

		// the job needs about 6 s - longer than the default timeout: give an explicit timeout
		bot.waitUntil(new JobFamilyFinished(ImportContactsJob.FAMILY), 30_000);

		// the job reports its result in a message dialog "Import"
		bot.waitUntil(Conditions.shellIsActive("Import"), 10_000);
		SWTBotShell result = bot.shell("Import");
		result.bot().button("OK").click();
		bot.waitUntil(Conditions.shellCloses(result));

		assertEquals(before + 10, TestData.contactCount("Imported"));
		SWTBotTreeItem imported = groupNode("Imported");
		assertTrue("tree shows the imported contacts", imported.getNodes().contains("Anita"));
	}
}
