package multiplex_sieve.entities;

import multiplex_sieve.enums.Symbol;

public class Cell
{
   public Cell next;
   public Symbol symbol;
   public int n;
   public int punch = 0;

   public Cell(Symbol symbol, int n)
   {
      this.symbol = symbol;
      this.n = n;
   }

   public Cell(Symbol symbol, int n, Cell next, int punch)
   {
      this(symbol, n);
      if(Symbol.x.equals(symbol))
      {
         System.err.println("copy error x");
      }
      this.next = next;
      this.punch = punch;
   }
   
   public Cell strideP(int count, Cell pointer)
   {
      for (int i = 0 ; i < count; i++)
      {
         pointer = pointer.next;
         if(pointer.symbol == Symbol.x)
         { 
            break;
         }
      }
      if(Symbol.x != pointer.symbol)
      {
         pointer.symbol = Symbol.M;
         pointer.punch++;
      }
      
      return pointer;
   }
   
   public void strideP2(int count, Cell pointer, int maxListSize)
   {
      long square = (long)count * (long)count;
      long firstHit = square - count;

      pointer = strideFirstHit(firstHit, pointer, Symbol.S);
      if(pointer.symbol != Symbol.x)
      {
         strideHit(square, pointer, Symbol.S, maxListSize, firstHit);
      }
   }
   
   private Cell strideFirstHit(long firstHit, Cell pointer, Symbol s)
   {    
      stopsign:
      for (int i = 0 ; i < firstHit; i++)
      {
         pointer = pointer.next;
         if(pointer.symbol == Symbol.x)
         {
            break stopsign;
         }
      }

      if(Symbol.x != pointer.symbol)
      {
         pointer.symbol = s;
         pointer.punch++;
      }
      
      return pointer;
   }
   
   private void strideHit(long squareOrCube, Cell pointer, Symbol s, int maxListSize, long firstHit)
   {      
      stopsign:
      for (long i = firstHit; i < maxListSize; i += squareOrCube)
      {
         for (int j = 0 ; j < squareOrCube; j++)
         {
            pointer = pointer.next;
            if(pointer.symbol == Symbol.x)
            {
               break stopsign;
            }
         }
         pointer.symbol = s;
         pointer.punch++;
      }
   }

   public void strideP3(int stepN, Cell pointer, int maxListSize)
   {
      long cube = (long)stepN * (long)stepN * (long)stepN;
      long firstHit = cube - stepN;

      pointer = strideFirstHit(firstHit, pointer, Symbol.H);
      if(pointer.symbol != Symbol.x)
      {
         strideHit(cube, pointer, Symbol.H, maxListSize, firstHit);
      }
   }

   public Cell copy()
   {
      return new Cell(symbol, n, next, punch);
   }

   @Override
   public String toString()
   {
      return symbol.name()+n;
   }

   public int getPunch()
   {
      return punch;
   }
}
