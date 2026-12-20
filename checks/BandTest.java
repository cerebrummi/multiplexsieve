import multiplex_sieve.datastructure.CellList;
import multiplex_sieve.entities.Cell;
import multiplex_sieve.enums.Symbol;

public class BandTest {
    public static void main(String[] args) {
        CellList t = new CellList(new Cell(Symbol.L, 2));
        t.shiftS();
        t.expandX(2);
        t.filterF(2);
        assert t.toString().equals("Tape [L3|M4]");
        t.shiftS();
        t.expandX(3);
        t.filterF(3);
        assert t.toString().equals("Tape [M4|L5|M6|L7|M8|M9]");
        assert t.size()==6 && t.count(Symbol.M)==4;
        t.shiftSStar();
        t.shiftSStar();
        assert t.getFirstPunch()==2 && t.size()==4 && t.maxSize()==6;
        for(int i=0;i<4;i++) t.shiftSStar();
        assert t.size()==0;
        try { t.getFirstValue(); throw new AssertionError(); }
        catch(IllegalStateException expected) {}
        t.addCell(new Cell(Symbol.U, 10));
        t.filterF3(Integer.MAX_VALUE);
        assert t.getFirstPunch()==0;
        try { t.expandX3(2000); throw new AssertionError(); }
        catch(ArithmeticException expected) {}
        assert t.size()==1;
        System.out.println("PASS BandTest");
    }
}
