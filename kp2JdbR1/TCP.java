package kp2JdbR1;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;

public class TCP {
    public static void main(String[] args) throws Exception {
        String serverName = "203.162.10.109";
        int port = 2208;

        Socket socket = new Socket(serverName, port);
        BufferedReader br = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));

        bw.write("B22DCCN220;kp2JdbR1\n");
        bw.flush();

        String data = br.readLine();
        System.out.println(data);
        String[] part = data.split(" ");
        for(int i=0;i<part.length;i++){
            String x = new StringBuilder(part[i]).reverse().toString();
            part[i] = encodeRLE(x);
        }
        String result = String.join(" ", part);

        bw.write(result+"\n");
        bw.flush();
        socket.close();
    }

    private static String encodeRLE(String word) {
        StringBuilder sb = new StringBuilder();
        int count = 1;
        for (int i = 1; i <= word.length(); i++) {
            if (i < word.length() && word.charAt(i) == word.charAt(i - 1)) {
                count++;
            } else {
                sb.append(word.charAt(i - 1));
                if (count > 1)
                    sb.append(count);
                count = 1;
            }
        }
        return sb.toString();
    }   
}
