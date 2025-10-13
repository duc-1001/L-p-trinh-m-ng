package WS5XL4Wq;

import java.util.*;

import javax.xml.crypto.Data;

import java.net.*;

public class UDP {
    public static void main(String[] args) {
        String serverHost = "203.162.10.109";
        int port = 2207;

        String studentCode = "B22DCCN220";
        String qCode = "WS5XL4Wq";

        DatagramSocket socket = null;
        try {
            socket = new DatagramSocket();
            InetAddress address = InetAddress.getByName(serverHost);

            //a
            String message = ";" + studentCode + ";" + qCode;
            byte[] sendData = message.getBytes();
            DatagramPacket sendPacket = new DatagramPacket(sendData, sendData.length, address, port);
            socket.send(sendPacket);
            System.out.println("Sent :" + message);

            //b
            byte[] receiveData = new byte[4096];
            DatagramPacket receivePacket= new DatagramPacket(receiveData, receiveData.length);
            socket.receive(receivePacket);
            String response = new String(receivePacket.getData(), 0, receivePacket.getLength()).trim();
            System.out.println("Received :" + response);

            String parts[] = response.split(";");
            String requestId = parts[0];
            String numberStr[] = parts[1].split(",");
            int numbers[] = new int[numberStr.length];
            for (int i = 0; i < numberStr.length; i++) {
                numbers[i] = Integer.parseInt(numberStr[i]);
            }

            //c
            int maxVal = numbers[0];
            int minVal = numbers[0];
            for (int num : numbers){
                if (num > maxVal) {
                    maxVal = num;
                }
                if (num < minVal) {
                    minVal = num;
                }
            }

            String resultMessage = requestId + ";" + maxVal + "," + minVal;
            sendData = resultMessage.getBytes();
            DatagramPacket resultPacket = new DatagramPacket(sendData, sendData.length, address, port);
            socket.send(resultPacket);
            System.out.println("Sent :" + resultMessage);

            socket.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
