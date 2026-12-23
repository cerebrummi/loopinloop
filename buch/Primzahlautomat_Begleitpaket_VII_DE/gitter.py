"""Python 3.10+ | python gitter.py "latisses sets.zip" | Originaldateien bleiben unverändert."""
from zipfile import ZipFile
from math import gcd,isqrt
from collections import Counter
import sys,csv
if not __debug__: raise RuntimeError("Assertions aktivieren")
with ZipFile(sys.argv[1]) as z,open("rekonstruktion.csv","w",newline="") as out:
    table=csv.writer(out,delimiter=";")
    table.writerow("Breite Datei Zeile Faktor1 Faktor2 Produkt Spalte Start Partner Abstand2_sichtbar".split())
    for W,p in [(6,3),(30,5),(210,7),(2310,11),(30030,13)]:
        starts={x for x in range(p+1,p+W+1) if gcd(x*(x+2),W)==1}
        targets={x*(x+2):x for x in starts}
        seen=Counter();visible=set();masks=set();direct=set();rows=files=0
        for f in z.namelist():
            if not f.startswith(str(W)+'/'):continue
            files+=1
            prev=list(map(int,f.split('/')[-1][:-4].split('_')[1:]))
            for i,line in enumerate(z.open(f),1):
                if not line.strip():continue
                a,b,m,r=map(int,line.split());rows+=1
                assert a*b==m and (r-m)%W==0 and gcd(r,W)==1
                if prev:assert (r-prev[-1])%(W//p)==0
                t=isqrt(m+1)
                if t*t!=m+1:continue
                x=t-1;assert targets[m]==x
                seen[x]+=1;masks.add(r%W)
                if b-a==2: visible.add(x);direct.add(r%W)
                table.writerow([W,f,i,a,b,m,r,x,x+2,int(b-a==2)])
        print(W,files,rows,len(visible),len(seen),len(starts),len(starts-set(seen)),len(direct),len(masks),max(seen.values()),flush=True)
