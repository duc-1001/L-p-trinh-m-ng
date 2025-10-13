package cJtBCe5u;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class RMI {

    public static byte[] xorBytes(byte[] data, byte[] byteKey) {
        byte[] result = new byte[data.length];
        for (int i = 0; i < data.length; i++) {
            result[i] = (byte) (data[i] ^ byteKey[i]);
        }
        return result;
    }

    public static void main(String[] args) throws Exception {
        Registry registry = LocateRegistry.getRegistry("203.162.10.109", 1099);

        ByteService service = (ByteService) registry.lookup("RMIByteService");
        byte[] data = service.requestData("B22DCCN220", "cJtBCe5u");

        String string = new String(data, 0, data.length);
        System.out.println(string);

        String key = "PTIT";
        byte[] keyBytes = key.getBytes();
        byte[] byteKey = new byte[data.length];
        for (int i = 0; i < data.length; i++) {
            byteKey[i] = keyBytes[i % keyBytes.length];
        }

        byte[] encrypted = xorBytes(data, byteKey);

        service.submitData("B22DCCN220", "cJtBCe5u", encrypted);
    }
}
