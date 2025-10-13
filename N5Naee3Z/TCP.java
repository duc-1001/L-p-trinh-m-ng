package N5Naee3Z;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class TCP {
    public static void main(String[] args) throws Exception {
        String serverName = "203.162.10.109";
        int port = 2207;

        Socket socket = new Socket(serverName, port);
        DataInputStream dis = new DataInputStream(socket.getInputStream());
        DataOutputStream dos = new DataOutputStream(socket.getOutputStream());

        dos.writeUTF("B22DCCN220;N5Naee3Z");
        dos.flush();

        int k = dis.readInt();
        System.err.println(k);
        String data = dis.readUTF();
        String[] parts = data.split(",");
        System.out.println(parts);
        List<String> strings = new ArrayList<>();
        int turn = (int) parts.length / k + 1;
        for (int i = 1; i <= turn; i++) {
            int x = Math.min(i * k, parts.length);
            for (int j = x - 1; j >= (i - 1) * k; j--) {
                strings.add(parts[j]);
            }
        }
        String mess = String.join(",", strings);
        System.out.println(mess);
        dos.writeUTF(mess);
        dos.flush();
        socket.close();
    }
}
