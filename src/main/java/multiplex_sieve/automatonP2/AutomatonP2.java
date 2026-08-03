package multiplex_sieve.automatonP2;

import multiplex_sieve.datastructure.CellList;
import multiplex_sieve.entities.Cell;
import multiplex_sieve.enums.Symbol;

public class AutomatonP2
{
   private CellList tape;

   public void init()
   {
      tape = new CellList(new Cell(Symbol.U, 2));
   }

   public void step(int n, Symbol symbolRegisterE, int freezeStep)
   {
      if (n <= freezeStep)
      {
         tape.shiftS();
      }
      else
      {
         tape.shiftSStar();
      }

      if (n <= freezeStep && Symbol.F.equals(symbolRegisterE))
      { 
         tape.expandX2(n); 
      }

      if (Symbol.F.equals(symbolRegisterE))
      { 
         tape.filterF2(n); 
      }
   }

   public Symbol getFirstCellSymbol()
   {
      return tape.getFirstValue();
   }

   public int getFirstPunch()
   {
      return tape.getFirstPunch();
   }

   @Override
   public String toString()
   {
      return "AutomatonP2 [" + tape + "]";
   }

   public CellList getTape() // for JUnit
   {
      return tape;
   }

}
