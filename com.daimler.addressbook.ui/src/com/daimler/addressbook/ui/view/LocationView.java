package com.daimler.addressbook.ui.view;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.eclipse.jface.action.Action;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.viewers.ISelection;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.swt.SWT;
import org.eclipse.swt.SWTError;
import org.eclipse.swt.browser.Browser;
import org.eclipse.swt.browser.LocationAdapter;
import org.eclipse.swt.browser.LocationEvent;
import org.eclipse.swt.browser.ProgressAdapter;
import org.eclipse.swt.browser.ProgressEvent;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.ui.ISelectionListener;
import org.eclipse.ui.ISharedImages;
import org.eclipse.ui.IWorkbenchPart;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.part.ViewPart;
import org.osgi.framework.Bundle;
import org.osgi.framework.FrameworkUtil;

import com.daimler.addressbook.ui.model.Contact;

/**
 * Shows the cities of the contacts selected in ContactTableView on an
 * OpenStreetMap map (Leaflet, bundled in the plug-in under web/):
 * <ul>
 * <li>1 city -> marker on that place</li>
 * <li>2 or more cities -> markers plus road route (OSRM), straight line as fallback</li>
 * </ul>
 * Works with the IE11 engine of Eclipse 4.15 as well as with Edge (Eclipse 4.16+).
 */
public class LocationView extends ViewPart {

	public static final String ID = "com.daimler.addressbook.ui.view.LocationView";

	private Browser browser;
	private Action openExternalAction;

	/** True once map.html finished loading; before that JS calls are queued. */
	private boolean pageLoaded;
	private String pendingScript;

	private List<String> currentCities = new ArrayList<>();

	private final ISelectionListener contactSelectionListener = new ISelectionListener() {
		@Override
		public void selectionChanged(IWorkbenchPart part, ISelection selection) {
			showLocations(getCities(selection));
		}
	};

	@Override
	public void createPartControl(Composite parent) {
		browser = createBrowser(parent);

		// Load the map page once; afterwards only JavaScript is called on selection changes
		browser.addProgressListener(new ProgressAdapter() {
			@Override
			public void completed(ProgressEvent event) {
				pageLoaded = true;
				if (pendingScript != null) {
					browser.execute(pendingScript);
					pendingScript = null;
				}
			}
		});
		// Links clicked inside the map (e.g. attribution) open in the system browser
		browser.addLocationListener(new LocationAdapter() {
			@Override
			public void changing(LocationEvent event) {
				if (pageLoaded && event.location != null && event.location.startsWith("http")) {
					event.doit = false;
					openUrl(event.location);
				}
			}
		});
		loadMapPage();

		openExternalAction = new Action("Open in external browser") {
			@Override
			public void run() {
				openInExternalBrowser();
			}
		};
		openExternalAction.setToolTipText("Open the current place/route on openstreetmap.org");
		openExternalAction.setImageDescriptor(
				PlatformUI.getWorkbench().getSharedImages().getImageDescriptor(ISharedImages.IMG_TOOL_FORWARD));
		openExternalAction.setEnabled(false);
		getViewSite().getActionBars().getToolBarManager().add(openExternalAction);

		// Listen only to selections coming from the contacts table
		getSite().getPage().addSelectionListener(ContactTableView.ID, contactSelectionListener);
		showLocations(new ArrayList<>());
	}

	/** Edge (Chromium) if this SWT supports it (4.16+), otherwise the default engine (IE11). */
	private Browser createBrowser(Composite parent) {
		try {
			int edgeStyle = SWT.class.getField("EDGE").getInt(null);
			return new Browser(parent, edgeStyle);
		} catch (ReflectiveOperationException | SWTError e) {
			return new Browser(parent, SWT.NONE);
		}
	}

	/** Builds map.html with Leaflet CSS/JS inlined, so no CDN access is needed. */
	private void loadMapPage() {
		try {
			String html = readResource("web/map.html")
					.replace("/*LEAFLET_CSS*/", readResource("web/leaflet/leaflet.css"))
					.replace("/*LEAFLET_JS*/", readResource("web/leaflet/leaflet.js"));
			browser.setText(html);
		} catch (IOException e) {
			browser.setText("<html><body>Could not load map page: " + e.getMessage() + "</body></html>");
		}
	}

	private String readResource(String path) throws IOException {
		Bundle bundle = FrameworkUtil.getBundle(LocationView.class);
		URL url = bundle.getEntry(path);
		if (url == null) {
			throw new IOException("Resource not found in plug-in: " + path);
		}
		try (InputStream in = url.openStream()) {
			return new String(in.readAllBytes(), StandardCharsets.UTF_8);
		}
	}

	/** Distinct, non-empty cities of the selected contacts, in selection order. */
	private List<String> getCities(ISelection selection) {
		Set<String> cities = new LinkedHashSet<>();
		if (selection instanceof IStructuredSelection) {
			for (Object element : ((IStructuredSelection) selection).toList()) {
				if (element instanceof Contact) {
					String city = ((Contact) element).getCity();
					if (city != null && !city.trim().isEmpty()) {
						cities.add(city.trim());
					}
				}
			}
		}
		return new ArrayList<>(cities);
	}

	private void showLocations(List<String> cities) {
		if (browser == null || browser.isDisposed()) {
			return;
		}
		currentCities = cities;
		openExternalAction.setEnabled(!cities.isEmpty());
		if (cities.isEmpty()) {
			setContentDescription("");
		} else if (cities.size() == 1) {
			setContentDescription("Location: " + cities.get(0));
		} else {
			setContentDescription("Route: " + String.join(" → ", cities));
		}
		runScript("showPlaces(" + toJsArray(cities) + ");");
	}

	private void runScript(String script) {
		if (pageLoaded) {
			browser.execute(script);
		} else {
			pendingScript = script; // run when the page has finished loading
		}
	}

	/** [{name:'Chennai',lat:13.08,lon:80.27},{name:'X',lat:null,lon:null}] */
	private static String toJsArray(List<String> cities) {
		StringBuilder js = new StringBuilder("[");
		for (int i = 0; i < cities.size(); i++) {
			String city = cities.get(i);
			double[] coords = CityCoordinates.lookup(city);
			if (i > 0) {
				js.append(',');
			}
			js.append("{name:").append(jsString(city));
			if (coords != null) {
				js.append(String.format(Locale.ROOT, ",lat:%f,lon:%f}", coords[0], coords[1]));
			} else {
				js.append(",lat:null,lon:null}");
			}
		}
		return js.append(']').toString();
	}

	/** Safe JavaScript string literal (city names come from user input). */
	private static String jsString(String value) {
		StringBuilder sb = new StringBuilder("'");
		for (char c : value.toCharArray()) {
			if (c == '\'' || c == '"' || c == '\\' || c == '<' || c == '>' || c == '&' || c < 0x20) {
				sb.append(String.format("\\u%04x", (int) c));
			} else {
				sb.append(c);
			}
		}
		return sb.append('\'').toString();
	}

	private void openInExternalBrowser() {
		if (currentCities.isEmpty()) {
			return;
		}
		String url;
		double[] from = CityCoordinates.lookup(currentCities.get(0));
		double[] to = CityCoordinates.lookup(currentCities.get(currentCities.size() - 1));
		if (currentCities.size() > 1 && from != null && to != null) {
			url = String.format(Locale.ROOT,
					"https://www.openstreetmap.org/directions?engine=fossgis_osrm_car&route=%f,%f;%f,%f",
					from[0], from[1], to[0], to[1]);
		} else {
			url = "https://www.openstreetmap.org/search?query="
					+ URLEncoder.encode(currentCities.get(0), StandardCharsets.UTF_8);
		}
		openUrl(url);
	}

	private void openUrl(String url) {
		try {
			PlatformUI.getWorkbench().getBrowserSupport().getExternalBrowser().openURL(new URL(url));
		} catch (Exception e) {
			MessageDialog.openError(getSite().getShell(), "Location", "Could not open browser: " + e.getMessage());
		}
	}

	@Override
	public void dispose() {
		getSite().getPage().removeSelectionListener(ContactTableView.ID, contactSelectionListener);
		super.dispose();
	}

	@Override
	public void setFocus() {
		browser.setFocus();
	}
}
