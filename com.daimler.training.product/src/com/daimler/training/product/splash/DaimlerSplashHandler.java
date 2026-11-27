package com.daimler.training.product.splash;

import org.eclipse.core.runtime.IProduct;
import org.eclipse.core.runtime.Platform;
import org.eclipse.jface.resource.StringConverter;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.RGB;
import org.eclipse.swt.graphics.Rectangle;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.ui.branding.IProductConstants;
import org.eclipse.ui.splash.BasicSplashHandler;

/**
 * Custom splash handler, registered with org.eclipse.ui.splashHandlers and
 * bound to our product.
 * <p>
 * The splash IMAGE (splash.bmp) is shown by the native launcher even before
 * Java/OSGi is running. When the workbench starts, Eclipse calls this
 * handler with the splash shell, and we can draw SWT widgets on top of the
 * image: here the progress bar, the progress message and a version label.
 * <p>
 * Without a custom handler Eclipse uses its own default handler, which reads
 * the same product properties (startupProgressRect, ...).
 */
public class DaimlerSplashHandler extends BasicSplashHandler {

	@Override
	public void init(Shell splash) {
		super.init(splash);

		// 1. Positions and color from the product properties in plugin.xml
		IProduct product = Platform.getProduct();
		String progressRect = product != null ? product.getProperty(IProductConstants.STARTUP_PROGRESS_RECT) : null;
		String messageRect = product != null ? product.getProperty(IProductConstants.STARTUP_MESSAGE_RECT) : null;
		String foreground = product != null ? product.getProperty(IProductConstants.STARTUP_FOREGROUND_COLOR) : null;

		setProgressRect(StringConverter.asRectangle(progressRect, new Rectangle(30, 256, 420, 10)));
		setMessageRect(StringConverter.asRectangle(messageRect, new Rectangle(30, 232, 420, 18)));
		int rgb;
		try {
			rgb = Integer.parseInt(foreground, 16);
		} catch (NumberFormatException e) {
			rgb = 0xFFFFFF;
		}
		setForeground(new RGB((rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF));

		// 2. Our own addition: the version of the product plug-in, bottom right
		String version = product != null
				? "Version " + product.getDefiningBundle().getVersion().toString() //$NON-NLS-1$
				: ""; //$NON-NLS-1$
		Label versionLabel = new Label(getContent(), SWT.RIGHT); // getContent(): transparent area over the image
		versionLabel.setForeground(getForeground());
		versionLabel.setBounds(250, 274, 200, 18);
		versionLabel.setText(version);
	}
}
