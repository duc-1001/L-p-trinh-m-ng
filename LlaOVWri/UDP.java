package LlaOVWri;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class UDP {
    public static void main(String[] args) throws Exception {
        String serverName = "203.162.10.109";
        int port = 2208;

        DatagramSocket socket = new DatagramSocket();
        InetAddress address = InetAddress.getByName(serverName);

        byte[] messageCode = ";B22DCCN220;LlaOVWri".getBytes();
        DatagramPacket sendData = new DatagramPacket(messageCode, messageCode.length, address, port);
        socket.send(sendData);

        byte[] receiveData = new byte[1204];
        DatagramPacket receivePacket = new DatagramPacket(receiveData, receiveData.length);
        socket.receive(receivePacket);

        String data = new String(receivePacket.getData(), 0, receivePacket.getLength());
        String code = data.split(";")[0];
        String string = data.split(";")[1];
        string = formatString(string);
        string = code + ";" + string;
        sendData = new DatagramPacket(string.getBytes(), string.length(), address, port);
        socket.send(sendData);

        socket.close();
    }

    private static String formatString(String s) {
        StringBuilder sb = new StringBuilder();
        String[] parts = s.trim().split(" ");
        for (String part : parts) {
            part = part.toLowerCase();
            if (!part.isEmpty()) {
                part = part.substring(0, 1).toUpperCase() + part.substring(1);
            }
            sb.append(part).append(" ");
        }
        return sb.toString().trim();
    }
}
