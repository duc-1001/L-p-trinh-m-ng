package XgIud3FI;

import java.lang.reflect.Array;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.*;

public class UDP {
    public static void main(String[] args) throws Exception {
        String serverName = "203.162.10.109";
        int port = 2208;

        DatagramSocket socket = new DatagramSocket();
        InetAddress address = InetAddress.getByName(serverName);

        String mess = ";B22DCCN220;XgIud3FI";
        DatagramPacket sendPacket = new DatagramPacket(mess.getBytes(),mess.length(),address,port);
        socket.send(sendPacket);

        byte[] receiveData = new byte[1024];
        DatagramPacket receivePacket = new DatagramPacket(receiveData, receiveData.length);
        socket.receive(receivePacket);
        String data = new String(receivePacket.getData(),0,receivePacket.getLength());
        
        System.out.println(data);
        String[] parts = data.split(";");
        String requestId = parts[0];
        String text = parts[1];

        String[] words = text.split(" ");
        Arrays.sort(words,Collections.reverseOrder(String.CASE_INSENSITIVE_ORDER));
        String result = requestId + ";"+String.join(",",words);
        System.out.println(result);

        sendPacket = new DatagramPacket(result.getBytes(), result.length(),address,port);
        socket.send(sendPacket);

        socket.close();
    }
}
