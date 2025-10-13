package XpojThgH;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class TCP {
    public static void main(String[] args) throws Exception {
        String serverName = "203.162.10.109";
        int port = 2209;

        Socket socket = new Socket(serverName, port);
        ObjectInputStream ois = new ObjectInputStream(socket.getInputStream());
        ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream());

        oos.writeObject("B22DCCN220;XpojThgH");
        oos.flush();

        Address address = (Address) ois.readObject();
        System.out.println(address);
        address.setAddressLine(formatAddress(address.getAddressLine()));
        address.setPostalCode(address.getPostalCode().replaceAll("[^0-9-]", ""));
        System.out.println(address);

        oos.writeObject(address);

        socket.close();
    }

    private static String formatAddress(String address) {
        StringBuilder sb = new StringBuilder();
        String[] parts = address.replaceAll("[^0-9a-zA-z ]", "").split(" ");
        for (String part : parts) {
            if (!part.matches(".*\\d.*")) {
                part = part.toLowerCase();
                if (!part.isEmpty()) {
                    part = part.substring(0, 1).toUpperCase() + part.substring(1);
                }
            } 
            sb.append(part).append(" ");
        }
        return sb.toString().trim();
    }
}
