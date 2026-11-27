package com.daimler.addressbook.ui.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A group of contacts, e.g. "Ancitc" or "Daimler". */
public class Group {

	private final String name;
	private final List<Contact> contacts = new ArrayList<>();
	private AddressBook addressBook;

	public Group(String name) {
		this.name = name;
	}

	public String getName() {
		return name;
	}

	public List<Contact> getContacts() {
		return Collections.unmodifiableList(contacts);
	}

	public void addContact(Contact contact) {
		contact.setGroup(this);
		contacts.add(contact);
		fireChanged();
	}

	public void removeContact(Contact contact) {
		if (contacts.remove(contact)) {
			contact.setGroup(null);
			fireChanged();
		}
	}

	void fireChanged() {
		if (addressBook != null) {
			addressBook.fireChanged();
		}
	}

	public AddressBook getAddressBook() {
		return addressBook;
	}

	void setAddressBook(AddressBook addressBook) {
		this.addressBook = addressBook;
	}

	@Override
	public String toString() {
		return name;
	}
}
