package ErFXaEcA;

import java.math.BigInteger;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class UDP {
    public static void main(String[] args) throws Exception {
        String serverName = "203.162.10.109";
        int port = 2207;

        DatagramSocket socket = new DatagramSocket();
        InetAddress address = InetAddress.getByName(serverName);

        String mess = ";B22DCCN220;ErFXaEcA";
        DatagramPacket sendPacket = new DatagramPacket(mess.getBytes(), mess.length(), address, port);
        socket.send(sendPacket);

        byte[] receiveData = new byte[1024];
        DatagramPacket receivePacket = new DatagramPacket(receiveData, receiveData.length);
        socket.receive(receivePacket);
        String data = new String(receivePacket.getData(), 0, receivePacket.getLength());
        System.out.println("Receive :" + data);

        String[] parts = data.split(";");
        String requestId = parts[0];
        BigInteger a = new BigInteger(parts[1]);
        BigInteger b = new BigInteger(parts[2]);

        BigInteger sum = a.add(b);
        BigInteger sub = a.subtract(b);

        String result = requestId + ";" + sum + ',' + sub;
        System.out.println(result);
        sendPacket = new DatagramPacket(result.getBytes(), result.length(),address,port);
        socket.send(sendPacket);

        socket.close();
    }
}
