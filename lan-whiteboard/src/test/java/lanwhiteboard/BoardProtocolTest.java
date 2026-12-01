package lanwhiteboard;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BoardProtocolTest {
    @Test
    void roundTripsStrokeAndClearMessages() throws IOException {
        var buffer = new ByteArrayOutputStream();
        var output = new DataOutputStream(buffer);
        var stroke = new BoardMessage.Stroke(10, 20, 30, 40, 0x123456);
        BoardProtocol.write(output, stroke);
        BoardProtocol.write(output, new BoardMessage.Clear());

        var input = new DataInputStream(new ByteArrayInputStream(buffer.toByteArray()));
        assertEquals(stroke, BoardProtocol.read(input));
        assertEquals(new BoardMessage.Clear(), BoardProtocol.read(input));
    }

    @Test
    void rejectsOversizedAndMalformedMessages() throws IOException {
        var oversized = new ByteArrayOutputStream();
        new DataOutputStream(oversized).writeInt(129);
        assertThrows(IOException.class,
                () -> BoardProtocol.read(new DataInputStream(new ByteArrayInputStream(oversized.toByteArray()))));

        var malformed = new ByteArrayOutputStream();
        var output = new DataOutputStream(malformed);
        output.writeInt(3);
        output.write("BAD".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        assertThrows(IOException.class,
                () -> BoardProtocol.read(new DataInputStream(new ByteArrayInputStream(malformed.toByteArray()))));
    }

    @Test
    void rejectsDrawingValuesOutsideProtocolLimits() {
        assertThrows(IllegalArgumentException.class, () -> new BoardMessage.Stroke(-1, 0, 0, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new BoardMessage.Stroke(0, 0, 0, 0, 0x1000000));
    }
}
