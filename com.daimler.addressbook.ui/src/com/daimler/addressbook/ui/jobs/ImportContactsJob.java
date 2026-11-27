package com.daimler.addressbook.ui.jobs;

import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.core.runtime.IStatus;
import org.eclipse.core.runtime.Status;
import org.eclipse.core.runtime.SubMonitor;
import org.eclipse.core.runtime.jobs.Job;
import org.eclipse.swt.widgets.Display;

import com.daimler.addressbook.ui.Activator;
import com.daimler.addressbook.ui.model.AddressBook;
import com.daimler.addressbook.ui.model.Contact;
import com.daimler.addressbook.ui.model.Group;

/**
 * Background job that "imports" sample contacts into the group "Imported".
 * <p>
 * Demonstrates:
 * <ul>
 * <li>run(IProgressMonitor) is executed in a background (worker) thread</li>
 * <li>progress reporting with SubMonitor: task name, sub-task, worked()</li>
 * <li>cancellation: check isCanceled() and return Status.CANCEL_STATUS</li>
 * <li>UI / model updates only in the UI thread (Display.asyncExec)</li>
 * <li>a job family, so all import jobs can be found or cancelled together</li>
 * </ul>
 */
public class ImportContactsJob extends Job {

	/** Job family: identifies all import jobs (see belongsTo). */
	public static final Object FAMILY = ImportContactsJob.class;

	private static final String GROUP_NAME = "Imported";

	/** Sample data to "import": name, city. */
	private static final String[][] SAMPLE = {
			{ "Anita", "Chennai" }, { "Ravi", "Bangalore" }, { "Sneha", "Pune" },
			{ "Karthik", "Hyderabad" }, { "Meera", "Mumbai" }, { "Vikram", "Delhi" },
			{ "Lena", "Stuttgart" }, { "Jonas", "Berlin" }, { "Priya", "Coimbatore" },
			{ "Arjun", "Kolkata" } };

	/** Milliseconds per contact, to make the progress visible. */
	private static final int DELAY = 600;

	private int imported;

	public ImportContactsJob() {
		super("Importing sample contacts"); // name shown in the Progress view
		setUser(true);                       // user-initiated: show progress dialog
		setPriority(Job.LONG);               // long-running background work
	}

	/** Runs in a WORKER THREAD - never touch SWT widgets or the model directly here. */
	@Override
	protected IStatus run(IProgressMonitor monitor) {
		// SubMonitor: converts the monitor and defines the total work (one unit per contact)
		SubMonitor progress = SubMonitor.convert(monitor, "Importing contacts", SAMPLE.length);

		Group group = getOrCreateGroup();

		for (String[] entry : SAMPLE) {
			// 1. Cancellation: the user clicked "Cancel" (dialog or Progress view)
			if (progress.isCanceled()) {
				return Status.CANCEL_STATUS;
			}
			// 2. Tell the user what is happening right now
			progress.subTask("Importing " + entry[0] + " (" + entry[1] + ")");

			// 3. The actual (slow) work - here simulated with sleep
			try {
				Thread.sleep(DELAY);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				return Status.CANCEL_STATUS;
			}

			// 4. Change the model in the UI thread (views listen to the model)
			Contact contact = new Contact(entry[0], "", entry[0].toLowerCase() + "@example.com", entry[1]);
			Display.getDefault().asyncExec(() -> group.addContact(contact));
			imported++;

			// 5. One unit of work done -> progress bar moves
			progress.worked(1);
		}
		return new Status(IStatus.OK, Activator.PLUGIN_ID, imported + " contacts imported into group " + GROUP_NAME);
	}

	/** Finds the "Imported" group or creates it - in the UI thread (syncExec waits for it). */
	private Group getOrCreateGroup() {
		Group[] result = new Group[1];
		Display.getDefault().syncExec(() -> {
			AddressBook book = AddressBook.getInstance();
			for (Group group : book.getGroups()) {
				if (group.getName().equals(GROUP_NAME)) {
					result[0] = group;
					return;
				}
			}
			result[0] = new Group(GROUP_NAME);
			book.addGroup(result[0]);
		});
		return result[0];
	}

	public int getImported() {
		return imported;
	}

	/** Called by Job.getJobManager().find(FAMILY) / cancel(FAMILY). */
	@Override
	public boolean belongsTo(Object family) {
		return FAMILY == family;
	}
}
