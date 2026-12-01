package lanwhiteboard;

import org.junit.jupiter.api.Test;

import java.net.InetAddress;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WhiteboardServerTest {
    @Test
    void relaysMessagesBetweenLoopbackClientAndServer() throws Exception {
        var received = new CountDownLatch(1);
        var actual = new AtomicReference<BoardMessage>();
        var expected = new BoardMessage.Stroke(1, 2, 3, 4, 0xABCDEF);

        try (var server = new WhiteboardServer(InetAddress.getLoopbackAddress(), 0)) {
            server.setListener(message -> {
                actual.set(message);
                received.countDown();
            });
            server.start();
            try (var client = new WhiteboardClient("127.0.0.1", server.port())) {
                client.start();
                client.send(expected);
                assertTrue(received.await(3, TimeUnit.SECONDS));
                assertEquals(expected, actual.get());
            }
        }
    }
}
