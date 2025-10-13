package TJkXvqEZ;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class RMI {

    private static byte[] XOR(byte[] string, byte[] key) {
        byte[] result = new byte[string.length];
        for (int i = 0; i < string.length; i++) {
            result[i] = (byte) (string[i] ^ key[i % key.length]);
        }
        return result;
    }

    public static void main(String[] args) throws Exception {
        Registry registry = LocateRegistry.getRegistry("203.162.10.109", 1099);

        CharacterService service = (CharacterService) registry.lookup("RMICharacterService");
        String studentCode = "B22DCCN220";
        String code = "TJkXvqEZ";
        String data = service.requestCharacter(studentCode, code);
        String[] parts = data.split(";");
        String key = parts[0];
        String string = parts[1];
        System.out.println(key + " " + string);

        byte[] result = XOR(string.getBytes(),key.getBytes());

        String encode = new String(result);
        System.out.println(encode);

        service.submitCharacter(studentCode, code, encode);
    }
}
