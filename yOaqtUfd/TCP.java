package yOaqtUfd;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class TCP {
    public static void main(String[] args) throws Exception {
        String serverName = "203.162.10.109";
        int port = 2208;

        Socket socket = new Socket(serverName, port);
        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        BufferedWriter out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));

        String messageCode = "B22DCCN220;yOaqtUfd";
        out.write(messageCode + "\n");
        out.flush();

        String line = in.readLine();
        System.out.println("Receive server: " + line);

        String[] parts = line.trim().split(",");
        List<String> result = new ArrayList<>();
        for (String part : parts) {
            if (part.contains(".edu")) {
                result.add(part);
            }
        }

        String response = String.join(",", result);
        out.write(response + "\n");
        out.flush();
        System.out.println("Send back: " + response);

        socket.close();
    }
}
