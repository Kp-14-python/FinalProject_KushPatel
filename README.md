# Vehicle Service Booking System

Kush Patel · Fall 2026 · Section C

A service advisor can save an appointment and reload all bookings in chronological order. The desktop client uses Java 25, JavaFX 25 and MySQL through JDBC.

## Set up MySQL

1. Start MySQL Server 8 on the local computer. On Windows, open Services and start the installed MySQL service if it is stopped.
2. In MySQL Workbench, connect as a user with database creation privileges. Open [schema.sql](schema.sql) and execute the entire script. It creates vehicle_service_db and service_booking without deleting existing records.
3. In Workbench under Users and Privileges, create a local application account or use an existing one. Grant SELECT and INSERT on vehicle_service_db. Keep its password private.
4. Set BOOKING_USER and BOOKING_PASSWORD as local environment variables before starting Eclipse. On Windows, search for “Edit environment variables for your account” and add both under User variables. Set BOOKING_PORT only if the server uses a port other than 3306. Restart Eclipse to load changes. Never add credentials to source or shared launch files.

## Configure Eclipse manually

1. Use Eclipse IDE for Java Developers with Java 25 support. Under Window → Preferences → Java → Installed JREs, add a Standard VM pointing to the JDK 25 folder. Under Execution Environments, map JavaSE-25 to that installation.
2. For a fresh Git clone, create lib in the project root. Extract the [JavaFX 25 SDK](https://gluonhq.com/products/javafx/) for your operating system into lib/javafx. Keep the entire SDK including native libraries. Check that lib/javafx/lib/javafx.controls.jar exists. Download [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/) and copy the driver JAR to lib/mysql.jar. Tested with 9.7.0. Skip the downloads if both paths already exist locally.
3. Choose File → Import → General → Existing Projects into Workspace. Select the folder containing .project and finish. Refresh with F5.
4. In Project → Properties → Java Build Path → Libraries, verify javafx.base.jar, javafx.graphics.jar and javafx.controls.jar on Modulepath and mysql.jar on Classpath. The checked-in .classpath defines these paths. Java Compiler compliance must be 25. No build tool is required.
5. Right-click Vehicle Service.launch → Run As → Vehicle Service. If the shortcut is unavailable, open Run → Run Configurations → Java Application and run Vehicle Service. The main class is booking.BookingApp. The VM arguments are `--add-modules javafx.controls --enable-native-access=javafx.graphics`.

## Live demonstration

1. Click Book Service with an empty form. Show the required-field message. Try an invalid phone, a plate with punctuation and a past date. Booking.validate checks the values before any database work starts. The calendar and fixed half-hour slots from 08:00 through 16:30 prevent malformed dates and times. Same-day appointments must still be in the future.
2. Enter C101, Alex Chen, 416-555-0123, ABC 123, Honda Civic, Oil Change, tomorrow and 10:00. Click Book Service once. After confirmation click View Bookings. Restart the app and reload to demonstrate persistence.
3. In Workbench verify the new row with the following query.

```sql
SELECT * FROM vehicle_service_db.service_booking ORDER BY booking_id DESC LIMIT 5;
```

4. Open BookingApp.start. The BorderPane puts a VBox above the central TableView. The GridPane places labels beside controls. The two setOnAction handlers call save or fetch. To demonstrate a small change, add another service to service.getItems().addAll and rerun.
5. In BookingStore, explain how the question marks separate data from SQL. Each setter binds one value. executeUpdate returns the insert count and executeQuery returns rows. Try-with-resources closes the result set, statement and connection even when an exception occurs.
6. In BookingApp.submit, show how disabling the form prevents repeat clicks. Thread.start schedules DatabaseTask.run on a worker. Platform.runLater queues success or failure on the JavaFX thread, where controls can safely change. Failed inserts preserve the entries. If a connection drops during a save, reload before retrying to avoid duplicates.

Attendance at the live demonstration is mandatory for credit.
