package booking;

import java.sql.SQLException;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javafx.application.Platform;

final class DatabaseTask<T> implements Runnable {
    private final Callable<T> operation;
    private final Consumer<T> success;
    private final Consumer<String> failure;

    DatabaseTask(Callable<T> operation, Consumer<T> success, Consumer<String> failure) {
        this.operation = operation;
        this.success = success;
        this.failure = failure;
    }

    @Override
    public void run() {
        try {
            T result = operation.call();
            Platform.runLater(() -> success.accept(result));
        } catch (SQLException ex) {
            String message = switch (ex.getErrorCode()) {
                case 1044, 1045 -> "Access denied. Check the MySQL account, password and permissions.";
                case 1049, 1146 -> "Database or table missing. Run schema.sql in MySQL.";
                default -> "Database operation failed. Check MySQL, the port and setup. SQL state " + ex.getSQLState();
            };
            Platform.runLater(() -> failure.accept(message));
        } catch (Exception ex) {
            Platform.runLater(() -> failure.accept("Unexpected error. Check the setup and try again."));
        }
    }
}
