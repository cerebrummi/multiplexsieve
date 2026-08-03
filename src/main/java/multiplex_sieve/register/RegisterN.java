package multiplex_sieve.register;

public class RegisterN
{
   private int n;

   public void init()
   {
      n = 1;
   }

   public void step()
   {
      n++;
   }

   @Override
   public String toString()
   {
      return String.valueOf(n);
   }

   public int getN()
   {
      return n;
   }
}
