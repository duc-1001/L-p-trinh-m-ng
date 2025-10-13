package LPchnzOd;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.DataInputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.lang.reflect.Array;
import java.net.Socket;
import java.util.Arrays;
import java.util.Collections;

public class TCP {
    public static void main(String[] args) throws Exception {
        String serverName = "203.162.10.109";
        int port = 2208;

        Socket socket = new Socket(serverName, port);
        BufferedReader br = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));

        bw.write("B22DCCN220;LPchnzOd\n");
        bw.flush();

        String data = br.readLine();
        String[] words = data.split(" ");
        Arrays.sort(words,(a,b)->Integer.compare(a.length(), b.length()));
        String mess = String.join(", ",words);
        bw.write(mess+"\n");
        bw.flush();
        socket.close();
    }
}
