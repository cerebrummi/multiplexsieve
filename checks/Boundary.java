import multiplex_sieve.MultiplexSieve;
import multiplex_sieve.automatonP2.AutomatonP2;
import multiplex_sieve.enums.Symbol;

public class Boundary {
    public static void main(String[] args) {
        MultiplexSieve s=new MultiplexSieve();
        s.initStep();
        s.steps(127,127,127,127,20,7,6);
        String[] small=Verify.linkedOutput(), actual=s.getRegisterData().split("\n");
        for(int i=1;i<128;i++) if(!actual[i].equals(small[i]))
            throw new AssertionError(i+1);
        System.out.println("PASS default freezes 20/7/6 vs smaller tapes through 128");
        System.out.println(s.getTapeData());
        AutomatonP2 sq=new AutomatonP2();
        sq.init();
        for(int n=2;n<=40;n++){
            int count=0;
            for(int d:new int[]{2,3,5,6}) if(n%(d*d)==0) count++;
            if(sq.getFirstPunch()!=count){
                if(n!=40) throw new AssertionError(n);
                System.out.println("Expected stale P2 head with freeze 3 at 40, after valid endpoint 39");
                return;
            }
            sq.step(n,sq.getFirstCellSymbol()==Symbol.U?Symbol.F:Symbol.S,3);
        }
        throw new AssertionError("No stale head detected");
    }
}
