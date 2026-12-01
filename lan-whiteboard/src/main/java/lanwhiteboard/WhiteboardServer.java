package lanwhiteboard;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

public final class WhiteboardServer implements WhiteboardConnection {
    private static final int MAX_CLIENTS = 16;
    private static final int MAX_HISTORY = 10_000;

    private final ServerSocket serverSocket;
    private final Object stateLock = new Object();
    private final Set<ClientPeer> clients = new HashSet<>();
    private final List<BoardMessage> history = new ArrayList<>();
    private final AtomicBoolean started = new AtomicBoolean();
    private final AtomicBoolean closed = new AtomicBoolean();
    private volatile Consumer<BoardMessage> listener = ignored -> {
    };
    private volatile Consumer<String> errorHandler = ignored -> {
    };

    public WhiteboardServer(InetAddress bindAddress, int port) throws IOException {
        Objects.requireNonNull(bindAddress);
        if (port < 0 || port > 65535) {
            throw new IllegalArgumentException("Port must be between 0 and 65535");
        }
        serverSocket = new ServerSocket();
        serverSocket.setReuseAddress(true);
        serverSocket.bind(new InetSocketAddress(bindAddress, port), MAX_CLIENTS);
    }

    public int port() {
        return serverSocket.getLocalPort();
    }

    @Override
    public void start() {
        if (closed.get() || !started.compareAndSet(false, true)) {
            throw new IllegalStateException("Whiteboard server cannot be started");
        }
        Thread.startVirtualThread(this::acceptClients);
    }

    @Override
    public void send(BoardMessage message) {
        publish(Objects.requireNonNull(message));
    }

    @Override
    public void setListener(Consumer<BoardMessage> listener) {
        this.listener = Objects.requireNonNull(listener);
        synchronized (stateLock) {
            history.forEach(listener);
        }
    }

    @Override
    public void setErrorHandler(Consumer<String> errorHandler) {
        this.errorHandler = Objects.requireNonNull(errorHandler);
    }

    @Override
    public void close() {
        if (!closed.compareAndSet(false, true)) {
            return;
        }
        try {
            serverSocket.close();
        } catch (IOException exception) {
            reportError("Could not close whiteboard server: " + exception.getMessage());
        }
        List<ClientPeer> connectedClients;
        synchronized (stateLock) {
            connectedClients = List.copyOf(clients);
            clients.clear();
        }
        connectedClients.forEach(ClientPeer::close);
    }

    private void acceptClients() {
        while (!closed.get()) {
            try {
                Socket socket = serverSocket.accept();
                socket.setTcpNoDelay(true);
                ClientPeer peer = new ClientPeer(socket);
                synchronized (stateLock) {
                    if (clients.size() >= MAX_CLIENTS) {
                        peer.close();
                        continue;
                    }
                    try {
                        history.forEach(message -> sendHistory(peer, message));
                    } catch (PeerWriteException exception) {
                        peer.close();
                        reportError("Could not initialize a whiteboard client: "
                                + exception.getCause().getMessage());
                        continue;
                    }
                    clients.add(peer);
                }
                Thread.startVirtualThread(() -> readMessages(peer));
            } catch (IOException exception) {
                if (!closed.get()) {
                    reportError("Whiteboard server failed: " + exception.getMessage());
                }
                return;
            }
        }
    }

    private void readMessages(ClientPeer peer) {
        try {
            while (!closed.get()) {
                publish(BoardProtocol.read(peer.input));
            }
        } catch (EOFException exception) {
            if (!closed.get()) {
                reportError("A whiteboard client disconnected.");
            }
        } catch (IOException exception) {
            if (!closed.get()) {
                reportError("Whiteboard client was disconnected: " + exception.getMessage());
            }
        } finally {
            synchronized (stateLock) {
                clients.remove(peer);
            }
            peer.close();
        }
    }

    private void publish(BoardMessage message) {
        synchronized (stateLock) {
            if (message instanceof BoardMessage.Clear) {
                history.clear();
            }
            history.add(message);
            if (history.size() > MAX_HISTORY) {
                history.removeFirst();
            }

            var iterator = clients.iterator();
            while (iterator.hasNext()) {
                ClientPeer peer = iterator.next();
                try {
                    peer.send(message);
                } catch (IOException exception) {
                    iterator.remove();
                    peer.close();
                    reportError("A whiteboard client was removed: " + exception.getMessage());
                }
            }
            listener.accept(message);
        }
    }

    private static void sendHistory(ClientPeer peer, BoardMessage message) {
        try {
            peer.send(message);
        } catch (IOException exception) {
            throw new PeerWriteException(exception);
        }
    }

    private void reportError(String message) {
        errorHandler.accept(message);
    }

    private static final class ClientPeer {
        private final Socket socket;
        private final DataInputStream input;
        private final DataOutputStream output;

        private ClientPeer(Socket socket) throws IOException {
            this.socket = socket;
            input = new DataInputStream(socket.getInputStream());
            output = new DataOutputStream(socket.getOutputStream());
        }

        private synchronized void send(BoardMessage message) throws IOException {
            BoardProtocol.write(output, message);
        }

        private void close() {
            try {
                socket.close();
            } catch (IOException ignored) {
                // Closing an already disconnected peer is best-effort cleanup.
            }
        }
    }

    private static final class PeerWriteException extends RuntimeException {
        private PeerWriteException(IOException cause) {
            super(cause);
        }
    }
}
