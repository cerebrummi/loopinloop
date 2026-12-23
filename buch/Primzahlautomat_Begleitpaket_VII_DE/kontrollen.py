"""Direkte Prüfungen zu den Kapiteln der zweiten Buchfassung, Python 3.10+."""
from math import gcd,isqrt,prod,sqrt,log
from collections import Counter
from itertools import product
from fractions import Fraction
if not __debug__:raise RuntimeError('Assertions aktivieren')
def prime(m):
 return m>=2 and all(m%p for p in range(2,isqrt(m)+1))
def twin(x):return prime(x) and prime(x+2)
primes=[p for p in range(2,10001) if prime(p)]
c=[True]
for n in range(2,17):
 P=c[0]
 assert P==prime(n)
 c=c[1:]+c[:1]
 if P:
  c=c*n
  for i in range(n-1,len(c),n):c[i]=False
 W=prod(p for p in primes if p<=n)
 assert len(c)==W and c==[gcd(n+1+i,W)==1 for i in range(W)]
 if n>=3:
  v=Counter((gcd(x,W)==1,gcd(x+2,W)==1) for x in range(5,W+5,6))
  A=prod(p-2 for p in primes if 5<=p<=n)
  M=prod(p-1 for p in primes if 5<=p<=n)
  assert [v[i] for i in [(1,1),(1,0),(0,1),(0,0)]]==[A,M-A,M-A,W//6-2*M+A]
assert prod(p for p in primes if p<=29)==6469693230
for W,U,A,B,D in [(6,1,1,1,0),(30,2,3,5,1),(210,6,15,45,15),(2310,30,135,765,315),(30030,180,1485,16065,7290)]:
 counts=Counter(x*(x+2)%W for x in range(W) if gcd(x*(x+2),W)==1)
 assert (len(counts),sum(counts.values()),sum(v**2 for v in counts.values()),sum(v*(v-1)//2 for v in counts.values()))==(U,A,B,D)
 for b,v in counts.items():assert v==2**sum(W%p==0 and (b+1)%p!=0 for p in (3,5,7,11,13))
def profile(x):
 d=Counter()
 for p in primes:
  if p>x:break
  while x%p==0:d[p]+=1;x//=p
 return d
semi=0
for x in range(2,1001):
 d=profile(x);p=min(d)
 A=len(d)-int(prime(x))
 B=sum(x%(b*b)==0 and max(profile(b).values())==1 for b in range(2,isqrt(x)+1))
 C=sum(x%(b**3)==0 for b in range(2,11))
 assert B+1==2**sum(e>=2 for e in d.values()) and C+1==prod(1+e//3 for e in d.values())
 ok=sum(d.values())==2
 assert (x>=p**3 or prime(x) or ok) and ok==((A==2 and B==0) or (A==1 and B>0 and C==0))
 semi+=ok
 assert semi==sum(p<=q<=x//p for p in primes if p*p<=x for q in primes if q<=x)
for s in (5,11,17,23,29):
 U=[i for i in range(s,s+30) if gcd(i,30)==1]
 cnt=Counter()
 for flags in product(range(2),repeat=len(U)):
  H={h for h,f in zip(U,flags) if f}
  if len({h%7 for h in H})<7:cnt[sum(i in H and i+2 in H for i in range(s,s+30,6))]+=1
 assert [cnt[i] for i in range(4)]==([108,108,34,3] if s in (5,29) else [108,108,36,4])
def Z(n):return sum(twin(x) for x in range(n+1,2*n-2))
assert [Z(6*2**i+5) for i in range(7)]==[1,1,1,3,6,6,9]
for n in range(4,401):
 assert Z(n+1)-Z(n)==twin(2*n-1)-twin(n+1)
def altered(x,n):return x%2==0 and all(x%p for p in primes if 2<p<=n)
for n in range(4,80):assert not any(altered(x,n) and altered(x+2,n) for x in range(n+1,2*n-2))
for W in (6,30,210):
 for h in range(W):
  assert sum(gcd(x*(x+2)*(x+h)*(x+h+2),W)==1 for x in range(W))==prod(p-len({0,2%p,h%p,(h+2)%p}) for p in primes if W%p==0)
for X in [*range(13,301),4096]:
 Y=2*X+2;R=sqrt(Y);z=R+1-sqrt(2*R-1)
 S=[x for x in range(X+1,2*X+1) if all((x*(x+2))%p for p in primes if p**3<=Y)]
 H=sum((not prime(x))+(not prime(x+2)) for x in S)
 C=sum(not prime(x) and not prime(x+2) for x in S)
 T=sum(twin(x) for x in range(X+1,2*X+1))
 assert T==len(S)-H+C
 if X==4096:assert (len(S),H,C,T)==(161,111,20,70)
 assert all(prime(x) or prime(x+2) for x in S if all((x*(x+2))%p for p in primes if p<=z))
for W in (2,6,30,210,2310,30030):
 for r in range(W):
  u=r;pos=0
  for p in primes[:6]:
   if W%p==0:pos=p*pos+u%p;u//=p
  if gcd(r,W)==1:assert 0<=pos<W
print('Alle endlichen Kontrollrechnungen bestanden.')
