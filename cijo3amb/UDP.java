package cijo3amb;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class UDP {
    public static void main(String[] args) throws Exception {
        String serverName = "203.162.10.109";
        int port = 2209;

        DatagramSocket socket = new DatagramSocket();
        InetAddress address = InetAddress.getByName(serverName);

        String mess = ";B22DCCN220;cijo3amb";
        DatagramPacket sendPacket = new DatagramPacket(mess.getBytes(), mess.length(), address, port);
        socket.send(sendPacket);

        byte[] receiveData = new byte[1024];
        DatagramPacket receivePacket = new DatagramPacket(receiveData, receiveData.length);
        socket.receive(receivePacket);

        byte[] data = receivePacket.getData();
        String requestId = new String(data, 0, 8);
        ByteArrayInputStream bais = new ByteArrayInputStream(data, 8, receivePacket.getLength() - 8);
        ObjectInputStream ois = new ObjectInputStream(bais);
        Student student = (Student) ois.readObject();
        student.setEmail(generateEmail(student.getName()));
        student.setName(formatName(student.getName()));
        System.out.println(requestId + " " + student);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        baos.write(requestId.getBytes());
        ObjectOutputStream oos = new ObjectOutputStream(baos);
        oos.writeObject(student);

        data = baos.toByteArray();
        sendPacket = new DatagramPacket(data,data.length,address,port);
        socket.send(sendPacket);

        socket.close();

    }

    private static String formatName(String name) {
        StringBuilder sb = new StringBuilder();
        String[] parts = name.split(" ");
        for (String part : parts) {
            part = part.toLowerCase();
            if (!part.isEmpty()) {
                part = part.substring(0, 1).toUpperCase() + part.substring(1);
            }
            System.out.println(part);
            sb.append(part).append(" ");
        }

        return sb.toString().trim();
    }

    private static String generateEmail(String name) {
        StringBuilder sb = new StringBuilder();
        String[] parts = name.toLowerCase().split(" ");
        sb.append(parts[parts.length - 1]);
        for (int i = 0; i < parts.length - 1; i++) {
            sb.append(parts[i].substring(0,1));
        }
        sb.append("@ptit.edu.vn");
        return sb.toString();
    }
}
