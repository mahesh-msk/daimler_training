package com.daimler.addressbook.ui.testers;

import org.eclipse.core.expressions.PropertyTester;

import com.daimler.addressbook.ui.model.Contact;

/**
 * Property tester for {@link Contact}, used from plugin.xml expressions
 * (visibleWhen / enabledWhen) like this:
 *
 * <pre>
 * &lt;test property="com.daimler.addressbook.ui.contact.hasEmail"/&gt;
 * &lt;test property="com.daimler.addressbook.ui.contact.groupName" value="Daimler"/&gt;
 * </pre>
 *
 * The full property name = namespace + "." + property, as declared in the
 * org.eclipse.core.expressions.propertyTesters extension in plugin.xml.
 */
public class ContactPropertyTester extends PropertyTester {

	/** Namespace declared in plugin.xml */
	public static final String NAMESPACE = "com.daimler.addressbook.ui.contact";

	public static final String HAS_EMAIL = "hasEmail";
	public static final String HAS_CITY = "hasCity";
	public static final String GROUP_NAME = "groupName";

	/**
	 * Called by the expression framework.
	 *
	 * @param receiver      the object being tested (here: a Contact from the selection)
	 * @param property      the property name without namespace, e.g. "hasEmail"
	 * @param args          optional extra arguments (args="..." in plugin.xml)
	 * @param expectedValue the value="..." attribute from plugin.xml, or null if not given
	 */
	@Override
	public boolean test(Object receiver, String property, Object[] args, Object expectedValue) {
		if (!(receiver instanceof Contact)) {
			return false;
		}
		Contact contact = (Contact) receiver;

		switch (property) {
		case HAS_EMAIL:
			return matches(!isEmpty(contact.getEmail()), expectedValue);
		case HAS_CITY:
			return matches(!isEmpty(contact.getCity()), expectedValue);
		case GROUP_NAME:
			String groupName = contact.getGroup() != null ? contact.getGroup().getName() : null;
			if (expectedValue == null) {
				return groupName != null; // no value given: "is in any group"
			}
			return expectedValue.toString().equalsIgnoreCase(groupName);
		default:
			return false;
		}
	}

	/**
	 * Boolean properties: with no value="..." the test means "is true";
	 * value="false" can be used to test the opposite.
	 */
	private static boolean matches(boolean actual, Object expectedValue) {
		if (expectedValue == null) {
			return actual;
		}
		return actual == Boolean.parseBoolean(expectedValue.toString());
	}

	private static boolean isEmpty(String value) {
		return value == null || value.trim().isEmpty();
	}
}
