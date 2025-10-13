package qHi8Cw3v;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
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

        os.write("B22DCCN220;qHi8Cw3v\n".getBytes());
        os.flush();

        byte[] data = new byte[4096];
        int bytesRead = is.read(data);
        String receiveString = new String(data, 0, bytesRead);
        System.out.println(receiveString);
        String[] parts = receiveString.split("\\|");
        int sum = 0;
        for (String part : parts) {
            part = part.trim();
            if(part.isEmpty()) continue;
            try {
                int num = Integer.parseInt(part);
                sum += num;
            } catch (NumberFormatException e) {
                // TODO: handle exception
            }
        }
        String result = String.valueOf(sum);
        os.write(result.getBytes());

        socket.close();
    }
}
