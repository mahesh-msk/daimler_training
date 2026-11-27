package com.daimler.addressbook.ui.tests.util;

import org.eclipse.core.runtime.jobs.Job;
import org.eclipse.swtbot.swt.finder.waits.DefaultCondition;

/**
 * Custom SWTBot wait condition: true when a job of the given family has run
 * AND has finished.
 * <p>
 * Why "has run"? Clicking a menu item is asynchronous: when the condition is
 * evaluated the first time, the job may not even be scheduled yet. A plain
 * "no job of this family is running" would then be true immediately.
 * <p>
 * Usage: bot.waitUntil(new JobFamilyFinished(ImportContactsJob.FAMILY), 30_000);
 */
public class JobFamilyFinished extends DefaultCondition {

	private final Object family;
	private boolean seen;

	public JobFamilyFinished(Object family) {
		this.family = family;
	}

	/** Called by SWTBot again and again (every 500 ms) until it returns true or the timeout is reached. */
	@Override
	public boolean test() {
		int running = Job.getJobManager().find(family).length;
		if (running > 0) {
			seen = true;
		}
		return seen && running == 0;
	}

	/** Text of the TimeoutException when the condition never becomes true. */
	@Override
	public String getFailureMessage() {
		return seen ? "Job of family " + family + " did not finish in time" //$NON-NLS-1$ //$NON-NLS-2$
				: "Job of family " + family + " was never started"; //$NON-NLS-1$ //$NON-NLS-2$
	}
}
