package multiplex_sieve;

import java.util.StringJoiner;

import multiplex_sieve.automatonP.AutomatonP;
import multiplex_sieve.automatonP2.AutomatonP2;
import multiplex_sieve.automatonP3.AutomatonP3;
import multiplex_sieve.register.RegisterE;
import multiplex_sieve.register.RegisterN;

public class MultiplexSieve
{
   private RegisterN registerN = new RegisterN();
   private RegisterE registerE = new RegisterE();
   private AutomatonP automatonP = new AutomatonP();
   private AutomatonP2 automatonP2 = new AutomatonP2();
   private AutomatonP3 automatonP3 = new AutomatonP3();
   private StringJoiner joiner = new StringJoiner("\n");

   public void initStep()
   {
      registerN.init();
      registerE.init();
     
      joiner.add(registerE+" "+registerN);
      
      automatonP.init();
      automatonP2.init();
      automatonP3.init();
   }

   public void steps(int stepMax, int stepP, int stepP2, int stepP3, int freezeStepP, int freezeStepP2, int freezeStepP3)
   {
      for (int i = 0; i < stepMax; i++)
      {
         registerN.step();
         
         registerE.stepP(automatonP.getFirstCellSymbol(), automatonP.getFirstPunch());
         registerE.stepP2(automatonP2.getFirstCellSymbol(), automatonP2.getFirstPunch());
         registerE.stepP3(automatonP3.getFirstCellSymbol(), automatonP3.getFirstPunch());
         
         if (stepP > i)
         {
            automatonP.step(registerN.getN(), registerE.symbolP, freezeStepP);
         }

         if (stepP2 > i)
         {
            automatonP2.step(registerN.getN(), registerE.symbolP2, freezeStepP2);
         }
         if (stepP3 > i)
         {
            automatonP3.step(registerN.getN(), registerE.symbolP3, freezeStepP3);
         }

         registerE.stepSemiprime();
         
         joiner.add(registerE+" "+registerN);
      }
   }

   public String getRegisterData()
   {
      return joiner.toString();
   }

   public String getTapeData()
   {
      return "Data [TapeP.maxSize = " + automatonP.getTape().maxSize() + ", actual size = "+ automatonP.getTape().size() + "]"
            + "     [TapeP2.maxSize = " + automatonP2.getTape().maxSize() + ", actual size = "+ automatonP2.getTape().size() + "]"
            + "     [TapeP3.maxSize = " + automatonP3.getTape().maxSize() + ", actual size = "+ automatonP3.getTape().size() + "]";
   }

   @Override
   public String toString()
   {
      return "MultiplexSieve [" + registerN + ", " + registerE + "\n"
            + automatonP + "\n" + automatonP2 + "]";
   }
}
