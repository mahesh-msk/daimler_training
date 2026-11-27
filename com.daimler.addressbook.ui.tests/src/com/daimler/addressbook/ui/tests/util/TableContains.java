package com.daimler.addressbook.ui.tests.util;

import org.eclipse.swtbot.swt.finder.waits.DefaultCondition;
import org.eclipse.swtbot.swt.finder.widgets.SWTBotTable;

/**
 * Custom wait condition: the table contains (or no longer contains) a row
 * with the given text.
 */
public class TableContains extends DefaultCondition {

	private final SWTBotTable table;
	private final String text;
	private final boolean expected;

	private TableContains(SWTBotTable table, String text, boolean expected) {
		this.table = table;
		this.text = text;
		this.expected = expected;
	}

	public static TableContains row(SWTBotTable table, String text) {
		return new TableContains(table, text, true);
	}

	public static TableContains noRow(SWTBotTable table, String text) {
		return new TableContains(table, text, false);
	}

	@Override
	public boolean test() {
		return table.containsItem(text) == expected;
	}

	@Override
	public String getFailureMessage() {
		return "Table should " + (expected ? "" : "not ") + "contain '" + text + "'"; //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$ //$NON-NLS-4$ //$NON-NLS-5$
	}
}
