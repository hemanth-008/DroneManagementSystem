# Smart Drone Delivery Management System

A Java Swing classroom simulator for Object-Oriented Programming through Java. It models deliveries from one hub, drone selection, flight, return, charging and local persistence. It does not connect to physical drones.

## Setup

Install a JDK version 17 or later. Open PowerShell in this project folder. Check the compiler first.

```powershell
javac -version
```

Build, test and launch in that order. Run each command separately.

```powershell
.\build.ps1
```

```powershell
.\test.ps1
```

```powershell
.\run.ps1
```

The build targets Java 17 and enables compiler warnings. The scripts look for Java under `JAVA_HOME`, the standard Windows Java installation folder, or the executable path. If your organization blocks PowerShell scripts, consult your instructor or administrator about the approved way to run them.

For a faster demonstration, the run script accepts timing values. The default tick is 500 ms, each kilometre takes 6 ticks per leg, and charging adds 2.5 percentage points per tick.

```powershell
.\run.ps1 -TickMillis 100 -TicksPerKm 2 -ChargePerTick 10
```

There are no external libraries or build tools.

## Run in IntelliJ on another PC

1. Install Git, IntelliJ IDEA and a JDK 17 or later.
2. Clone `https://github.com/hemanth-008/DroneManagementSystem.git` and open the cloned folder in IntelliJ.
3. In **File → Project Structure → Project**, select the installed JDK and set the language level to 17. If prompted, use the same SDK for the module.
4. Select **Smart Drone** in the run configuration menu and click **Run**. You can also open `src/com/smartdrone/app/Main.java` and run its `main` method.

The shared module marks `src` as source and `tests` as test source. Run configurations use the project root as the working directory. The app creates its local `data` folder on first launch. No PowerShell build step is required for IntelliJ.

The Java study guide is in `SmartDrone-Java-OOP-Study-Guide.docx`.

## Share a portable Windows version

On Windows, install a JDK 17 or later that includes `jpackage`, then run `.\package-windows.ps1` from the project folder in PowerShell. The script creates `dist/SmartDrone-Windows.zip` with the application and a Java runtime for the build machine's architecture.

Copy the ZIP to the other Windows laptop, extract the entire folder to a writable location such as Documents, and open `SmartDrone/SmartDrone.exe`. The other laptop needs no IDE or Java installation. Keep the `app` and `runtime` folders beside the executable. The packaged app saves its own data in the adjacent `data` folder.

The ZIP is generated locally and is excluded from Git. Existing project data is not included. For macOS or Linux, build a separate package on that operating system with `jpackage`.

## Run in Eclipse

1. Install a JDK 17 or later and Eclipse IDE for Java Developers.
2. Clone the repository, then in Eclipse choose **File → Import → General → Existing Projects into Workspace**.
3. Select the cloned project folder and finish the import. Leave **Copy projects into workspace** unchecked to keep the Git checkout in place.
4. If Eclipse shows an unbound JavaSE-17 library, add your JDK under **Window → Preferences → Java → Installed JREs** and select it for **JavaSE-17** under **Execution Environments**.
5. Open **Run Configurations → Java Application → Smart Drone** and choose **Run**. You can also right-click `src/com/smartdrone/app/Main.java` and choose **Run As → Java Application**. Set the working directory to the project root if launching manually.

The shared **Smart Drone Tests** launch runs the plain Java test runner. Eclipse builds into the ignored `bin` folder. The application stores its local data in `data` under the project root.

## Profiles and data

On the first launch the app creates the `admin` and `demo` profiles, two light drones, two medium drones, one heavy drone, and the five requested routes. Select a profile and choose **Open profile**. Use **Register customer** to add a customer with a unique username and a 10-digit phone number.

**Limitation** This classroom build uses local profile selection. Password entry, the requested default passwords and SHA-256 password storage are not implemented. Anyone using the app can open the admin profile. Do not use it for real accounts or sensitive information.

The app saves changes to `data/state.bin`. It writes a temporary file before replacing the saved file. If the saved file cannot be read, it is moved to a timestamped backup and fresh demo data is created. The app displays a message with the backup location. On restart, unfinished deliveries return to the queue and busy or charging drones become available at 100%. Delivered history remains.

To start a new demo without losing old records, close the app and move the `data` folder to a safe location yourself. The next launch creates fresh demo data.

## Delivery rules

| Drone | Capacity | Drain per km |
| --- | ---: | ---: |
| Light | 2 kg | 4% |
| Medium | 5 kg | 5% |
| Heavy | 10 kg | 6% |

Outbound cost is distance × drain × (1 + 0.5 × weight / capacity). Return cost is distance × drain. A drone needs enough battery for both legs plus a 20% reserve. The dispatcher picks the smallest eligible capacity, then the highest battery. It scans every queued delivery so a waiting heavy parcel does not block a lighter one.

The customer sees **DELIVERED** on arrival. The drone remains **BUSY** on its return, then **CHARGING** until it reaches 100%. Only **QUEUED** deliveries can be cancelled. Admin deletion and maintenance actions enforce the requested active-delivery and drone-state restrictions.

In **My Deliveries**, select a row to see the four-stage tracker and outbound progress. Delivery and drone status cells use colors to make their current state easier to scan. Cancelled deliveries display a cancellation message in the tracker.

The **Live Map** shows a schematic view with distance rings and arrows indicating flight direction. Select a drone in the fleet list or click its map marker to highlight its route and see its destination or return status. Use **Show all drones** to clear the selection. Hover over a marker for details.

The admin **Deliveries** tab includes an optional **Pause automatic dispatch** checkbox. This lets the admin hold queued deliveries long enough to select a drone manually. Resume dispatch to process the remaining queue. The pause lasts for the current session and resets on restart.

## Demo script

1. Open the `demo` profile and book 1 kg to Kompally with a short description.
2. Open **My Deliveries** to select the booking and watch its progress. Open **Live Map** to see the drone move.
3. Use **Session → Logout**, open `admin`, and inspect **Drones** and **Deliveries**. Watch the battery and status change.
4. Pause automatic dispatch in **Deliveries**. Return to the customer profile and book an 8 kg parcel to Bowenpally.
5. Return to the admin profile, select the queued delivery and an available heavy drone, then assign it. Resume automatic dispatch.
6. After arrival, open **Reports** to see the status counts, delivered weight and busiest drone.

## Manual click-through checklist

Use disposable demo records for actions that delete data.

- **Login** — Select each seeded profile and open it. Check **Session → Logout** and **Exit**.
- **Register** — Try a duplicate username and an invalid phone. Create a new customer with a valid username and 10 digits. Confirm the new profile opens. Check **Back**.
- **Customer / New Delivery** — Select a route. Try blank, negative and non-numeric weights. Try 11 kg and 10 kg to Medchal. Book a valid parcel.
- **Customer / My Deliveries** — Select a row and check progress. Switch All, Active and History. Pause dispatch as admin, book another parcel and cancel it while queued. Check that an assigned delivery cannot be cancelled.
- **Customer / Live Map** — Check the central hub, destination labels, drone colors and movement during a flight.
- **Admin / Drones** — Add a disposable drone, edit its name, toggle maintenance and delete it while available. Try maintenance or deletion while a drone is busy or charging and check the error.
- **Admin / Customers** — Check the customer list. Try deleting a customer with an active delivery, then delete a disposable customer with no active deliveries.
- **Admin / Deliveries** — Pause automatic dispatch, select a queued delivery and an eligible available drone, then assign it. Resume dispatch. Check that an ineligible choice shows an error.
- **Admin / Routes** — Add and edit a disposable route. Try a zero distance. Check that an active route cannot be deleted. Delete an unused route.
- **Admin / Reports** — Compare status counts, per-drone counts, total delivered weight and busiest drone with the delivery history.
- **Admin / Live Map** — Check the same routes and moving drones from the admin view.
- **Persistence** — Close and reopen the app. Check saved records and the recovery of any unfinished delivery.

## Project structure

| Folder | Purpose |
| --- | --- |
| `src/com/smartdrone/model` | Users, drones, parcels, routes, deliveries and statuses |
| `src/com/smartdrone/service` | Validation, dispatch, simulation and copied snapshots |
| `src/com/smartdrone/storage` | Shared data store, serialization, seeding and recovery |
| `src/com/smartdrone/exception` | Custom checked exceptions |
| `src/com/smartdrone/ui` | Swing screens, map and reports |
| `src/com/smartdrone/app` | Application entry point |
| `tests` | Plain Java test runner and checks |

See [VIVA_NOTES.md](VIVA_NOTES.md) for the OOP concepts, unit mapping and viva questions.
