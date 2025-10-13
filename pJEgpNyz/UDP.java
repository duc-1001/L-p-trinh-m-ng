package pJEgpNyz;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.List;

public class UDP {
    public static void main(String[] args) throws IOException {
        String serverName = "203.162.10.109";
        int port = 2207;

        DatagramSocket socket = new DatagramSocket();
        InetAddress address = InetAddress.getByName(serverName);

        String mess = ";B22DCCN220;pJEgpNyz";
        DatagramPacket sendPacket = new DatagramPacket(mess.getBytes(), mess.length(), address, port);
        socket.send(sendPacket);

        byte[] receiveData = new byte[1024];
        DatagramPacket receivePacket = new DatagramPacket(receiveData, receiveData.length);
        socket.receive(receivePacket);

        byte[] data = receivePacket.getData();
        String receiveString = new String(data, 0, receivePacket.getLength());
        System.out.println(receiveString);
        String[] parts = receiveString.split(";");
        String requestId = parts[0];
        String[] numberStrings = parts[1].split(",");
        List<Integer> numbers = new ArrayList<>();
        for (String x : numberStrings) {
            try {
                Integer num = Integer.parseInt(x);
                numbers.add(num);
            } catch (NumberFormatException e) {
                // TODO: handle exception
            }
        }
        numbers.sort(Integer::compareTo);
        System.out.println(numbers);
        mess = requestId + ";" + String.valueOf(numbers.get(numbers.size() - 2)) + "," + numbers.get(1);
        System.out.println(mess);
        sendPacket = new DatagramPacket(mess.getBytes(), mess.length(), address, port);
        socket.send(sendPacket);

        socket.close();
    }
}
