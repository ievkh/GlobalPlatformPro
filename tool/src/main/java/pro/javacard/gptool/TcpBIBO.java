package pro.javacard.gptool;

import apdu4j.core.BIBO;
import apdu4j.core.BIBOException;
import java.util.HexFormat;

public final class TcpBIBO implements BIBO {

    private static final HexFormat HEX = HexFormat.of();

    private final TcpApduTransport transport;

    public TcpBIBO(String host, int port) {
        this.transport = new TcpApduTransport(host, port);
    }

    @Override
    public byte[] transceive(byte[] command) throws BIBOException {

        try {

            //            System.out.println(
            //                    ">> " + HEX.formatHex(command));

            byte[] response = transport.exchange(command);

            //            System.out.println(
            //                    "<< " + HEX.formatHex(response));

            return response;

        } catch (Exception e) {

            throw new BIBOException("TCP APDU exchange failed", e);
        }
    }

    @Override
    public void close() {
        transport.close();
    }
}
