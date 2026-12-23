"""Reproduktion der Tafeln für alle Stufen bis 250000. Python >= 3.10."""
from math import gcd,isqrt,log
from itertools import accumulate
from collections import Counter
import csv
if not __debug__:raise RuntimeError('Assertions aktivieren')
def run():
 W=510510; R=18+W
 tape=[True]
 for n in range(2,19):
  active=tape[0]; tape=tape[1:]+tape[:1]
  if active:
   tape*=n
   for i in range(n-1,len(tape),n):tape[i]=False
 assert len(tape)==W
 # Absolute Adressen. Bereits ausgegebene Stellen werden nie wieder gelesen.
 kept=bytearray(19)+bytearray(tape)
 assert all(kept[x]==(gcd(x,W)==1) for x in range(19,R+1))
 # Unabhängiges Eratosthenes-Sieb als Referenz.
 p=bytearray([1])*(R+1);p[0:2]=bytes(2)
 for q in range(2,isqrt(R)+1):
  if p[q]:p[q*q::q]=bytes(len(p[q*q::q]))
 for n in range(19,250001):
  assert kept[n]==p[n]
  if kept[n]:
   kept[2*n::n]=bytes(len(kept[2*n::n]))
  for x in (2*n-2,2*n-1):assert kept[x]==p[x]
 assert kept[250001:]==p[250001:]
 # Halboffenes Präfix bis Index i exklusiv. Start x=5+6i.
 codes=[2*p[x]+p[x+2] for x in range(5,500000,6)]
 sums=[list(accumulate((int(c==v) for c in codes),initial=0)) for v in (3,2,1,0)]
 rows={}
 for n in range(19,250001):
  lo=n//6 if n%6<5 else n//6+1
  hi=(2*n-5)//6
  a,b,c,d=(s[hi]-s[lo] for s in sums)
  assert a+b+c+d==hi-lo
  if n in (19,23,1000,10000,50000,100000,250000) or n%9973==0:
   direct=Counter(2*kept[x]+kept[x+2] if x>250000 else 2*p[x]+p[x+2] for x in range(n+1,2*n-5) if x%6==5)
   assert [direct[v] for v in (3,2,1,0)]==[a,b,c,d]
  rows[n]=(a,b,c,d,b-c,log(a+b+c)/log(hi-lo) if a+b+c>0 and hi-lo>1 else None)
 assert rows[250000][:4]==(1977,7780,7760,24149)
 return rows
if __name__=='__main__':
 r=run()
 with open('Fensterwerte.csv','w',newline='') as f:
  t=csv.writer(f,delimiter=';');t.writerow(['n','a','b','c','d','b-c','D'])
  for n,row in r.items():
   if n%100==0 or n<=50:t.writerow([n,*row])
 print('Kontrolle bestanden')
 for n in [19,1000,10000,50000,100000,250000]:print(n,r[n])
 for i in [4,5]:
  vals=[(v[i],n) for n,v in r.items() if n>=1000]
  print(min(vals),max(vals))
