package com.daimler.filetype;

import org.eclipse.core.runtime.IStatus;
import org.eclipse.core.runtime.Plugin;
import org.eclipse.core.runtime.Status;
import org.osgi.framework.BundleContext;

/** Controls the plug-in life cycle and gives access to the Error Log. */
public class Activator extends Plugin {

	public static final String PLUGIN_ID = "com.daimler.filetype"; //$NON-NLS-1$

	private static Activator plugin;

	@Override
	public void start(BundleContext context) throws Exception {
		super.start(context);
		plugin = this;
	}

	@Override
	public void stop(BundleContext context) throws Exception {
		plugin = null;
		super.stop(context);
	}

	public static Activator getDefault() {
		return plugin;
	}

	/** Writes a message to the Error Log view (Window > Show View > Error Log). */
	public static void log(int severity, String message, Throwable error) {
		if (plugin != null) {
			plugin.getLog().log(new Status(severity, PLUGIN_ID, message, error));
		}
	}

	public static void logError(String message, Throwable error) {
		log(IStatus.ERROR, message, error);
	}
}
