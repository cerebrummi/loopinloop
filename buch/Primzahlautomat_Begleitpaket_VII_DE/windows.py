"""Reproduce the two censuses and the overlapping paper strips. Python 3.10+."""
from math import isqrt, gcd
from array import array
def prime(n):
    return n>=2 and all(n%d for d in range(2,isqrt(n)+1))
def census(m):
    lo=m**4+1
    hi=2*m**4+2
    table=array('H',[0])*(hi-lo+1)
    for p in range(2,isqrt(hi)+1):
        if prime(p):
            for i in range((-lo)%p,len(table),p):
                if not table[i]: table[i]=p
    counts=[[0,0,0],[0,0,0]]
    for x in range(lo+(5-lo)%6,hi-1,6):
        l,r=table[x-lo],table[x-lo+2]
        p=min(l or 65535,r or 65535)
        for j,z in enumerate([5,m]):
            if p==65535:counts[j][2]+=1
            elif p>z:counts[j][int(x+2<=(p-1)**3)]+=1
    return counts
def strip(k):
    return [[p for p in (5,7,11,13) if (t*t-1)%p==0] for t in range(k,k+30,6)]
assert strip(159972)==[[7,11],[],[5,7],[13],[5,11]]
assert strip(3090)==[[11],[5],[7],[13],[5,7,11]]
assert all(prime(x) for x in (159977,159979,89,257,383))
for z in [3,5,7,11,13]:
    w=1
    for p in range(2,z+1):
        if prime(p): w*=p
    print(z,w,sum(gcd(x*(x+2),w)==1 for x in range(w)))
c=census(64)
print(c)
assert c==[[1463385,137966,76371],[170366,137966,76371]]
for z in [3,5,7,11,13]:
    w=1
    for p in range(2,z+1):
        if prime(p): w*=p
    twins=[n for n in range(w) if gcd(n*(n+2),w)==1]
    germain=[n for n in range(w) if gcd(n*(2*n+1),w)==1]
    assert sorted((4*n+w//2)%w for n in germain)==twins
    if w==30: assert twins==[11,17,29] and germain==[11,23,29]
for p in range(3,10000,2):
    if prime(p) and prime(2*p+1):
        assert (pow(2,p,2*p+1)==1)==(p%4==3)
print('Comparison checks passed.')
