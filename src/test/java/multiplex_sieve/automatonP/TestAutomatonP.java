package multiplex_sieve.automatonP;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import multiplex_sieve.datastructure.CellList;
import multiplex_sieve.entities.Cell;
import multiplex_sieve.enums.Symbol;

class TestAutomatonP
{

   @Test
   void testInit()
   {
      AutomatonP automaton = new AutomatonP();
      automaton.init();

      assertEquals(Symbol.L, automaton.getFirstCellSymbol());
   }

//   @Test
//   void testPrime2()
//   {
//      AutomatonP automaton = new AutomatonP();
//      automaton.init();
//
//      automaton.step(2, Symbol.P);
//
//      assertEquals("AutomatonP [Tape [L3|M4]]", automaton.toString());
//   }
//
//   @Test
//   void testPrime3()
//   {
//      AutomatonP automaton = new AutomatonP();
//      automaton.init();
//
//      automaton.step(2, Symbol.P);
//      automaton.step(3, Symbol.P);
//
//      assertEquals("AutomatonP [Tape [M4|L5|M6|L7|M8|M9]]",
//            automaton.toString());
//   }

//   @Test
//   void testComposite4()
//   {
//
//      AutomatonP automaton = new AutomatonP();
//      automaton.init();
//
//      automaton.step(2, Symbol.P);
//      automaton.step(3, Symbol.P);
//
//      automaton.step(4, Symbol.M);
//      assertEquals("AutomatonP [Tape [L5|M6|L7|M8|M9|M10]]",
//            automaton.toString());     
//    }
//   
//   @Test
//   void testPrime5()
//   {
//
//      AutomatonP automaton = new AutomatonP();
//      automaton.init();
//
//      automaton.step(2, Symbol.P);
//      automaton.step(3, Symbol.P);
//      automaton.step(4, Symbol.M);
//      
//      automaton.step(5, Symbol.P);
//      assertEquals("AutomatonP [Tape [M6|L7|M8|M9|M10|L11|M12|L13|M14|M15|M16|L17|M18|L19|M20|M21|M22|L23|M24|M25|M26|M27|M28|L29|M30|L31|M32|M33|M34|M35]]",
//            automaton.toString());
//   }
//   
//   @Test
//   void testSize()
//   {
//
//      AutomatonP automaton = new AutomatonP();
//      
//      automaton.init();
//      assertEquals(1, automaton.getTape().size());
//      
//      automaton.step(2, Symbol.P);
//      assertEquals(2, automaton.getTape().size());
//      
//      automaton.step(3, Symbol.P);
//      assertEquals(6, automaton.getTape().size());
//
//      automaton.step(4, Symbol.M);
//      assertEquals(6, automaton.getTape().size());
//
//      automaton.step(5, Symbol.P);
//      assertEquals(30, automaton.getTape().size());
//      
//      automaton.step(6, Symbol.M);
//      assertEquals(30, automaton.getTape().size());
//      
//      automaton.step(7, Symbol.P);
//      assertEquals(210, automaton.getTape().size());
//      
//      assertEquals(48, automaton.getTape().count(Symbol.L));
//      assertEquals(162, automaton.getTape().count(Symbol.M));
//   }
// 
//   @Test
//   void testSymbolCount()
//   {
//      AutomatonP automaton = new AutomatonP();
//      
//      automaton.init();
//      assertEquals(1, automaton.getTape().count(Symbol.L));
//      
//      automaton.step(2, Symbol.P);
//      assertEquals(1, automaton.getTape().count(Symbol.L));
//      
//      automaton.step(3, Symbol.P);
//      assertEquals(2, automaton.getTape().count(Symbol.L));
//      
//      automaton.step(4, Symbol.M);
//      assertEquals(2, automaton.getTape().count(Symbol.L));
//      
//      automaton.step(5, Symbol.P);
//      assertEquals(8, automaton.getTape().count(Symbol.L));
//      
//      automaton.step(6, Symbol.M);
//      assertEquals(8, automaton.getTape().count(Symbol.L));
//      
//      automaton.step(7, Symbol.P);
//      assertEquals(48, automaton.getTape().count(Symbol.L));
//   }
//   
//   @Test
//   void testLastValue()
//   {
//      AutomatonP automaton = new AutomatonP();
//      
//      automaton.init();
//      assertEquals(Symbol.L, automaton.getTape().getLastValue());
//      
//      automaton.step(2, Symbol.P);
//      assertEquals(Symbol.M, automaton.getTape().getLastValue());
//      
//      automaton.step(3, Symbol.P);
//      assertEquals(Symbol.M, automaton.getTape().getLastValue());
//      
//      automaton.step(4, Symbol.M);
//      assertEquals(Symbol.M, automaton.getTape().getLastValue());
//   }
   


   @Test
   void testExpandXIllegalArgument()
   {
      CellList tape = new CellList(new Cell(Symbol.L, 2));

      assertThrows(IllegalArgumentException.class,
            () -> tape.expandX(1));

      assertThrows(IllegalArgumentException.class,
            () -> tape.expandX(0));

      assertThrows(IllegalArgumentException.class,
            () -> tape.expandX(-7));
   }

   @Test
   void testFilterFIllegalArgument()
   {
      CellList tape = new CellList(new Cell(Symbol.L, 2));

      assertThrows(IllegalArgumentException.class,
            () -> tape.filterF(1));

      assertThrows(IllegalArgumentException.class,
            () -> tape.filterF(0));

      assertThrows(IllegalArgumentException.class,
            () -> tape.filterF(-5));
   }
   
   @Test
   void testShiftSingleCell()
   {
      CellList tape = new CellList(new Cell(Symbol.L, 2));

      tape.shiftS();

      assertEquals(1, tape.size());
      assertEquals(Symbol.L, tape.getFirstValue());
      assertEquals(Symbol.L, tape.getLastValue());
      assertEquals("Tape [L3]", tape.toString());
   }
   
   @Test
   void testShiftSingleCellSeveralTimes()
   {
      CellList tape = new CellList(new Cell(Symbol.L, 2));

      tape.shiftS();
      tape.shiftS();
      tape.shiftS();

      assertEquals(1, tape.size());
      assertEquals("Tape [L5]", tape.toString());
   }
   
   @Test
   void testExpandOnly()
   {
      CellList tape = new CellList(new Cell(Symbol.L, 2));

      tape.expandX(7);

      assertEquals(7, tape.size());
      assertEquals(7, tape.count(Symbol.L));
   }
   
//   @Test
//   void testLPlusMEqualsSize()
//   {
//      AutomatonP automaton = new AutomatonP();
//      automaton.init();
//
//      for (int n = 2; n <= 11; n++)
//      {
//         Symbol s = automaton.getFirstCellSymbol() == Symbol.L
//               ? Symbol.P
//               : Symbol.M;
//
//         automaton.step(n, s);
//
//         int l = automaton.getTape().count(Symbol.L);
//         int m = automaton.getTape().count(Symbol.M);
//
//         assertEquals(automaton.getTape().size(), l + m);
//      }
//   }
}
