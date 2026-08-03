package multiplex_sieve.enums;

public enum Symbol
{
   x,            // x = not defined
   ONE,          // ONE = neither composite nor prime
   L, M,         // L = live, M = multiple (composite)
   U, S, F,      // U = unknown, S = square, F = free of prime square
   N, H,         // U = unknown, N = no cube, H = hit cube
   C, P;         // C = composite, S = two prime factors = semi-prime, P = prime
}
