package com.daimler.addressbook.ui.handlers;

import org.eclipse.core.commands.AbstractHandler;
import org.eclipse.core.commands.ExecutionEvent;
import org.eclipse.core.commands.ExecutionException;
import org.eclipse.core.runtime.IStatus;
import org.eclipse.core.runtime.jobs.IJobChangeEvent;
import org.eclipse.core.runtime.jobs.Job;
import org.eclipse.core.runtime.jobs.JobChangeAdapter;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.ui.handlers.HandlerUtil;

import com.daimler.addressbook.ui.jobs.ImportContactsJob;

/**
 * Starts the ImportContactsJob in the background. The handler returns
 * immediately; the UI stays responsive while the job runs.
 */
public class ImportContactsHandler extends AbstractHandler {

	@Override
	public Object execute(ExecutionEvent event) throws ExecutionException {
		Shell shell = HandlerUtil.getActiveShell(event);

		// Only one import at a time: look for running jobs of the same family
		if (Job.getJobManager().find(ImportContactsJob.FAMILY).length > 0) {
			MessageDialog.openInformation(shell, "Import", "An import is already running.");
			return null;
		}

		ImportContactsJob job = new ImportContactsJob();

		// Listener: called when the job has finished (in the worker thread!)
		job.addJobChangeListener(new JobChangeAdapter() {
			@Override
			public void done(IJobChangeEvent jobEvent) {
				IStatus result = jobEvent.getResult();
				String message = result.getSeverity() == IStatus.CANCEL
						? "Import cancelled after " + job.getImported() + " contact(s)."
						: result.getMessage();
				// Back to the UI thread for the dialog
				Display.getDefault().asyncExec(() -> MessageDialog.openInformation(
						Display.getDefault().getActiveShell(), "Import", message));
			}
		});

		job.schedule(); // start as soon as possible (schedule(ms) = delayed start)
		return null;    // returns at once - the job runs in the background
	}
}
