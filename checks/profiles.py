"""Finite tests for Article V. Python 3.10+ without -O."""
from math import prod, comb, isqrt
from collections import Counter, defaultdict
from itertools import combinations_with_replacement
if not __debug__:
    raise RuntimeError("Enable assertions")
primes = [p for p in range(2,100) if all(p%d for d in range(2,p))]
def H(a,k):
    return sum(t>=k for t in a)
def M(a,k=3):
    return prod(1+t//k for t in a)
def key(a):
    return (len(a),H(a,2),M(a))
def candidates(N, a=(), n=1, top=99):
    p=primes[len(a)]
    for e in range(1,top+1):
        n*=p
        if n>N: break
        yield n,a+(e,)
        yield from candidates(N,a+(e,),n,e)
def val(n,p):
    assert n>0
    v=0
    while n%p==0:
        n//=p
        v+=1
    return v
def check_inversion(a,E):
    # All-base inversion by 2-adic exponents, then sparse threshold recovery.
    recovered={1:len(a)}
    for k in range(E,1,-1):
        recovered[k]=val(M(a,k),2)-sum((val(j+1,2)-val(j,2))*recovered[j*k]
                                       for j in range(2,E//k+1))
    assert all(v==H(a,k) for k,v in recovered.items())
    pivot=[3*(p-1) for p in primes if 3*(p-1)<=E]
    known={k:H(a,k) for k in range(1,E+1) if k not in pivot}
    for k in reversed(pivot):
        p=k//3+1
        known[k]=val(M(a),p)-sum((val(i//3+1,p)-val(i//3,p))*v
                                 for i,v in known.items() if i%3==0)
    assert known==recovered
bound=9331200
buckets=defaultdict(list)
records=sorted(candidates(bound))
for n,a in records:
    check_inversion(a,23)
    buckets[key(a),tuple(H(a,k) for k in range(4,24) if k%3)].append((n,a))
dups=[v for v in buckets.values() if len(v)>1]
assert dups==[[(7776000,(8,5,3)),(9331200,(9,6,2))]]
print("Minimum representatives:",len(records),"only collision:",dups)
print("Profiles up to 1500000:",sum(n<=1500000 for n,a in records))
fibres=Counter(key(a) for n,a in records if n<=1500000)
assert len(fibres)==101 and sum(fibres.values())==316
print("Raw register classes for those 316 profiles:",len(fibres))
for k in range(4,21):
    if k%3: assert key((k-1,))==key((k,))
def count_colours(m,h,lo=2,parts=()):
    if m==1:
        return prod(comb(b+2,2) for b in Counter(parts).values())
    if not h: return 0
    return sum(count_colours(m//t,h-1,t,parts+(t,)) for t in range(lo,m+1) if m%t==0)
tot=Counter()
for w in range(1,6):
    for a in combinations_with_replacement(range(1,16),w):
        check_inversion(a,15)
        if M(a)<=6: tot[key(a)]+=1
for (w,h,m),num in tot.items():
    # Up to e=15, the last block t=6 lacks residues 1 and 2, hence restrict to t<=5.
    if m<=5: assert num==count_colours(m,h)
print("Inversions passed; full colour counts checked for w<=5, M<=5.")
def square_hits(m):
    return [d for d in range(2,isqrt(m)+1) if m%(d*d)==0]
assert square_hits(1587607)==[] and square_hits(1587608)==[2]
print("P2 boundary check passed.")
N=1500000
A=bytearray(N+1)
B=bytearray(N+1)
K=bytearray(N+1)
Q=bytearray(N+1)
for p in range(2,N+1):
    if A[p]: continue
    for m in range(2*p,N+1,p):
        A[m]+=1
        Q[m] |= int((m-1)%(p-1)!=0)
    for m in range(p*p,N+1,p*p): B[m]=1
    for m in range(p*p,N+1,p*p-p): K[m]+=1
carms=[]
for m in range(2,N+1):
    if A[m] and not B[m]:
        assert (A[m]==K[m])==(not Q[m])
        if A[m]==K[m]: carms.append(m)
assert carms[0]==561 and all(pow(b,561,561)==b for b in range(561))
assert sum(K)<N
print("Korselt progression vs direct congruences:", len(carms),"numbers,",sum(K),"marks")
print(carms)
