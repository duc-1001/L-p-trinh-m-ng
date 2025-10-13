package WSN01lxL;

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

        String mess = "B22DCCN220;WSN01lxL";
        os.write(mess.getBytes());
        os.flush();

        byte[] receiveData = new byte[1024];
        int read = is.read(receiveData);
        String data = new String(receiveData, 0, read);
        
        List<Integer> numList = new ArrayList<>();
        int sum = 0;
        for (String part : data.split(",")) {
            try {
                int num = Integer.parseInt(part);
                sum += num;
                numList.add(num);
            } catch (Exception e) {
                // TODO: handle exception
            }
        }
        float tb = (float) sum / numList.size();
        float target = 2 * tb;
        int a = 0, b = 0;
        System.out.println(target);
        float minSub = Float.MAX_VALUE;
        for (int i = 0; i < numList.size(); i++) {
            for (int j = i + 1; j < numList.size(); j++) {
                int x = numList.get(i) + numList.get(j);
                float diff = Math.abs(x - target);
                if (diff < minSub) {
                    minSub = diff;
                    a = numList.get(i);
                    b = numList.get(j);
                }
            }
        }
        int num1 = Math.min(a, b);
        int num2 = Math.max(a, b);
        mess = num1 + "," + num2;
        System.out.println(mess);
        os.write(mess.getBytes());
        socket.close();
    }
}
