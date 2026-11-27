package com.daimler.addressbook.ui.preferences;

/** Keys of the AddressBook preferences (stored in the plug-in's preference store). */
public final class PreferenceConstants {

	/** Group preselected in the New Contact wizard when nothing is selected. */
	public static final String DEFAULT_GROUP = "defaultGroup";

	/** City filled in for new contacts. */
	public static final String DEFAULT_CITY = "defaultCity";

	/** Ask before removing contacts from the Contacts table. */
	public static final String CONFIRM_REMOVE = "confirmRemove";

	/** Show grid lines in the Contacts table. */
	public static final String SHOW_GRID_LINES = "showGridLines";

	private PreferenceConstants() {
	}
}
