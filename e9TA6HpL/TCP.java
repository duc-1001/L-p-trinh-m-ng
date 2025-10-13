package e9TA6HpL;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.Socket;

public class TCP {
    public static void main(String[] args) throws Exception {
        String serverName = "203.162.10.109";
        int port = 2207;

        Socket socket = new Socket(serverName,port);
        DataInputStream dis = new DataInputStream(socket.getInputStream());
        DataOutputStream dos = new DataOutputStream(socket.getOutputStream());

        dos.writeUTF("B22DCCN220;e9TA6HpL");

        int a = dis.readInt();
        int b = dis.readInt();

        dos.writeInt(a+b);
        dos.writeInt(a*b);

        socket.close();
    }
}
