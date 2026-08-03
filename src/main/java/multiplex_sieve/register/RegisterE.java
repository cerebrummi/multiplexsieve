package multiplex_sieve.register;

import multiplex_sieve.enums.Symbol;

public class RegisterE
{
   public Symbol symbolP;
   public Symbol symbolP2;
   public Symbol symbolP3;
   public Symbol symbolSemiprime;
   public int punchP;
   public int punchP2;
   public int punchP3;

   public void init()
   {
      symbolP = Symbol.ONE;
      symbolP2 = Symbol.F;
      symbolP3 = Symbol.N;
   }

   public void stepP(Symbol symbolP, int punchP)
   {
      this.punchP = punchP;

      switch (symbolP)
      {
      case L:
         this.symbolP = Symbol.P;
         break;
      case M:
         this.symbolP = Symbol.M;
         break;
      default:
         throw new IllegalArgumentException(
               "RegisterE wrong Symbol for AutomatonP");
      }
   }

   public void stepP2(Symbol symbolP2, int punchP2)
   {
      this.punchP2 = punchP2;

      switch (symbolP2)
      {
      case U:
         this.symbolP2 = Symbol.F;
         break;
      case S:
         this.symbolP2 = Symbol.S;
         break;
      default:
         throw new IllegalArgumentException(
               "RegisterE wrong Symbol for AutomatonP2: " + symbolP2);
      }
   }

   public void stepP3(Symbol symbolP3, int punchP3)
   {
      this.punchP3 = punchP3;

      switch (symbolP3)
      {
      case U:
         this.symbolP3 = Symbol.N;
         break;
      case H:
         this.symbolP3 = Symbol.H;
         break;
      default:
         throw new IllegalArgumentException(
               "RegisterE wrong Symbol for AutomatonP3");
      }
   }

   public void stepSemiprime()
   {
      // NONE(PRIME)
      //
      // ONE_SQUARE_HIT(CasesTapeP.ONE, CasesTapeP2.SQUARE, CasesTapeP3.HIT,
      // CasesTapeSemiprime.NOT),
      // ONE_SQUARE_NONE(CasesTapeP.ONE, CasesTapeP2.SQUARE, CasesTapeP3.NO_HIT,
      // CasesTapeSemiprime.SEMIPRIME),
      // ONE_FREE(CasesTapeP.ONE, CasesTapeP2.FREE, CasesTapeP3.UNUSED,
      // CasesTapeSemiprime.NOT),
      //
      // TWO_SQUARE(CasesTapeP.TWO, CasesTapeP2.SQUARE, CasesTapeP3.UNUSED,
      // CasesTapeSemiprime.NOT),
      // TWO_FREE(CasesTapeP.TWO, CasesTapeP2.FREE, CasesTapeP3.UNUSED,
      // CasesTapeSemiprime.SEMIPRIME),
      //
      // SEVERAL(CasesTapeP.SEVERAL, CasesTapeP2.UNUSED, CasesTapeP3.UNUSED,
      // CasesTapeSemiprime.NOT);

      // RegisterE [M 1, S 1, N 0, C] 4
      
      switch (this.punchP)
      {
      case 0:
         this.symbolSemiprime = Symbol.P;
         break;

      case 1:
         switch (this.symbolP2)
         {
         case S:
               switch (this.symbolP3)
               {
               case H:
                  this.symbolSemiprime = Symbol.C;
                  break;
               case N:
                  this.symbolSemiprime = Symbol.S;
                  break;
               default:
                  System.err.println("should not occur");
                  break;
               }
            break;
         case F:
            this.symbolSemiprime = Symbol.C; // this option does not exist
            break;
         default:
            System.err.println("should not occur");
            break;
         }
         break;
      case 2:
         switch (this.symbolP2)
         {
         case S:
            this.symbolSemiprime = Symbol.C;
            break;
         case F:
            this.symbolSemiprime = Symbol.S;
            break;
         default:
            System.err.println("should not occur");
            break;
         }
         break;
      default:
         this.symbolSemiprime = Symbol.C;
         break;
      }
   }

   @Override
   public String toString()
   {
      return "RegisterE [" + symbolP + " " + punchP + ", " + symbolP2 + " "
            + punchP2 + ", " + symbolP3 + " " + punchP3 + ", " + symbolSemiprime
            + "]";
   }
}
