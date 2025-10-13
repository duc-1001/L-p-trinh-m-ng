package vzbSGdIV;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class UDPClient {
    public static void main(String[] args) throws Exception {
        String serverName = "203.162.10.109";
        int port = 2209;

        DatagramSocket socket = new DatagramSocket();
        InetAddress address = InetAddress.getByName(serverName);

        // a. Gửi chuỗi ";studentCode;qCode"
        String mess = ";B22DCCN220;vzbSGdIV";
        DatagramPacket sendPacket = new DatagramPacket(mess.getBytes(), mess.length(), address, port);
        socket.send(sendPacket);

        // b. Nhận phản hồi từ server
        byte[] receiveData = new byte[4096];
        DatagramPacket receivePacket = new DatagramPacket(receiveData, receiveData.length);
        socket.receive(receivePacket);

        String requestId = new String(receivePacket.getData(), 0, 8).trim();

        ByteArrayInputStream bais = new ByteArrayInputStream(receivePacket.getData(), 8, receivePacket.getLength() - 8);
        ObjectInputStream ois = new ObjectInputStream(bais);
        Book book = (Book) ois.readObject();

        System.out.println("Book after formatting: " + book);
        // c. Chuẩn hóa dữ liệu
        book.setTitle(formatTitle(book.getTitle()));
        book.setAuthor(formatAuthor(formatTitle(book.getAuthor())));
        book.setIsbn(formatISBN(book.getIsbn()));
        book.setPublishDate(formatPublishDate(book.getPublishDate()));

        System.out.println("Book after formatting: " + book);

        // d. Gửi lại đối tượng chuẩn hóa về server
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        baos.write(requestId.getBytes());
        ObjectOutputStream oos = new ObjectOutputStream(baos);
        oos.writeObject(book);

        byte[] sendData = baos.toByteArray();
        sendPacket = new DatagramPacket(sendData, sendData.length, address, port);
        socket.send(sendPacket);

        socket.close();
    }

    private static String formatTitle(String title) {
        StringBuilder sb = new StringBuilder();
        for (String part : title.trim().split("\\s+")) {
            if (!part.isEmpty()) {
                part = part.toLowerCase();
                sb.append(Character.toUpperCase(part.charAt(0)))
                        .append(part.substring(1))
                        .append(" ");
            }
        }
        return sb.toString().trim();
    }

    private static String formatAuthor(String author) {
        String[] parts = author.trim().split("\\s+");
        if (parts.length == 1)
            return parts[0];
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i < parts.length; i++) {
            sb.append(parts[i]).append(" ");
        }
        return parts[0].toUpperCase() + ", " + sb.toString().trim();
    }

    private static String formatISBN(String isbn) {
        if (isbn == null || isbn.length() != 13)
            return isbn;
        return isbn.substring(0, 3) + "-" +
                isbn.substring(3, 4) + "-" +
                isbn.substring(4, 6) + "-" +
                isbn.substring(6, 12) + "-" +
                isbn.substring(12);
    }

    private static String formatPublishDate(String publishDate) {
        String[] parts = publishDate.split("-");
        if (parts.length < 2)
            return publishDate;
        return parts[1] + "/" + parts[0];
    }
}
