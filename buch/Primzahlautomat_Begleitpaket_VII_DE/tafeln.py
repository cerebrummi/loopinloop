from PIL import Image
import fenster, math
daten=fenster.run()
assert [next(i for i,v in daten.items() if i>=1000 and v[4]==m) for m in (-28,76)]==[99237,199635]
bilder=[
('expanded',W,'Die ersten vier Zustände'),
('fig_stability_zone_intuition',365,'Spielsteine und Bandanfänge'),
('fig2_cyclic_tape',232,'Drehung des Sechserrings'),
('fig3_tape_width',401,'Primstufen bis 97, beide Achsen logarithmisch'),
('fig4_transition_rules',310,'Wechsel zwischen Buchstaben'),
('fig_automaton_sieves',W,'Die Schritte 2, 3, 4 und 5'),
('stability_zone',446,'Die Stabilitätszone bis Schritt 11'),
('fig_frozen_window',420,'Umschaltung nach Schritt 18'),
('fig5_amount_letters',W,'Vollständige Buchstaben in der Stabilitätszone'),
('CA_shattered_dust',W,'Bandfolge, Zuordnung der Zeilen durch Vergleich'),
('fig6_fractal_dimension',205,'Historische Bezeichnung des Quotienten')]
sized={name:height for name,height in zip(['Ring','Breite','Kinder','Spalte','Fenster','Rennen','Staub'],[88,172,193,201,114,192,122])}
def bild(name,y,draw):
 if name.startswith('alt'):
  num=int(name[3:]);file,b,cap=bilder[num-1];file='Originale/'+file+('.webp' if num==1 else '.png')
  with Image.open(file) as im: a,d=im.size
  hh=b*d/a
  if draw:
   c.drawImage(file,(w-b)/2 if num not in (1,11) else L,y-hh,b,hh,mask='auto')
   if num==11:
    u=L+268;v=y-221;ww=190;graphheight=152
    txt(L+236,y-24,'NEU    /    Ausschnitt der Messreihe','T',11,teal)
    txt(L+236,y-43,'Ein Wert je 1 000 Stufen ab 50 000','S',10)
    Y=lambda z:v+(z-.916)*graphheight/.003
    X=lambda n:u+(n-50000)*ww/200000
    for b in [.916,.917,.918,.919]:
     line(u,Y(b),u+ww,Y(b),'#CADAD9',.7);txt(u-4,Y(b)-3,('%.3f'%b).replace('.',','),'S',8.5,navy,2)
    for n in range(51000,250001,1000):
     line(X(n-1000),Y(daten[n-1000][5]),X(n),Y(daten[n][5]),teal,1.1)
    for n in (50000,150000,250000):
     dot(X(n),Y(daten[n][5]),2.7,gold);txt(X(n),v-15,f'{n:,}'.replace(',',' '),'S',9,navy,1)
    txt(L+236,y-268,'Die engere Skala zeigt, wie langsam','S',11)
    txt(L+236,y-284,'sich der Quotient verändert.','S',11)
    txt(L+236,y-305,'Am rechten Rand liegt er bei 0,91854.','T',10,teal)
   txt(L,y-hh-16,'ORIGINAL  '+str(num).zfill(2)+'    /    '+cap,'T',9.5,teal)
  return hh+32
 k=name[3:];height=sized[k]
 if not draw:return height
 if k in ['Ring','Staub']:
  for j in [0,1]:
   dy=26 if k=='Ring' else 41;v=y-(j+1)*(dy+4)
   txt(L,v+dy/2-4,'n = '+str(j+3),'T',11,teal)
   pattern(L+53,v,6,W-53,[(x,'L' if gcd(x,6)==1 else 'M') for x in range(4+j,10+j)],dy=dy)
  txt(L,y-height+10,'NEU    /    Beide Zeilen enthalten zwei L. Der Lesebeginn wandert um eine Stelle.','S',10,teal)
 if k=='Kinder':
  for j,s in enumerate(['aaaaabc','bbbbbbd','ccccccd','ddddddd']):
   z=y-35-39*j;u=L+75;dx=(W-75)/7
   txt(L,z+11,'aus '+s[0],'T',12,navy)
   for i,a in enumerate(s):
    box(u+dx*i,z,dx-3,31,ice if a==s[0] else sand)
    txt(u+dx*(i+.5)-1,z+11,a,'B',14,teal if a==s[0] else gold,1)
   c.setStrokeColor(col(teal));c.setLineWidth(1);c.rect(u,z,dx*s.count(s[0])-3,31)
  txt(L,y-173,'NEU    /    Grün gerahmt bleibt das Elternzeichen erhalten. Gold kennzeichnet einen Wechsel.','S',10,teal)
 if k=='Spalte':
  for i,t in enumerate(['ausgegeben','frei','frei','frei','frei']):
   dx=W/5;u=L+i*dx;txt(u+dx/2,y-14,t,'T',10,gold if not i else teal,1)
   for j in range(4):
    a=5+6*i+30*j;z=y-55-35*j
    box(u,z,dx-3,32,(och if j==0 else pale) if not i else ice)
    txt(u+dx/2,z+11,a,'T',13,teal if i else navy,1)
  txt(L,y-179,'NEU    /    Grau zeigt die weiteren Treffer der 5. Die vier grünen Spalten überleben den Filter.','S',10,teal)
 if k=='Fenster':
  for i,(l,r,n) in enumerate([(19,510528,18),(250001,499999,250000)]):
   u=L+97;dx=(W-97)/510510;z=y-23-i*43
   box(u,z,dx*510510,13,pale);box(u+(l-19)*dx,z,(r-l+1)*dx,13,teal if not i else och)
   txt(L,z+2,'n = '+f'{n:,}'.replace(',',' '),'T',10)
   txt(u+(l-19)*dx,z-12,f'{l:,}'.replace(',',' '),'S',10);txt(u+(r-18)*dx,z-12,f'{r:,}'.replace(',',' '),'S',10,navy,2)
  txt(L,y-98,'NEU    /    Oben der gespeicherte Bereich, unten die zuletzt ausgewertete Zone.','S',10,teal)
 if k in ['Breite','Rennen']:
  race=k=='Rennen';u=L+32;v=y-height+47;ww=W-50;hh=height-61
  x=lambda a:u+ww*((a-1000)/249000 if race else (a-1)/29)
  yy=lambda a:v+hh*((a+30)/110 if race else a/10)
  for b in ([-20,0,20,40,60,80] if race else [0,2,4,6,8,10]):
   txt(u-6,yy(b)-3,str(b),'S',9,navy,2);line(u,yy(b),u+ww,yy(b),navy if not b else '#D1DEDF',.55)
  for a in ([1000,50000,100000,150000,200000,250000] if race else [1,5,10,15,20,25,30]):
   txt(x(a),v-13,f'{a:,}'.replace(',',' '),'S',9,navy,1)
  if not race:
   b=0
   for a in range(2,31):
    line(x(a-1),yy(b),x(a),yy(b),teal,1.8)
    if all(a%i for i in range(2,a)):
     nb=b+math.log10(a);line(x(a),yy(b),x(a),yy(nb),teal,1.8);b=nb;dot(x(a),yy(b),2.6,gold)
   label='NEU    /    Waagerecht die Stufe n, senkrecht der Zehnerlogarithmus der Breite.'
  else:
   prev=None
   for a in range(1000,250000,1000):
    t=[daten[i][4] for i in range(a,a+1000)];vals=[min(t),sum(t)/1000,max(t)]
    if prev:
     for j in range(3):line(x(a-500),yy(prev[j]),x(a+500),yy(vals[j]),[gold,teal,'#647D9B'][j],1.3 if j==1 else .6)
    prev=vals
   label='NEU    /    b − c je 1 000 Stufen. Minimum in Braun, Mittel in Grün, Maximum in Blau.'
  txt(L,y-18,label,'S',10,teal)
 return height
