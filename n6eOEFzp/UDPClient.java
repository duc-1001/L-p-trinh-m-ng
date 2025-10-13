package n6eOEFzp;

import java.io.*;
import java.net.*;

public class UDPClient {
    public static void main(String[] args) {
        String serverHost = "203.162.10.109";
        int port = 2209;

        String studentCode = "B22DCCN220";   // đổi thành mã sinh viên của bạn
        String qCode = "n6eOEFzp";           // mã câu hỏi

        try (DatagramSocket socket = new DatagramSocket()) {
            InetAddress address = InetAddress.getByName(serverHost);

            // 1. Gửi request tới server
            String message = ";" + studentCode + ";" + qCode;
            byte[] sendData = message.getBytes();
            DatagramPacket sendPacket = new DatagramPacket(sendData, sendData.length, address, port);
            socket.send(sendPacket);

            System.out.println(sendPacket.getData());

            // 2. Nhận gói tin chứa requestId + Product
            byte[] receiveData = new byte[4096];
            DatagramPacket receivePacket = new DatagramPacket(receiveData, receiveData.length);
            socket.receive(receivePacket);

            byte[] data = receivePacket.getData();
            String requestId = new String(data, 0, 8); // lấy 8 byte đầu
            System.out.println("RequestId: " + requestId);

            ByteArrayInputStream bais = new ByteArrayInputStream(data, 8, receivePacket.getLength() - 8);
            ObjectInputStream ois = new ObjectInputStream(bais);
            Product p = (Product) ois.readObject();
            System.out.println("Receive server: " + p);

            p.setName(fixName(p.getName()));
            p.setQuantity(fixQuantity(p.getQuantity()));
            System.out.println("After fixed: " + p);

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            baos.write(requestId.getBytes()); 
            ObjectOutputStream oos = new ObjectOutputStream(baos);
            oos.writeObject(p);
            oos.flush();

            byte[] sendBack = baos.toByteArray();
            DatagramPacket packetBack = new DatagramPacket(sendBack, sendBack.length, address, port);
            socket.send(packetBack);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static String fixName(String wrongName) {
        String[] parts = wrongName.trim().split("\\s+");
        if (parts.length < 2) return wrongName;
        String tmp = parts[0];
        parts[0] = parts[parts.length - 1];
        parts[parts.length - 1] = tmp;
        return String.join(" ", parts);
    }

    private static int fixQuantity(int wrongQuantity) {
        String s = String.valueOf(wrongQuantity);
        return Integer.parseInt(new StringBuilder(s).reverse().toString());
    }
}
