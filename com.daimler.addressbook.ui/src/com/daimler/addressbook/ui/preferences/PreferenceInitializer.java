package com.daimler.addressbook.ui.preferences;

import org.eclipse.core.runtime.preferences.AbstractPreferenceInitializer;
import org.eclipse.jface.preference.IPreferenceStore;

import com.daimler.addressbook.ui.Activator;

/**
 * Sets the default values of all preferences. Registered with the
 * org.eclipse.core.runtime.preferences extension point; Eclipse calls it the
 * first time a default value is needed.
 * <p>
 * Defaults are used when the user never changed a value and when the user
 * clicks "Restore Defaults" on the preference page.
 */
public class PreferenceInitializer extends AbstractPreferenceInitializer {

	@Override
	public void initializeDefaultPreferences() {
		IPreferenceStore store = Activator.getDefault().getPreferenceStore();
		store.setDefault(PreferenceConstants.DEFAULT_GROUP, "Daimler");
		store.setDefault(PreferenceConstants.DEFAULT_CITY, "");
		store.setDefault(PreferenceConstants.CONFIRM_REMOVE, true);
		store.setDefault(PreferenceConstants.SHOW_GRID_LINES, true);
	}
}
