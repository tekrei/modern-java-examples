package lanwhiteboard;

import java.util.function.Consumer;

public interface WhiteboardConnection extends AutoCloseable {
    void start();

    void send(BoardMessage message);

    void setListener(Consumer<BoardMessage> listener);

    void setErrorHandler(Consumer<String> errorHandler);

    @Override
    void close();
}
