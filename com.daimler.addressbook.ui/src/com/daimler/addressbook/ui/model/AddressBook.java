package com.daimler.addressbook.ui.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Root of the model: the address book holds groups, groups hold contacts. */
public class AddressBook {

	private static AddressBook instance;

	private final String name;
	private final List<Group> groups = new ArrayList<>();
	private final List<Runnable> changeListeners = new ArrayList<>();

	public AddressBook(String name) {
		this.name = name;
	}

	/** Shared sample address book used by the views. */
	public static synchronized AddressBook getInstance() {
		if (instance == null) {
			instance = createSampleData();
		}
		return instance;
	}

	public String getName() {
		return name;
	}

	public List<Group> getGroups() {
		return Collections.unmodifiableList(groups);
	}

	public void addGroup(Group group) {
		group.setAddressBook(this);
		groups.add(group);
		fireChanged();
	}

	/** Views register here to be told when contacts are added or removed. */
	public void addChangeListener(Runnable listener) {
		changeListeners.add(listener);
	}

	public void removeChangeListener(Runnable listener) {
		changeListeners.remove(listener);
	}

	void fireChanged() {
		for (Runnable listener : new ArrayList<>(changeListeners)) {
			listener.run();
		}
	}

	/** All contacts of all groups. */
	public List<Contact> getAllContacts() {
		List<Contact> all = new ArrayList<>();
		for (Group group : groups) {
			all.addAll(group.getContacts());
		}
		return all;
	}

	private static AddressBook createSampleData() {
		AddressBook book = new AddressBook("AddressBook");

		Group ancitc = new Group("Ancitc");
		ancitc.addContact(new Contact("Arul", "+91 90000 00001", "arul@example.com", "Chennai"));
		ancitc.addContact(new Contact("Mahesh", "+91 90000 00002", "mahesh@example.com", "Bangalore"));
		book.addGroup(ancitc);

		Group daimler = new Group("Daimler");
		daimler.addContact(new Contact("Hemal", "+91 90000 00003", "hemal@example.com", "Bangalore"));
		daimler.addContact(new Contact("Prashant", "+91 90000 00004", "prashant@example.com", "Pune"));
		book.addGroup(daimler);

		return book;
	}

	@Override
	public String toString() {
		return name;
	}
}
