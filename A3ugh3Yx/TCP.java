package A3ugh3Yx;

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

        String mess = "B22DCCN220;A3ugh3Yx";
        os.write(mess.getBytes());
        os.flush();

        byte[] receiveData = new byte[1024];
        int read = is.read(receiveData);
        String data = new String(receiveData, 0, read);
        List<Integer> numList = new ArrayList<>();
        for (String part : data.split(",")) {
            try {
                int num = Integer.parseInt(part);
                numList.add(num);
            } catch (NumberFormatException e) {
                // TODO: handle exception
            }
        }
        int minDiff = Integer.MAX_VALUE;
        int x = 0;
        int sumLeft = 0;
        int sumRight = 0;
        for (int i = 0; i < numList.size(); i++) {
            int a=0,b=0;
            for(int j=0;j<i;j++){
                a+=numList.get(j);
            }
            for(int j=i+1;j<numList.size();j++){
                b+=numList.get(j);
            }

            if(Math.abs(a-b)<minDiff){
                minDiff = Math.abs(a-b);
                x = i;
                sumLeft = a;
                sumRight = b;
            }
        }
        mess = x + "," + sumLeft +","+sumRight+"," +Math.abs(sumLeft-sumRight);
        System.out.println(mess);
        os.write(mess.getBytes());
        os.flush();

        socket.close();
    }
}
