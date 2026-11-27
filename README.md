# Daimler RCP Training

Eclipse RCP training material: an AddressBook application built step by step on
Eclipse 4.15 (2020-03), branded as the product **Daimler RCP Training**, tested
with SWTBot and built with Maven + Tycho.

## Projects

| Project | Content |
|---|---|
| `com.daimler.addressbook.ui` | AddressBook plug-in: views, editor, wizard, preferences, property pages, jobs |
| `com.daimler.training.product` | RCP application, product, branding, splash screen, Welcome view |
| `com.daimler.addressbook.ui.tests` | SWTBot UI tests (fragment of `com.daimler.addressbook.ui`) |
| `com.daimler.training.feature` | Feature with the training plug-ins |
| `com.daimler.training.rcp.feature` | Feature with the Eclipse RCP runtime |
| `com.daimler.training.parent` | Parent POM, target platform, Maven wrapper |
| `com.daimler.training.repository` | p2 repository and product build |

## Import into Eclipse

File > Import > General > Existing Projects into Workspace, select this folder,
select all projects.

## Build with Maven / Tycho

Requires a JDK 11 (`JAVA_HOME` must point to the JDK folder).

```
cd com.daimler.training.parent
mvnw.cmd clean verify               # build + SWTBot tests + product
mvnw.cmd clean verify -DskipTests   # without tests
```

Product: `com.daimler.training.repository/target/products/DaimlerTraining-win32.win32.x86_64.zip`
