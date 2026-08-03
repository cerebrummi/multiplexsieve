package multiplex_sieve.automatonP3;

import multiplex_sieve.datastructure.CellList;
import multiplex_sieve.entities.Cell;
import multiplex_sieve.enums.Symbol;

public class AutomatonP3
{
   private CellList tape;

   public void init()
   {
      tape = new CellList(new Cell(Symbol.U, 2));
   }
   
   public void step(int n, Symbol symbolRegisterE, int freezeStep)
   {
      if(n < freezeStep)
      {
         tape.shiftS();
      }
      else
      {
         tape.shiftSStar();
      }
      
      if(n < freezeStep)
      {
         tape.expandX3(n);
      }
      tape.filterF3(n);  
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
      return "AutomatonP3 [" + tape + "]";
   }
   
   public CellList getTape() // for JUnit
   {
      return tape;
   }
}
