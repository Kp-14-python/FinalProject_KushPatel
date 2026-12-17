package booking;

import java.time.LocalTime;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.util.function.Function;
import javafx.application.Application;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class BookingApp extends Application {
    private final TextField id = new TextField(), name = new TextField(), phone = new TextField();
    private final TextField plate = new TextField(), model = new TextField();
    private final ComboBox<String> service = new ComboBox<>(), time = new ComboBox<>();
    private final DatePicker date = new DatePicker();
    private final GridPane form = new GridPane();
    private final TableView<Booking> table = new TableView<>();
    private final Button book = new Button("Book Service"), view = new Button("View Bookings");
    private final Label status = new Label("Choose a date from the calendar to schedule a service.");

    @Override
    public void start(Stage stage) {
        String title = "Vehicle Service Booking System";
        Label heading = new Label(title);
        heading.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #16334a;");
        service.getItems().addAll("Oil Change", "Tire Service", "Brake Inspection", "General Maintenance");
        for (int i = 0; i < 18; i++)
            time.getItems().add(LocalTime.of(8, 0).plusMinutes(30L * i).toString());
        date.setEditable(false);
        date.setPromptText("Select date");
        service.setPromptText("Select service");
        time.setPromptText("Select time");
        phone.setPromptText("416-555-0123");
        form.setHgap(18);
        form.setVgap(10);
        field(0, 0, "Customer ID", id);
        field(0, 1, "Customer Name", name);
        field(0, 2, "Phone Number", phone);
        field(0, 3, "Vehicle Registration Number", plate);
        field(2, 0, "Vehicle Make and Model", model);
        field(2, 1, "Service Type", service);
        field(2, 2, "Appointment Date", date);
        field(2, 3, "Appointment Time", time);

        book.setStyle("-fx-background-color: #006960; -fx-text-fill: white; -fx-font-weight: bold;");
        book.setOnAction(_ -> save());
        view.setOnAction(_ -> submit(BookingStore::fetch, rows -> {
            table.getItems().setAll(rows);
            status.setText("Bookings loaded: " + rows.size());
        }));

        column("ID", 55, Booking::id);
        column("Customer ID", 100, Booking::customerId);
        column("Customer", 145, Booking::name);
        column("Phone", 135, Booking::phone);
        column("Registration", 115, Booking::registration);
        column("Make and model", 155, Booking::model);
        column("Service", 170, Booking::service);
        column("Date", 110, Booking::date);
        column("Time", 75, Booking::time);
        table.setPlaceholder(new Label("No records displayed. Click View Bookings to refresh."));
        VBox top = new VBox(15, heading, form, new HBox(10, book, view), status);
        top.setPadding(new Insets(0, 0, 15, 0));
        BorderPane root = new BorderPane();
        root.setTop(top);
        root.setCenter(table);
        root.setPadding(new Insets(22));
        root.setStyle("-fx-background-color: #f4f8fa; -fx-font-family: 'Segoe UI'; -fx-font-size: 14px;");
        stage.setTitle(title);
        stage.setScene(new Scene(root, 1140, 660));
        stage.setMinWidth(880);
        stage.setMinHeight(525);
        stage.show();
    }

    private void field(int col, int row, String text, Control input) {
        Label label = new Label(text);
        label.setLabelFor(input);
        input.setMaxWidth(Double.MAX_VALUE);
        GridPane.setHgrow(input, Priority.ALWAYS);
        form.add(label, col, row);
        form.add(input, col + 1, row);
    }

    private void column(String title, int width, Function<Booking, ?> value) {
        TableColumn<Booking, String> col = new TableColumn<>(title);
        col.setPrefWidth(width);
        col.setCellValueFactory(cell -> new ReadOnlyStringWrapper(value.apply(cell.getValue()).toString()));
        table.getColumns().add(col);
    }

    private void save() {
        try {
            Booking b = new Booking(0, id.getText().strip(), name.getText().strip(),
                    phone.getText().strip(), plate.getText().strip(), model.getText().strip(),
                    service.getValue(), date.getValue(), time.getValue());
            b.validate();
            submit(() -> {
                BookingStore.insert(b);
                return b;
            }, saved -> {
                id.clear();
                name.clear();
                phone.clear();
                plate.clear();
                model.clear();
                service.setValue(null);
                date.setValue(null);
                time.setValue(null);
                String message = "Your service has been booked successfully!";
                status.setText(message + " Click View Bookings to refresh.");
                Alert confirmation = new Alert(Alert.AlertType.INFORMATION);
                confirmation.initOwner(form.getScene().getWindow());
                confirmation.setTitle("Booking confirmed");
                confirmation.setHeaderText(message);
                confirmation.setContentText(saved.service() + " on " + saved.date() + " at " + saved.time());
                confirmation.show();
            });
        } catch (IllegalArgumentException ex) {
            status.setText(ex.getMessage());
        } catch (RuntimeException ex) {
            status.setText("Could not process the form. Check the entries and retry.");
        }
    }

    private void busy(boolean active) {
        form.setDisable(active);
        book.setDisable(active);
        view.setDisable(active);
    }

    private <T> void submit(Callable<T> operation, Consumer<T> onSuccess) {
        if (BookingStore.password == null) {
            Dialog<ButtonType> login = new Dialog<>();
            login.initOwner(form.getScene().getWindow());
            login.setTitle("Connect to local MySQL");
            TextField user = new TextField(BookingStore.user);
            PasswordField password = new PasswordField();
            login.getDialogPane().setContent(new VBox(8, new Label("MySQL username"), user,
                    new Label("Password for this session"), password));
            login.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
            if (login.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
                status.setText("Connection cancelled.");
                return;
            }
            BookingStore.user = user.getText().strip();
            BookingStore.password = password.getText();
        }
        busy(true);
        status.setText("Working...");
        DatabaseTask<T> task = new DatabaseTask<>(operation, result -> {
            try {
                onSuccess.accept(result);
            } catch (RuntimeException ex) {
                status.setText("Display failed. Reload bookings before trying again.");
            } finally {
                busy(false);
            }
        }, error -> {
            busy(false);
            BookingStore.password = null;
            status.setText(error);
        });
        new Thread(task, "booking-database").start();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

