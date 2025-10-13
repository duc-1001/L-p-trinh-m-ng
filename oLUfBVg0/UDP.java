package oLUfBVg0;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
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

        String messCode = ";B22DCCN220;oLUfBVg0";
        DatagramPacket sendPacket = new DatagramPacket(messCode.getBytes(), messCode.length(), address, port);
        socket.send(sendPacket);

        byte[] receiveData = new byte[1024];
        DatagramPacket receivePacket = new DatagramPacket(receiveData, receiveData.length);
        socket.receive(receivePacket);

        byte[] data = receivePacket.getData();
        String requestId = new String(data, 0, 8);
        System.out.println("requestId: " + requestId);

        ByteArrayInputStream bais = new ByteArrayInputStream(data, 8, receivePacket.getLength() - 8);
        ObjectInputStream ois = new ObjectInputStream(bais);
        Customer customer = (Customer) ois.readObject();
        System.out.println("Receive from server: " + customer);
        customer.setUserName(username(customer.getName()));
        customer.setName(fixName(customer.getName()));
        customer.setDayOfBirth(formatBirth(customer.getDayOfBirth()));
        System.out.println("After fixed: " + customer);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        baos.write(requestId.getBytes());
        ObjectOutputStream oos = new ObjectOutputStream(baos);
        oos.writeObject(customer);
        oos.flush();

        byte[] sendBack = baos.toByteArray();
        sendPacket = new DatagramPacket(sendBack, sendBack.length, address, port);
        socket.send(sendPacket);

        socket.close();
    }

    private static String username(String name) {
        name = name.toLowerCase().trim();
        String[] parts = name.split(" ");
        StringBuilder sb = new StringBuilder();
        String lastName = parts[parts.length - 1];

        for (int i = 0; i < parts.length - 1; i++) {
            String word = parts[i];
            sb.append(word.substring(0, 1));
        }
        sb.append(lastName);
        return sb.toString();
    }

    private static String fixName(String wrongName) {
        String fullName = wrongName.trim().toLowerCase();
        String[] parts = fullName.split("\\s+");

        if (parts.length == 0)
            return "";

        String lastName = parts[parts.length - 1].toUpperCase(); // Tên cuối

        StringBuilder middleAndFirst = new StringBuilder();
        for (int i = 0; i < parts.length - 1; i++) {
            String word = parts[i];
            if (!word.isEmpty()) {
                middleAndFirst.append(Character.toUpperCase(word.charAt(0)))
                        .append(word.substring(1))
                        .append(" ");
            }
        }

        return lastName + ", " + middleAndFirst.toString().trim();
    }

    private static String formatBirth(String dayOfBirth) {
        String[] parts = dayOfBirth.split("-");
        if (parts.length != 3)
            return dayOfBirth;
        int month = Integer.parseInt(parts[0]);
        int day = Integer.parseInt(parts[1]);
        int year = Integer.parseInt(parts[2]);
        return String.format("%02d/%02d/%04d", day, month, year);
    }
}
