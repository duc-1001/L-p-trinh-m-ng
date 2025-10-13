package hYGH5oDW;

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

        String mess = ";B22DCCN220;hYGH5oDW";
        DatagramPacket sendPacket = new DatagramPacket(mess.getBytes(), mess.length(), address, port);
        socket.send(sendPacket);

        byte[] receiveData = new byte[1024];
        DatagramPacket receivePacket = new DatagramPacket(receiveData, receiveData.length);
        socket.receive(receivePacket);

        String requestId = new String(receivePacket.getData(), 0, 8);
        ByteArrayInputStream bais = new ByteArrayInputStream(receivePacket.getData(), 8, receivePacket.getLength() - 8);
        ObjectInputStream ois = new ObjectInputStream(bais);
        Employee employee = (Employee) ois.readObject();
        System.out.println(employee);
        employee.setName(formatName(employee.getName()));
        employee.setSalary(calculateSalary(employee.getSalary(), employee.getHireDate()));
        employee.setHireDate(formatHireDate(employee.getHireDate()));
        System.out.println(employee);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        baos.write(requestId.getBytes());
        ObjectOutputStream oos = new ObjectOutputStream(baos);
        oos.writeObject(employee);

        byte[] data = baos.toByteArray();
        sendPacket = new DatagramPacket(data, data.length,address,port);
        socket.send(sendPacket);

        socket.close();
    }

    private static String formatName(String title) {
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

    private static Double calculateSalary(double salary, String hireDate) {
        // hireDate: yyyy-mm-dd
        String[] parts = hireDate.split("-");
        int year = Integer.parseInt(parts[0]); // lấy năm tuyển dụng

        // tính tổng chữ số của year
        int s = 0;
        while (year > 0) {
            s += year % 10;
            year /= 10;
        }

        // cộng thêm s% của lương
        return salary + salary * s / 100.0;
    }

    private static String formatHireDate(String hireDate) {
        String[] parts = hireDate.split("-");
        if (parts.length < 2)
            return hireDate;
        return parts[2] + "/" + parts[1] + "/" + parts[0];
    }
}
