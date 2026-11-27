package com.daimler.addressbook.ui.model;

/** A single contact of the address book. */
public class Contact {

	private String name;
	private String phone;
	private String email;
	private String city;
	private Group group;

	public Contact(String name, String phone, String email, String city) {
		this.name = name;
		this.phone = phone;
		this.email = email;
		this.city = city;
	}

	public String getName() {
		return name;
	}

	public String getPhone() {
		return phone;
	}

	public String getEmail() {
		return email;
	}

	public String getCity() {
		return city;
	}

	public void setName(String name) {
		this.name = name;
		fireChanged();
	}

	public void setPhone(String phone) {
		this.phone = phone;
		fireChanged();
	}

	public void setEmail(String email) {
		this.email = email;
		fireChanged();
	}

	public void setCity(String city) {
		this.city = city;
		fireChanged();
	}

	private void fireChanged() {
		if (group != null) {
			group.fireChanged();
		}
	}

	public Group getGroup() {
		return group;
	}

	void setGroup(Group group) {
		this.group = group;
	}

	@Override
	public String toString() {
		return name;
	}
}
