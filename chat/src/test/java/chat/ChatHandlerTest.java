package chat;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.FutureTask;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class ChatHandlerTest {
    @Test
    void createsHandlerForConnectedSocket() throws Exception {
        try (ServerSocket serverSocket = new ServerSocket(0);
             Socket clientSocket = new Socket("127.0.0.1", serverSocket.getLocalPort())) {
            FutureTask<Socket> acceptTask = new FutureTask<>(serverSocket::accept);
            Thread.ofVirtual().start(acceptTask);
            try (Socket serverSocketToPeer = acceptTask.get()) {
                ChatHandler handler = new ChatHandler(serverSocketToPeer);
                assertNotNull(handler);
            }
        }
    }
}
