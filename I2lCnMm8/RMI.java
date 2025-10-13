package I2lCnMm8;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.ArrayList;
import java.util.List;

public class RMI {

    private static List<Integer> phanTichNT(int a){
        List<Integer> list = new ArrayList<>();
        for(int i=2;i*i<=a;i++){
            while(a%i==0){
                list.add(i);
                a/=i;
            }
        }
        if(a>1){
            list.add(a);
        }
        return list;
    }

    public static void main(String[] args) throws Exception {
        Registry registry = LocateRegistry.getRegistry("203.162.10.109", 1099);

        DataService service = (DataService) registry.lookup("RMIDataService");
        String studentCode = "B22DCCN220";
        String qCode = "I2lCnMm8";

        Object num = service.requestData(studentCode, qCode);
        System.out.println(num);
        List<Integer> results = phanTichNT((Integer) num);
        System.out.println(results);
        service.submitData(studentCode, qCode, results);
    }
}
