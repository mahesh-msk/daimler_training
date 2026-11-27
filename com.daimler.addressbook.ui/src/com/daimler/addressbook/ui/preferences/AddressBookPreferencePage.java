package com.daimler.addressbook.ui.preferences;

import java.util.List;

import org.eclipse.jface.preference.BooleanFieldEditor;
import org.eclipse.jface.preference.ComboFieldEditor;
import org.eclipse.jface.preference.FieldEditorPreferencePage;
import org.eclipse.jface.preference.StringFieldEditor;
import org.eclipse.ui.IWorkbench;
import org.eclipse.ui.IWorkbenchPreferencePage;

import com.daimler.addressbook.ui.Activator;
import com.daimler.addressbook.ui.model.AddressBook;
import com.daimler.addressbook.ui.model.Group;

/**
 * Preference page "AddressBook" in Window > Preferences.
 * <p>
 * FieldEditorPreferencePage does the work: each field editor loads its value
 * from the preference store, stores it on Apply/OK and resets it to the default
 * on "Restore Defaults". We only create the field editors.
 */
public class AddressBookPreferencePage extends FieldEditorPreferencePage implements IWorkbenchPreferencePage {

	public static final String ID = "com.daimler.addressbook.ui.preferences.AddressBookPreferencePage";

	public AddressBookPreferencePage() {
		super(GRID); // label in the left column, editor in the right column
		setDescription("Settings for the AddressBook views, wizard and table.");
	}

	/** Called once when the page is created: connect the page to our preference store. */
	@Override
	public void init(IWorkbench workbench) {
		setPreferenceStore(Activator.getDefault().getPreferenceStore());
	}

	@Override
	protected void createFieldEditors() {
		// Combo: label/value pairs built from the groups of the address book
		List<Group> groups = AddressBook.getInstance().getGroups();
		String[][] entries = new String[groups.size()][2];
		for (int i = 0; i < groups.size(); i++) {
			entries[i][0] = groups.get(i).getName(); // label shown
			entries[i][1] = groups.get(i).getName(); // value stored
		}
		addField(new ComboFieldEditor(PreferenceConstants.DEFAULT_GROUP,
				"Default &group for new contacts:", entries, getFieldEditorParent()));

		addField(new StringFieldEditor(PreferenceConstants.DEFAULT_CITY,
				"Default &city for new contacts:", getFieldEditorParent()));

		addField(new BooleanFieldEditor(PreferenceConstants.CONFIRM_REMOVE,
				"Con&firm before removing contacts", getFieldEditorParent()));

		addField(new BooleanFieldEditor(PreferenceConstants.SHOW_GRID_LINES,
				"Show grid &lines in the Contacts table", getFieldEditorParent()));
	}
}
