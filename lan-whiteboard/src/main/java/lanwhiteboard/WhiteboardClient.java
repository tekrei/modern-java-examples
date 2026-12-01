package lanwhiteboard;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

public final class WhiteboardClient implements WhiteboardConnection {
    private final Socket socket;
    private final DataInputStream input;
    private final DataOutputStream output;
    private final AtomicBoolean started = new AtomicBoolean();
    private final AtomicBoolean closed = new AtomicBoolean();
    private volatile Consumer<BoardMessage> listener = ignored -> {
    };
    private volatile Consumer<String> errorHandler = ignored -> {
    };

    public WhiteboardClient(String host, int port) throws IOException {
        Objects.requireNonNull(host);
        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException("Port must be between 1 and 65535");
        }
        socket = new Socket();
        socket.connect(new InetSocketAddress(host, port), 5_000);
        socket.setTcpNoDelay(true);
        input = new DataInputStream(socket.getInputStream());
        output = new DataOutputStream(socket.getOutputStream());
    }

    @Override
    public void start() {
        if (closed.get() || !started.compareAndSet(false, true)) {
            throw new IllegalStateException("Whiteboard client cannot be started");
        }
        Thread.startVirtualThread(this::readMessages);
    }

    @Override
    public void send(BoardMessage message) {
        if (closed.get()) {
            return;
        }
        try {
            synchronized (output) {
                BoardProtocol.write(output, Objects.requireNonNull(message));
            }
        } catch (IOException exception) {
            reportError("Could not send whiteboard update: " + exception.getMessage());
            close();
        }
    }

    @Override
    public void setListener(Consumer<BoardMessage> listener) {
        this.listener = Objects.requireNonNull(listener);
    }

    @Override
    public void setErrorHandler(Consumer<String> errorHandler) {
        this.errorHandler = Objects.requireNonNull(errorHandler);
    }

    @Override
    public void close() {
        if (closed.compareAndSet(false, true)) {
            try {
                socket.close();
            } catch (IOException exception) {
                reportError("Could not close whiteboard connection: " + exception.getMessage());
            }
        }
    }

    private void readMessages() {
        try {
            while (!closed.get()) {
                listener.accept(BoardProtocol.read(input));
            }
        } catch (EOFException exception) {
            if (!closed.get()) {
                reportError("The whiteboard host closed the connection.");
            }
        } catch (IOException exception) {
            if (!closed.get()) {
                reportError("Whiteboard connection failed: " + exception.getMessage());
            }
        } finally {
            close();
        }
    }

    private void reportError(String message) {
        errorHandler.accept(message);
    }
}
