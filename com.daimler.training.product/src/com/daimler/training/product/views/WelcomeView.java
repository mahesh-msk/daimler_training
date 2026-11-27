package com.daimler.training.product.views;

import org.eclipse.core.runtime.IProduct;
import org.eclipse.core.runtime.Platform;
import org.eclipse.jface.resource.ImageDescriptor;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Table;
import org.eclipse.swt.widgets.TableColumn;
import org.eclipse.swt.widgets.TableItem;
import org.eclipse.ui.branding.IProductConstants;
import org.eclipse.ui.part.ViewPart;
import org.eclipse.ui.plugin.AbstractUIPlugin;

/**
 * "Welcome" view with the product banner and the branding information of
 * the running product, read at runtime with Platform.getProduct().
 */
public class WelcomeView extends ViewPart {

	public static final String ID = "com.daimler.training.product.views.WelcomeView"; //$NON-NLS-1$

	private static final String PLUGIN_ID = "com.daimler.training.product"; //$NON-NLS-1$

	/** Product properties shown in the table. */
	private static final String[] PROPERTIES = { IProductConstants.APP_NAME, IProductConstants.WINDOW_IMAGES,
			IProductConstants.ABOUT_IMAGE, IProductConstants.STARTUP_PROGRESS_RECT,
			IProductConstants.STARTUP_MESSAGE_RECT, IProductConstants.STARTUP_FOREGROUND_COLOR,
			IProductConstants.PREFERENCE_CUSTOMIZATION };

	private Image bannerImage;

	@Override
	public void createPartControl(Composite parent) {
		GridLayout layout = new GridLayout(1, false);
		layout.marginWidth = 0;
		layout.marginHeight = 0;
		parent.setLayout(layout);

		// 1. The banner image (images/banner.png in this plug-in)
		ImageDescriptor descriptor = AbstractUIPlugin.imageDescriptorFromPlugin(PLUGIN_ID, "images/banner.png"); //$NON-NLS-1$
		if (descriptor != null) {
			bannerImage = descriptor.createImage();
			new Label(parent, SWT.NONE).setImage(bannerImage);
		}

		// 2. Information about the running product
		Composite info = new Composite(parent, SWT.NONE);
		info.setLayout(new GridLayout(2, false));
		info.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));

		IProduct product = Platform.getProduct();
		if (product == null) {
			new Label(info, SWT.NONE).setText("No product is running (started with -application only)."); //$NON-NLS-1$
			return;
		}
		addRow(info, "Product name:", product.getName()); //$NON-NLS-1$
		addRow(info, "Product id:", product.getId()); //$NON-NLS-1$
		addRow(info, "Application id:", product.getApplication()); //$NON-NLS-1$
		addRow(info, "Defined in plug-in:", product.getDefiningBundle().getSymbolicName() + " " //$NON-NLS-1$ //$NON-NLS-2$
				+ product.getDefiningBundle().getVersion());

		Label title = new Label(info, SWT.NONE);
		title.setText("Branding properties (plugin.xml, extension org.eclipse.core.runtime.products):"); //$NON-NLS-1$
		title.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false, 2, 1));

		Table table = new Table(info, SWT.BORDER | SWT.FULL_SELECTION);
		table.setHeaderVisible(true);
		table.setLinesVisible(true);
		table.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true, 2, 1));
		TableColumn nameColumn = new TableColumn(table, SWT.NONE);
		nameColumn.setText("Property"); //$NON-NLS-1$
		nameColumn.setWidth(200);
		TableColumn valueColumn = new TableColumn(table, SWT.NONE);
		valueColumn.setText("Value"); //$NON-NLS-1$
		valueColumn.setWidth(500);
		for (String property : PROPERTIES) {
			TableItem item = new TableItem(table, SWT.NONE);
			String value = product.getProperty(property);
			item.setText(new String[] { property, value != null ? value : "(not set)" }); //$NON-NLS-1$
		}
	}

	private void addRow(Composite parent, String label, String value) {
		new Label(parent, SWT.NONE).setText(label);
		new Label(parent, SWT.NONE).setText(value != null ? value : ""); //$NON-NLS-1$
	}

	@Override
	public void setFocus() {
		// nothing to focus
	}

	@Override
	public void dispose() {
		if (bannerImage != null) {
			bannerImage.dispose(); // images are OS resources - always dispose them
		}
		super.dispose();
	}
}
