package multiplex_sieve;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;

public class Main
{
   // save values
   // final static int STEPS = 19;
   // final static int STEPS_2 = 12;
   // final static int STEPS_3 = 5;

   final static int STEPS_MAX = 1_500_000;

   final static int STEPS = 1_500_000;
   final static int FREEZE_STEPS = 20;

   final static int STEPS_2 = 1_500_000;
   final static int FREEZE_STEPS_2 = 7;

   final static int STEPS_3 = 1_500_000;
   final static int FREEZE_STEPS_3 = 6;

   public static void main(String[] args)
   {
      System.out.println("start");

      MultiplexSieve sieve = new MultiplexSieve();
      sieve.initStep();

      sieve.steps(STEPS_MAX - 1, STEPS - 1, STEPS_2 - 1, STEPS_3 - 1,
            FREEZE_STEPS, FREEZE_STEPS_2, FREEZE_STEPS_3);

      File file = new File("multiplex-sieve.txt");
      
      try(FileOutputStream stream = new FileOutputStream(file);
            OutputStreamWriter writer = new OutputStreamWriter(stream,
                  StandardCharsets.UTF_8);)
      {
         writer.write(sieve.getRegisterData());
         writer.flush();
      }
      catch (UnsupportedEncodingException e)
      {
         e.printStackTrace();
      }
      catch (FileNotFoundException e)
      {
         e.printStackTrace();
      }
      catch (IOException e)
      {
         e.printStackTrace();
      }
      
      System.out.println(sieve.getTapeData());
      System.out.println("end");
   }
}
