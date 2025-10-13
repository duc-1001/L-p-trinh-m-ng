package O7Ie6jvr;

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
        DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
        DataInputStream dis = new DataInputStream(socket.getInputStream());

        String mess = "B22DCCN220;07Ie6jvr";
        dos.writeUTF(mess);
        dos.flush();

        String data = dis.readUTF();
        List<Integer> numIntegers = new ArrayList<>();
        for (String part : data.split(",")) {
            try {
                int num = Integer.parseInt(part);
                numIntegers.add(num);
            } catch (NumberFormatException e) {
                // TODO: handle exception
            }
        }
        int turns = 0;
        int variation = 0;
        if (numIntegers.size() > 1) {
            int check = numIntegers.get(1) - numIntegers.get(0) >= 0 ? 1 : -1;
            variation += Math.abs(numIntegers.get(1) - numIntegers.get(0));
            for (int i = 1; i < numIntegers.size() - 1; i++) {
                int a = numIntegers.get(i);
                int b = numIntegers.get(i + 1);
                int c = b - a;
                if (check == 1 && c < 0) {
                    turns++;
                    check = -1;
                }
                if (check == -1 && c > 0) {
                    turns++;
                    check = 1;
                }
                variation += Math.abs(c);
            }
        }
        System.out.println(turns + ";" + variation);
        dos.writeInt(turns);
        dos.writeInt(variation);
        dos.flush();

        socket.close();
    }
}
