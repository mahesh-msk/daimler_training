package com.daimler.addressbook.ui.handlers;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import org.eclipse.core.commands.AbstractHandler;
import org.eclipse.core.commands.ExecutionEvent;
import org.eclipse.core.commands.ExecutionException;
import org.eclipse.core.runtime.SubMonitor;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.dialogs.ProgressMonitorDialog;
import org.eclipse.jface.operation.IRunnableWithProgress;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.ui.handlers.HandlerUtil;

import com.daimler.addressbook.ui.model.AddressBook;
import com.daimler.addressbook.ui.model.Contact;

/**
 * Checks all email addresses with a MODAL progress dialog
 * (ProgressMonitorDialog + IRunnableWithProgress). The user waits for the
 * result but can cancel; the UI does not freeze because the work runs in a
 * separate thread (fork = true).
 */
public class CheckEmailsHandler extends AbstractHandler {

	private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

	@Override
	public Object execute(ExecutionEvent event) throws ExecutionException {
		Shell shell = HandlerUtil.getActiveShell(event);

		// Copy the data in the UI thread BEFORE starting the work
		List<Contact> contacts = AddressBook.getInstance().getAllContacts();
		List<String> problems = new ArrayList<>();

		IRunnableWithProgress check = monitor -> {
			SubMonitor progress = SubMonitor.convert(monitor, "Checking email addresses", contacts.size());
			for (Contact contact : contacts) {
				if (progress.isCanceled()) {
					throw new InterruptedException(); // run(...) passes it on as InterruptedException
				}
				progress.subTask(contact.getName() + " <" + contact.getEmail() + ">");
				String email = contact.getEmail();
				if (email == null || email.isEmpty()) {
					problems.add(contact.getName() + ": no email");
				} else if (!EMAIL.matcher(email).matches()) {
					problems.add(contact.getName() + ": invalid email '" + email + "'");
				}
				Thread.sleep(400); // simulate slow work (e.g. asking a mail server)
				progress.worked(1);
			}
		};

		try {
			// fork = true: run in a separate thread; cancelable = true: show Cancel button
			new ProgressMonitorDialog(shell).run(true, true, check);
		} catch (InterruptedException e) {
			MessageDialog.openInformation(shell, "Check Emails", "Check cancelled.");
			return null;
		} catch (InvocationTargetException e) {
			MessageDialog.openError(shell, "Check Emails", "Check failed: " + e.getCause());
			return null;
		}

		// Back in the UI thread: show the result
		if (problems.isEmpty()) {
			MessageDialog.openInformation(shell, "Check Emails",
					"All " + contacts.size() + " email addresses are valid.");
		} else {
			MessageDialog.openWarning(shell, "Check Emails",
					problems.size() + " problem(s) found:\n\n" + String.join("\n", problems));
		}
		return null;
	}
}
