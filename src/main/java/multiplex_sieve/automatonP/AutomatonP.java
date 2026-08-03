package multiplex_sieve.automatonP;

import multiplex_sieve.datastructure.CellList;
import multiplex_sieve.entities.Cell;
import multiplex_sieve.enums.Symbol;

public class AutomatonP
{
   private CellList tape;
   
   public void init()
   {
      tape = new CellList(new Cell(Symbol.L, 2));
   }
   
   public void step(int n, Symbol symbolRegisterE, int freezeStep)
   {
      if(n <= freezeStep)
      {
         tape.shiftS();
      }
      else
      {
         tape.shiftSStar();
      }
      
      if(n <= freezeStep && Symbol.P.equals(symbolRegisterE))
      {
         tape.expandX(n);
      }
      
      if(Symbol.P.equals(symbolRegisterE))
      {
         tape.filterF(n);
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
      return "AutomatonP [" + tape + "]";
   }
   
   public CellList getTape() // for JUnit
   {
      return tape;
   }
}
