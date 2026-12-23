from math import isqrt
heights={}
def first(n):return next((i for i in range(2,isqrt(n)+1) if n%i==0),n)
additions={'fold':111,'zones12':132,'rates':132,'clocks':148,'drawer':122}
heights.update(additions)
def added(k,y):
 if k=='waves':return waves(y)
 if k=='fold':
  for j,n in enumerate([7,11,13,17,19,23,29,31]):
   x=L+j*W/8;active=j not in (0,5)
   box(x,y-48,W/8-3,38,och if active else ice)
   txt(x+W/16-1,y-35,n,'T',16,navy,1)
  for j in (1,3,6):
   a=L+j*W/8+7;b=a+W/4-17
   line(a,y-54,b,y-54);line(a,y-54,a,y-50);line(b,y-54,b,y-50)
   txt((a+b)/2,y-69,'a','B',13,teal,1)
  txt(L,y-92,'Breite 30    /    Das letzte Paar bleibt über die alte Falte hinweg zusammen.','S',11,teal)
 if k=='zones12':
  for i,t in enumerate([41,47,119]):
   v=y-30-31*i;txt(L,v+9,['PP','PE','EE'][i],'T',12,navy)
   for j in (0,1):
    m=t+2*j;q=first(m);x=L+42+j*(W-42)/2
    box(x,v,(W-42)/2-3,27,ice if q==m else sand)
    txt(x+11,v+9,str(m),'T',12)
    txt(x+59,v+9,'prim' if m==q else 'Ersttreffer bei '+str(q),'S',11,teal if q==m else gold)
  txt(L,y-113,'Gold zeigt die Stellen, die ein späterer Filter noch treffen wird.','S',11,teal)
 if k=='rates':
  for i,n in enumerate([36,12]):
   v=y-32-37*i
   txt(L,v+6,['P','E'][i],'T',14)
   for j in range(n):
    u=L+23+j*(W-107)/36
    box(u,v,(W-107)/36-1.6,21,teal if j<n*.75 else aqua)
   txt(w-L,v+6,['27 von 36','9 von 12'][i],'T',12,navy,2)
  txt(L,y-93,'Jeder Strich steht für eine Zahl. Die dunklen haben einen freien Partner.','T',11,teal)
  txt(L,y-110,'Die Zahlen jeder Zeile sind nach dem Partnerstatus geordnet.','S',10,navy)
 if k=='clocks':
  x=L+115;dx=(W-140)/8
  for j in range(9):txt(x+j*dx,y-14,j+6,'T',11,teal,1)
  for i,(label,num) in enumerate([('167 und 169',7),('179 und 181',8)]):
   v=y-40-i*34;txt(L,v-4,label,'T',12)
   line(x,v,x+dx*num,v,teal,2)
   for j in range(num+1):dot(x+dx*j,v,5 if j<num else 9,teal if j<num or i else och)
  txt(L,y-104,'Stufe 13    /    Der goldene Punkt markiert den Verlust am Quadrat.','T',11,gold)
  txt(L,y-122,'Stufe 14    /    Das zweite Paar erreicht unversehrt die Q-Zone.','T',11,teal)
 if k=='drawer':
  for j,(n,d,e) in enumerate([(253,'11 × 23','Karte vorhanden'),(257,'Primzahl','Keine Karte'),(259,'7 × 37','Keine Karte')]):
   u=L+j*W/3;box(u,y-97,W/3-6,90,[ice,pale,sand][j])
   txt(u+12,y-36,n,'B',20)
   txt(u+12,y-59,d,'S',13)
   txt(u+12,y-82,e,'T',11,teal if j<2 else gold)
 return additions[k]
from math import sin,pi
def waves(y):
 step=W/16
 for j,(label,period) in enumerate([('Welle mit Periode 2',2),('Welle mit Periode 3',3),('Sum von the two waves',0)]):
  v=y-37-j*73
  txt(L,v+24,label,'T',11,teal)
  line(L,v,L+W,v,'#BFDAD5',.7)
  def val(x):return v+10*sum(sin(2*pi*x/p) for p in ([period] if period else [2,3]))
  for k in range(640):
   x=k/40;line(L+step*x,val(x),L+step*(x+.025),val(x+.025),[teal,gold,navy][j],1.3)
 txt(L,y-222,'Bei Wellen addieren wir die Höhen. Berg und Tal können sich aufheben.','S',12,navy)
 for j,label in enumerate(['Jede zweite Stelle','Jede dritte Stelle','Mindestens eine Markierung']):
  v=y-266-50*j
  txt(L,v+19,label,'T',11,teal)
  for k in range(1,16):
   x=L+step*k;active=(k%[2,3][j]==0 if j<2 else gcd(k,6)>1)
   box(x-12,v-10,24,21,([teal,gold,navy][j] if active else ice))
   txt(x,v-4,k,'T',10,white if active else navy,1)
 txt(L,y-401,'Im Sieb bleibt die 6 auch bei zwei Treffern markiert.','S',12,navy)
 return 419
additions['waves']=heights['waves']=419
earlierDiagram=diagram
strips={
'factorpath':[('Produkt',(13061,13063),0),('Über 353',(353,355),1),('Über 71',(71,73),-1)],
'squares':[('Vor 7',(59,71,77,89,101,107),-1),('Nach 7',(59,71,'×','×',101,107),-1)],
'porepath':[('Adresse',(166,167,168,169,170),-1),('Bis 11',('M','L','M','L','M'),-1),('Bis 13',('M','L','M','M','M'),3)]}
for name,rows in strips.items(): heights[name]=41*len(rows)+14
def diagram(k,y):
 if k not in strips:return earlierDiagram(k,y)
 for i,(tag,row,mark) in enumerate(strips[k]):
  v=y-37-41*i
  txt(L,v+12,tag,'T',11,teal)
  for j,t in enumerate(row):
   d=(W-102)/len(row);u=L+102+j*d
   bg=och if mark==j or t=='×' else (navy if t=='M' else teal if t=='L' or k=='squares' else ice)
   box(u,v,d-3,36,bg);txt(u+d/2-1.5,v+12,t,'T',13,white if bg in (navy,teal) else navy,1)
 return heights[k]
draw_old=diagram
heights.update(ink=276,twoages=138)
def diagram(k,y):
 if k=='twoages':
  for j,x in enumerate((89,257)):
   v=y-46-50*j
   txt(L,v+12,['Bis 216','Über 216'][j],'T',12,teal)
   for i in range(3):
    u=L+116+i*85
    box(u,v,80,40,[ice,navy,och][i])
    txt(u+40,v+14,x+i,'T',14,white if i==1 else navy,1)
   txt(w-L,v+12,'7 × '+str((x+2)//7),'T',13,gold,2)
  txt(L,y-118,'Die dunkle Mitte ist schon markiert. Gold zeigt den Treffer der 7.','S',11,teal)
 elif k=='ink':
  for j,start in enumerate((159972,3090)):
   top=y-138*j
   txt(L,top-14,'STREIFEN  '+'AB'[j],'T',11,teal)
   for i in range(5):
    u=L+82+i*78;t=start+6*i
    txt(u+38,top-14,f'{t}','T',11,navy,1)
    for r,p in enumerate((5,7,11,13)):
     v=top-45-r*24
     box(u,v,76,22,ice if not j else sand)
     if not i:txt(L,v+7,'Filter '+str(p),'S',11)
     if (t*t-1)%p==0:dot(u+38,v+11,5,teal if not j else gold)
 else:return draw_old(k,y)
 return heights[k]

heights['historisch']=133
baseDiagram=diagram
def diagram(k,y):
 if k=='historisch':
  c.drawImage('E5.png',L,y-104,W,101)
  txt(L,y-118,'E5    /    Birke Heeren, 11. Januar 2007','T',10,teal)
  return 133
 if k in additions:return added(k,y)
 return baseDiagram(k,y)
