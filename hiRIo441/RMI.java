package hiRIo441;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class RMI {
    public static void main(String[] args) {
        try {
            Registry registry = LocateRegistry.getRegistry("203.162.10.109", 1099);
            
            ObjectService service = (ObjectService) registry.lookup("RMIObjectService");
            
            String studentCode = "B22DCCN220"; 
            String qCode = "hiRIo441"; 

            BookX book = (BookX) service.requestObject(studentCode, qCode);
            System.out.println(book);
            enCode(book);
            System.out.println("Book Code: " + book.getCode());

            service.submitObject(studentCode, qCode, book);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void enCode(BookX book) {
       StringBuilder sb = new StringBuilder();
       String[] parts = book.getAuthor().split(" ");
       sb.append(parts[0].charAt(0));
       sb.append(parts[parts.length - 1].charAt(parts[parts.length - 1].length() - 1));

       sb.append(String.format("%02d", book.getYearPublished()).substring(2,4));
       sb.append(book.getGenre().length());
       sb.append(book.getTitle().length()%10);

       book.setCode(sb.toString());
    }
}
