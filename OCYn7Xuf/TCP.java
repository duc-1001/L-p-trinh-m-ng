package OCYn7Xuf;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class TCP {
    public static void main(String[] args) throws Exception {
        String serverName = "203.162.10.109";
        int port = 2209;

        Socket socket = new Socket(serverName, port);
        ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream());
        ObjectInputStream ois = new ObjectInputStream(socket.getInputStream());

        oos.writeObject("B22DCCN220;0CYn7Xuf");
        oos.flush();
        Product product = (Product) ois.readObject();
        product.setDiscount(caculerDiscount(product.getPrice()));
        System.out.println(product);

        oos.writeObject(product);

        socket.close();
    }

    private static int caculerDiscount(double price) {
        int x = (int) price;
        int s = 0;
        while (x > 0) {
            s += x % 10;
            x = x / 10;
        }
        return s;
    }
}
