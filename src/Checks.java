import java.math.BigDecimal;
import java.util.concurrent.*;
import java.util.*;

public class Checks {
    static void check(boolean ok, String label) {
        if (!ok) throw new AssertionError(label);
    }
    public static void main(String[] args) throws Exception {
        int[] extras = {0,1,1,2,2,3,3};
        for (int i=0; i<extras.length; i++)
            check(Rules.assess(i,0,BigDecimal.TEN).extra()==extras[i],"count "+i);
        System.out.println("PASS | previous counts 0 through 6");
        int[] points = {0,2,3,5,6,8,9};
        int[] rates = {0,0,10,10,20,20,30};
        String[] bands = {"Safe","Safe","Caution","Caution","High Risk","High Risk","Critical"};
        for (int i=0; i<points.length; i++) {
            var r = Rules.assess(0,points[i],new BigDecimal("100.000"));
            check(r.percent()==rates[i] && r.status().equals(bands[i])
                    && r.amount().intValueExact()==100+rates[i],"points "+points[i]);
        }
        check(Rules.assess(1,2,new BigDecimal("1.005")).amount()
                .equals(new BigDecimal("1.106")),"rounding");
        System.out.println("PASS | totals 0, 2, 3, 5, 6, 8, 9 and rounding");
        // Each case crosses a real socket and uses the seeded H2 database.
        String[][] cases = {
            {"L101","V02","Safe","15.000","No Further Action Required"},
            {"L102","V02","Caution","16.500","Mandatory Meeting for one hour counselling"},
            {"L104","V03","High Risk","30.000","Mandatory Road Safety Training Recommended"},
            {"L106","V04","Critical","65.000","Refer for Legal Review (One-Day Jail Detention)"}};
        try (var pool = Executors.newFixedThreadPool(4)) {
            List<Future<String>> replies = new ArrayList<>();
            for (String[] c : cases) replies.add(pool.submit(() -> Client.request(c[0],c[1])));
            for (int i=0;i<cases.length;i++) {
                String[] c = cases[i];
                String s = replies.get(i).get();
                check(s.contains("status: "+c[2]) && s.contains("amount: OMR "+c[3])
                        && s.endsWith(c[4]),s);
                System.out.println("PASS | "+c[0]+" "+c[1]+" | "+c[2]+" | OMR "+c[3]);
            }
        }
        for (String[] c : new String[][]{{"L999","V01","Driver not found"},
                {"L101","V99","Violation not found"},{"!","V02","License must"},
                {"L101","","Code must"}}) {
            String reply = Client.request(c[0],c[1]);
            check(reply.startsWith("ERROR: "+c[2]),reply);
            System.out.println("PASS | "+reply);
        }
    }
}
