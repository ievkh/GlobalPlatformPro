package pro.javacard.gptool;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.HexFormat;

public class TcpApduTransport implements AutoCloseable {

    private final String host;
    private final int port;

    private Socket socket;
    private DataInputStream in;
    private DataOutputStream out;

    public TcpApduTransport(String host, int port) {

        this.host = host;
        this.port = port;
    }

    public synchronized void connect() throws IOException {

        if (socket != null && socket.isConnected() && !socket.isClosed()) {
            return;
        }

        socket = new Socket(host, port);

        socket.setTcpNoDelay(true);
        socket.setKeepAlive(true);

        out = new DataOutputStream(socket.getOutputStream());
        in = new DataInputStream(socket.getInputStream());
    }

    public synchronized byte[] exchange(byte[] apdu) throws Exception {

        connect();

        out.writeInt(apdu.length);
        out.write(apdu);
        out.flush();

        int len = in.readInt();

        byte[] response = new byte[len];

        in.readFully(response);

        return response;
    }

    @Override
    public synchronized void close() {

        try {
            if (in != null) {
                in.close();
            }
        } catch (Exception ignored) {}

        try {
            if (out != null) {
                out.close();
            }
        } catch (Exception ignored) {}

        try {
            if (socket != null) {
                socket.close();
            }
        } catch (Exception ignored) {}

        socket = null;
        in = null;
        out = null;
    }
}
