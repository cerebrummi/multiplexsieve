package multiplex_sieve.datastructure;

import java.util.StringJoiner;

import multiplex_sieve.entities.Cell;
import multiplex_sieve.enums.Symbol;

public class CellList
{
   private Cell stop = new Cell(Symbol.x, -9999);
   private Cell last;
   private int maxLength;
   private int lengthWithDecrement;

   public CellList(Cell initalCell)
   {
      stop.next = initalCell;
      last = initalCell;
      initalCell.next = stop;
      maxLength = 1;
      lengthWithDecrement = 1;
   }

   public int maxSize()
   {
      return maxLength;
   }

   public int size()
   {
      return lengthWithDecrement;
   }

   public int count(Symbol symbol) // JUnit
   {
      Cell pointer = stop;
      int result = 0;
      do
      {
         pointer = pointer.next;
         if (symbol.equals(pointer.symbol))
         { result++; }
      } while (!(stop.equals(pointer.next)));
      return result;
   }

   public Symbol getLastValue() // JUnit
   {
      return last.symbol;
   }

   public Symbol getFirstValue()
   {
      return stop.next.symbol;
   }

   public int getFirstPunch()
   {
      return stop.next.punch;
   }

   public void shiftS()
   {
      if (stop.equals(stop.next.next)) // 1 cell
      {
         stop.next.n++;
         return;
      }

      addLast(pullFirst());
   }

   public void shiftSStar()
   {
      if (stop.equals(stop.next.next)) // 1 cell
      {
         stop.next.n++;
         return;
      }

      pullFirst();
   }

   private void addLast(Cell oldFirst)
   {
      int oldLast = last.n;
      oldLast++;
      last.next = oldFirst;
      last = oldFirst;
      oldFirst.next = stop;
      last.n = oldLast;
   }

   private Cell pullFirst()
   {
      Cell cell = stop.next;
      stop.next = stop.next.next;
      cell.next = null;
      this.lengthWithDecrement--;

//      System.out.println("lengthWithDecrement = " + lengthWithDecrement);

      return cell;
   }

   public void expandX(int prime)
   {
      if (prime < 2)
      {
         throw new IllegalArgumentException(
               "prime must be >= 2, but was " + prime);
      }
      copyOriginal(prime - 1);
   }

   public void expandX2(int squareFree)
   {
      if (squareFree < 2)
      {
         throw new IllegalArgumentException(
               "prime must be >= 2, but was " + squareFree);
      }
      long square = (long) squareFree * squareFree;
      copyOriginal(square - 1);
   }

   public void expandX3(int stepN)
   {
      if (stepN < 2)
      {
         throw new IllegalArgumentException(
               "prime must be >= 2, but was " + stepN);
      }
      int cubeStep = stepN * stepN * stepN;
      copyOriginal(cubeStep - 1);
   }

   private void copyOriginal(long times)
   {
      Cell first = stop.next;

      Cell originalNext = null;
      Cell copyNext = null;
      Cell oldCopyNext = null;
      long addSize = maxLength * times;

      for (int i = 0; i < times; i++)
      {
         originalNext = first;
         copyNext = first.copy();
         copyNext.n += maxLength * (i + 1);
         oldCopyNext = copyNext;

         for (int j = 0; j < maxLength; j++)
         {
            last.next = oldCopyNext;
            last = oldCopyNext;
            originalNext = originalNext.next;
            copyNext = originalNext.copy();
            copyNext.n += maxLength * (i + 1);
            oldCopyNext.next = copyNext;
            oldCopyNext = copyNext;
         }
      }
      last.next = stop;
      maxLength += addSize;
      lengthWithDecrement += addSize;
   }

   public void filterF(int prime)
   {
      if (prime < 2)
      {
         throw new IllegalArgumentException(
               "prime must be >= 2, but was " + prime);
      }

      Cell pointer = stop;

      do
      {
         pointer = pointer.strideP(prime, pointer);
      } while (!(stop.equals(pointer)));
   }

   public void filterF2(int squareFree)
   {
      if (squareFree < 2)
      {
         throw new IllegalArgumentException(
               "squareFree must be >= 2, but was " + squareFree);
      }

      Cell pointer = stop;
      pointer.strideP2(squareFree, pointer, maxLength);
   }

   public void filterF3(int n)
   {
      if (n < 2)
      {
         throw new IllegalArgumentException("cubeN must be >= 2, but was " + n);
      }

      Cell pointer = stop;
      pointer.strideP3(n, pointer, maxLength);
   }

   @Override
   public String toString()
   {
      StringJoiner joiner = new StringJoiner("|");
      Cell pointer = stop;
      do
      {
         pointer = pointer.next;
         joiner.add(pointer.toString());
      } while (!(stop.equals(pointer.next)));

      return "Tape [" + joiner + "]";
   }

   public void addCell(Cell cell)
   {
      last.next = cell;
      last = cell;
      cell.next = stop;
   }
}
