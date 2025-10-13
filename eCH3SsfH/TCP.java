package eCH3SsfH;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class TCP {
    public static void main(String[] args) throws Exception {
        String serverName = "203.162.10.109";
        int port = 2206;

        Socket socket = new Socket(serverName, port);
        InputStream is = socket.getInputStream();
        OutputStream os = socket.getOutputStream();

        String mess = "B22DCCN220;eCH3SsfH";
        os.write(mess.getBytes());
        os.flush();

        byte[] receiveData = new byte[1024];
        int read = is.read(receiveData);
        String data = new String(receiveData, 0, read);
        int sum = 0;
        for (String part : data.split(",")) {
            try {
                int num = Integer.parseInt(part);
                if(checkNT(num)){
                    sum+=num;
                }
            } catch (NumberFormatException e) {
                // TODO: handle exception
            }
        }
        os.write(String.valueOf(sum).getBytes());
        os.flush();

        socket.close();
    }

    private static boolean checkNT(int a) {
        if (a < 2)
            return false;
        for (int i = 2; i <= Math.sqrt(a); i++) {
            if ((a % i) == 0)
                return false;
        }
        return true;
    }
}
