package com.daimler.addressbook.ui.tests.pages;

import org.eclipse.swtbot.eclipse.finder.SWTWorkbenchBot;
import org.eclipse.swtbot.swt.finder.SWTBot;
import org.eclipse.swtbot.swt.finder.waits.Conditions;
import org.eclipse.swtbot.swt.finder.widgets.SWTBotShell;

/**
 * PAGE OBJECT for the New Contact wizard.
 * <p>
 * All knowledge about the wizard's UI (menu path, shell title, labels, button
 * texts) is in ONE place. Tests read like a description of the workflow:
 *
 * <pre>
 * NewContactWizardBot.open(bot).group("Daimler").name("Test Clara").next()
 *         .email("clara@example.com").openEditor(false).finish();
 * </pre>
 *
 * When a label changes, only this class has to be adapted - not every test.
 */
public class NewContactWizardBot {

	private final SWTBotShell shell;
	private final SWTBot bot;

	private NewContactWizardBot(SWTBotShell shell) {
		this.shell = shell;
		this.bot = shell.bot();
	}

	/** Opens the wizard via Daimler > New Contact (Wizard)... */
	public static NewContactWizardBot open(SWTWorkbenchBot workbenchBot) {
		workbenchBot.menu("Daimler").menu("New Contact (Wizard)...").click();
		SWTBotShell shell = workbenchBot.shell("New Contact");
		shell.activate();
		return new NewContactWizardBot(shell);
	}

	public NewContactWizardBot group(String group) {
		bot.comboBoxWithLabel("Group:").setSelection(group);
		return this;
	}

	public String selectedGroup() {
		return bot.comboBoxWithLabel("Group:").selection();
	}

	public NewContactWizardBot name(String name) {
		bot.textWithLabel("Name:").setText(name);
		return this;
	}

	public NewContactWizardBot next() {
		bot.button("Next >").click();
		return this;
	}

	public NewContactWizardBot email(String email) {
		bot.textWithLabel("Email:").setText(email);
		return this;
	}

	public String city() {
		return bot.textWithLabel("City:").getText();
	}

	public NewContactWizardBot openEditor(boolean open) {
		if (open) {
			bot.checkBox("Open the new contact in the editor").select();
		} else {
			bot.checkBox("Open the new contact in the editor").deselect();
		}
		return this;
	}

	public boolean canFinish() {
		return bot.button("Finish").isEnabled();
	}

	/** Clicks Finish and waits until the wizard is closed. */
	public void finish() {
		bot.button("Finish").click();
		new SWTWorkbenchBot().waitUntil(Conditions.shellCloses(shell));
	}

	/** Clicks Cancel and waits until the wizard is closed. */
	public void cancel() {
		bot.button("Cancel").click();
		new SWTWorkbenchBot().waitUntil(Conditions.shellCloses(shell));
	}
}
