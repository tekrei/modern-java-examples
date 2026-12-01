package lanwhiteboard;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

final class BoardProtocol {
    private static final int MAX_MESSAGE_BYTES = 128;

    private BoardProtocol() {
    }

    static void write(DataOutputStream output, BoardMessage message) throws IOException {
        String encoded = switch (message) {
            case BoardMessage.Clear ignored -> "C";
            case BoardMessage.Stroke stroke -> "D|" + stroke.x1() + "|" + stroke.y1()
                    + "|" + stroke.x2() + "|" + stroke.y2() + "|" + stroke.rgb();
        };
        byte[] payload = encoded.getBytes(StandardCharsets.UTF_8);
        if (payload.length > MAX_MESSAGE_BYTES) {
            throw new IOException("Whiteboard message exceeds the size limit");
        }
        output.writeInt(payload.length);
        output.write(payload);
        output.flush();
    }

    static BoardMessage read(DataInputStream input) throws IOException {
        int length = input.readInt();
        if (length < 1 || length > MAX_MESSAGE_BYTES) {
            throw new IOException("Invalid whiteboard message size: " + length);
        }
        byte[] payload = input.readNBytes(length);
        if (payload.length != length) {
            throw new EOFException("Incomplete whiteboard message");
        }
        return decode(new String(payload, StandardCharsets.UTF_8));
    }

    private static BoardMessage decode(String encoded) throws IOException {
        if (encoded.equals("C")) {
            return new BoardMessage.Clear();
        }
        String[] parts = encoded.split("\\|", -1);
        if (parts.length != 6 || !parts[0].equals("D")) {
            throw new IOException("Unknown whiteboard message");
        }
        try {
            return new BoardMessage.Stroke(
                    Integer.parseInt(parts[1]),
                    Integer.parseInt(parts[2]),
                    Integer.parseInt(parts[3]),
                    Integer.parseInt(parts[4]),
                    Integer.parseInt(parts[5])
            );
        } catch (IllegalArgumentException exception) {
            throw new IOException("Invalid whiteboard drawing message", exception);
        }
    }
}
