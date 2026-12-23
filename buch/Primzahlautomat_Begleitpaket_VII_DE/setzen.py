from reportlab.pdfgen.canvas import Canvas
from reportlab.lib.pagesizes import A4
from reportlab.pdfbase import pdfmetrics as fm
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.lib.colors import HexColor as col
from reportlab.platypus import Paragraph
from reportlab.lib.styles import ParagraphStyle
from math import gcd,prod
import os,sys
D=os.environ.get("SCHRIFTEN","Schriften/" if os.path.isdir("Schriften") else "/usr/share/fonts/truetype/")
for key,file in dict(R='artifacts/lora/Lora_400Regular',B='artifacts/lora/Lora_700Bold',S='artifacts/ibm-plex-sans/IBMPlexSans_400Regular',T='artifacts/ibm-plex-sans/IBMPlexSans_700Bold',M='dejavu/DejaVuSans').items():
 fm.registerFont(TTFont(key,D+file+'.ttf'))
w,h=A4
import fitz,formeln,re
formeln.prepare()
mathdoc=fitz.open("Formeln.pdf")
regions={}
for f,pg in zip(formeln.forms,mathdoc):
 rect=fitz.Rect()
 for kind,r in pg.get_bboxlog():rect.include_rect(r)
 regions[f]=(pg.number,rect+(-2,-2,2,2))
overlays=[]
c=Canvas('Rohsatz.pdf' ,pagesize=A4)
c.setTitle('Der Primzahlautomat | Wie ich die Primzahlen kennenlernte')
c.setAuthor('Birke Heeren · Buchfassung mit ChatGPT')
navy='#112F40';teal='#006962';aqua='#B8E5D8';ice='#E6F3EF';och='#F5B456';gold='#985716';sand='#FFF2DE';pale='#F1F4F5';white='#FFFFFF'
L=60; W=w-2*L
def box(x,y,a,b,k):
 c.setFillColor(col(k));c.rect(x,y,a,b,fill=1,stroke=0)
def txt(x,y,s,f='S',size=11,k=navy,align=0):
 c.setFillColor(col(k));c.setFont(f,size)
 [c.drawString,c.drawCentredString,c.drawRightString][align](x,y,str(s))
def line(x,y,a,b,k=teal,d=1):
 c.setStrokeColor(col(k));c.setLineWidth(d);c.line(x,y,a,b)
def dot(x,y,r,k):
 c.setFillColor(col(k));c.circle(x,y,r,stroke=0,fill=1)
def pattern(x,y,n,m,arr,mark=(),dy=28):
 dx=m/len(arr)
 for i,a in enumerate(arr):
  u=x+i*dx;bg=och if i in mark else teal if a[1]=='L' else pale
  box(u,y,dx-2,dy,bg);fg=white if bg==teal else navy
  txt(u+dx/2-1,y+dy/2-(10 if dy>32 else 4),a[1],'T',12,fg,1)
  if dy>32:txt(u+dx/2-1,y+dy-12,a[0],'S',9,fg,1)
def diagram(name,y):
 x=L;m=W
 if name=='head':
  pattern(x,y-48,6,m,[(i,k) for i,k in enumerate('LMLMMM',5)],dy=43)
  txt(x,y-65,'Kopf des Bandes','T',10,teal);txt(x+m,y-65,'Nach der 10 folgt wieder die erste Zelle.','S',10,teal,2);return 80
 if name=='five':
  for j in range(5):
   pattern(x,y-38-39*j,6,m,[(i,'L' if gcd(i,6)==1 else 'M') for i in range(6+j*6,12+j*6)], [i for i in range(6) if 6+j*6+i in (25,35)],36)
  txt(x,y-211,'Vor dem Streichen    /    Grün und Gold zeigen L. Die beiden goldenen L werden gleich zu M.','T',10,teal);return 227
 if name=='letters':
  for j,(a,s,desc) in enumerate(zip('abcd',['LMLMMM','LMMMMM','MMLMMM','MMMMMM'],['beide Seiten frei','links frei','rechts frei','beide getroffen'])):
   v=y-28-j*30;txt(x+4,v+5,a,'B',17,teal);pattern(x+32,v,6,281,list(enumerate(s)),dy=26);txt(x+328,v+8,desc,'S',12)
  return 139
 if name=='tree':
  txt(w/2,y-14,'5 modulo 6','T',12,teal,1)
  for j in range(5):
   u=x+(j+.5)*m/5;line(w/2,y-20,u,y-60,teal if j else gold)
   dot(u,y-72,15,teal if j else och);txt(u,y-76,5+6*j,'T',12,white if j else navy,1)
   txt(u,y-102,'getroffen' if not j else 'frei','S',10,navy,1)
  return 118
 if name=='bars':
  for j,(p,a,b) in enumerate([(3,1,1),(5,3,5),(7,15,35),(11,135,385),(13,1485,5005)]):
   v=y-18-j*21;txt(x,v+2,'bis '+str(p),'T',10);box(x+50,v,m-157,12,pale);box(x+50,v,(m-157)*a/b,12,teal);txt(x+m,v+2,f'{a} von {b}','T',10,teal,2)
  return 121
 if name=='product':
  box(x,y-113,m,108,ice)
  for j,(s,d) in enumerate([('167 × 169','Breite 210'),('13 × 2 171','Breite 2 310')]):
   u=x+m*(.25+.5*j);txt(u,y-22,d,'T',10,teal,1);txt(u,y-44,s,'B',17,navy,1);line(u,y-51,w/2,y-71,teal)
  txt(w/2,y-97,'28 223','B',21,teal,1);return 128
 if name=='seven':
  for j,t in enumerate([1,7,11,13,17,19,23,29]):
   u=x+j*49+83;box(u,y-52,46,49,och if t%7==1 else ice);txt(u+23,y-20,t,'T',12,navy,1);txt(u+23,y-44,t%7,'T',12,teal,1)
  txt(x,y-20,'Platz','T');txt(x,y-44,'Rest','T');return 69
 if name=='zone':
  pattern(x,y-46,16,m,[(i,'L' if gcd(i,510510)==1 else 'M') for i in range(18,34)],dy=44)
  u=x+m*11/16;box(u,y-52,3*m/16-2,4,och);txt(u+1.5*m/16,y-67,'29 und 31','T',10,gold,1);return 81
 if name=='dust':
  for j,label in enumerate(['Band ab der nächsten Zahl','Ordnung nach Abstammung']):
   v=y-14-j*109;txt(x,v,label,'T',11,teal)
   for i,p in enumerate([2,3,5,7]):
    n=prod([2,3,5,7][:i+1]);v-=19;txt(x,v,'bis '+str(p),'S',10);b=(m-52)/n
    box(x+52,v-3,b*n,13,pale)
    for r in range(n):
     if gcd(r,n)!=1:continue
     a=(r-p-1)%n
     if j:
      a=0;t=r
      for q in [2,3,5,7][:i+1]:a=a*q+t%q;t//=q
     box(x+52+b*a,v-3,b,13,teal if not j else gold)
  return 224
 raise ValueError(name)
exec(open("tafeln.py",encoding="utf8").read())
roman=['0', 'I', 'II', 'III', 'IV', 'V', 'VI', 'VII', 'VIII', 'IX', 'X', 'XI', 'XII', 'XIII', 'XIV', 'XV', 'XVI', 'XVII', 'XVIII', 'XIX', 'XX']
exec(open("bilder.py").read())
pages=[]
for block in open('Buch.txt',encoding='utf8').read().split('@')[1:]:
 a,*body=block.strip().split('\n');num,title=a.split('|')
 if num: ch=title
 pages.append((num,title,ch,body))
base=pages
pages=[]
bstarts={}
chapters={}
deep=set()
mat=open("Mathematik.txt",encoding="utf8").read().split("@")[1:]
for idx,pg in enumerate(base):
 a,title,ch,body=pg
 if a: key=a
 if key.isdigit():chapters[len(pages)+2]=key
 pages.append(pg)
 if key.isdigit() and base[idx+1][0]:
  bstarts[key]=len(pages)+2
  for item in mat:
   h1,*lines=item.strip().splitlines()
   n,cap=h1.split("|")
   if n!=key:continue
   deep.add(len(pages)+2);chapters[len(pages)+2]=key
   pages.append(("",cap,ch,lines))
  titel,frage,tipp,antwort,weiter=open('Aufgaben.txt').read().splitlines()[int(key)-1].split('|')
  deep.add(len(pages)+2);chapters[len(pages)+2]=key
  pages.append(("",titel,ch,["#Zum Ausprobieren",frage,"#Eine Hilfe",tipp,"#Zum Vergleichen",antwort,">"+weiter]))
imgpages={int(t[4:]):(n,title,chapters[n]) for n,(_,title,ch,body) in enumerate(pages,2) for t in body if t.startswith("!alt")}
indexpage=next(i for i,q in enumerate(pages,2) if q[0]=="Bildtafeln")
refpage=next(i for i,q in enumerate(pages,2) if q[0]=="Literatur")
box(0,0,w,h,navy)
txt(L,756,'BIRKE HEEREN','T',16,aqua)
txt(L,661,'Der','R',39,white);txt(L,600,'Primzahlautomat','B',49,white)
txt(L,551,'Wie ich die Primzahlen kennenlernte','S',23,och)
for j in range(15):
 for i in range(30):
  a=30*j+i+1;live=gcd(a,210)==1;pair=live and (gcd(a-2,210)==1 or gcd(a+2,210)==1)
  dot(L+8+(W-16)*i/29,459-18*j,5 if live else 1.7,och if pair else aqua if live else '#426576')
txt(L,133,'Shift (S), Expand (X), Filter (F)','B',17,white)
line(L,105,w-L,105,'#426576')
txt(L,78,'DEUTSCHE LESEAUSGABE VII    /    MIT FORSCHUNGSANHANG','T',10,aqua);txt(w-L,78,'22. Dezember 2026','S',11,aqua,2)
c.showPage()
def toc(y):
 txt(L,y-2,"Kapitel","T",10,teal);txt(w-L-69,y-2,"A   Beispiele","T",10,teal,2);txt(w-L,y-2,"B   Beweise","T",10,gold,2);y-=12
 for n,(a,t,_,_) in enumerate(pages,2):
  if not a or a=='Inhalt':continue
  txt(L,y-18,roman[int(a)] if a.isdigit() else '•','T',13,teal)
  txt(L+39,y-18,('Literatur zu den Kapiteln I bis XX' if a=='Literatur' else t),'R',13.5);txt(w-L-69,y-18,n,'T',13,teal,2)
  c.linkRect('',f'page{n}',(L,y-21,w-L-53,y-4),relative=0,thickness=0)
  if a in bstarts:
   txt(w-L,y-18,bstarts[a],'T',13,gold,2)
   c.linkRect('',f'page{bstarts[a]}',(w-L-48,y-21,w-L,y-4),relative=0,thickness=0)
  line(L,y-24,w-L,y-24,'#D6E4E2',.6);y-=17.25
 txt(L,y-21,'Zur Buchfassung','T',12,teal)
 for j,s in enumerate(['Automat, Gitter und Forschungsfragen von Birke Heeren. Frühere Entwürfe mit Claude.', 'Text, Satz, Diagramme und Gitterprüfung mit ChatGPT. Die Punkte auf dem Umschlag', 'zeigen die Zahlen 1 bis 450 nach den Filtern bis 7. Gold markiert freie Paarseiten.']):
  txt(L,y-39-15*j,s,'S',11)
def table(rows,y,scale):
 n=len(rows[0]);fsize=11.6*scale
 widths=[max(fm.stringWidth(row[i],'T',fsize) for row in rows)+14 for i in range(n)]
 if sum(widths)>W:
  fsize*=(W-14*n)/(sum(widths)-14*n);widths=[max(fm.stringWidth(row[i],'T',fsize) for row in rows)+14 for i in range(n)]
 widths=[v+(W-sum(widths))/n for v in widths]
 for j,row in enumerate(rows):
  y-=26*scale;box(L,y,W,26*scale,teal if j==0 else pale if j%2 else ice);x=L
  for i,t in enumerate(row):
   txt(x+6,y+(26*scale-fsize)/2+1.6,t,'T' if i*j==0 else 'S',fsize,white if j==0 else navy);x+=widths[i]
 return y-15*scale
def compose(body,scale,draw):
 y=681;idx=0
 while idx<len(body):
  t=body[idx];idx+=1
  if t=='!toc':
   if draw:toc(y)
   return 83
  if t.startswith(('!alt','!neu')):
   y-=bild(t[1:],y,draw)
  elif t=='!index':
   for i,(file,_,title) in enumerate(bilder,1):
    n,_,ch=imgpages[i]
    if draw:
     box(L,y-31,W,30,ice if i%2 else pale)
     txt(L+7,y-20,str(i).zfill(2),'T',10,teal);txt(L+35,y-20,title,'S',11)
     txt(w-L-45,y-20,'Kap. '+ch,'T',10,teal,2);txt(w-L-7,y-20,n,'T',11,teal,2)
     c.linkRect('',f'page{n}',(L,y-31,w-L,y),relative=0,thickness=0)
    y-=32
   y-=12
  elif t.startswith('~'):
   link,cap=t[1:].split('|')
   if draw:
    txt(L,y-9,cap,'T',10,teal)
    c.linkURL(link,(L,y-13,L+fm.stringWidth(cap,'T',10),y+3),relative=0,thickness=0)
   y-=22
  elif t[0]=='!':
   y-=diagram(t[1:],y) if draw else {**heights,'head':80,'five':227,'letters':139,'tree':118,'bars':121,'product':128,'seven':69,'zone':81,'dust':224}[t[1:]]
  elif t[0]=='|':
   rows=[t[1:].split('|')]
   while idx<len(body) and body[idx][0]=='|':rows.append(body[idx][1:].split('|'));idx+=1
   y=table(rows,y,scale) if draw else y-(26*len(rows)+15)*scale
  elif t[0]=='$':
   page,rect=regions[t[1:]]
   factor=min(1.11*scale,(W-20)/rect.width)
   height=rect.height*factor
   if draw:
    box(L,y-height-15,W,height+15,'#F1F6F5')
    box(L,y-height-15,2,height+15,teal)
    overlays.append((no,page,rect,fitz.Rect((w-rect.width*factor)/2,h-y+7,(w+rect.width*factor)/2,h-y+7+height)))
   y-=height+26
  elif t[0]=='=':
   a=t[1:];size=min(14.5*scale,(W-15)/fm.stringWidth(a,'M',1))
   if draw:box(L,y-39*scale,W,39*scale,ice);txt(w/2,y-24*scale,a,'M',size,teal,1)
   y-=53*scale
  else:
   font,sz,lead,k,margin='R',12.15,18,navy,0
   if t[0]=='#':font,sz,lead,k='T',15,20,teal;t=t[1:];y-=4*scale
   elif t[0]=='>':font,sz,lead,margin='B',12.5,18.3,15;t=t[1:]
   t=t.replace('<','&lt;').replace('>','&gt;')
   cmap=fm.getFont(font).face.charWidths
   t=''.join(z if ord(z) in cmap else '<font name="M">'+z+'</font>' for z in t)
   p=Paragraph(t,ParagraphStyle('P',fontName=font,fontSize=sz*scale,leading=lead*scale,textColor=col(k)))
   b=p.wrap(W-2*margin,1000)[1]
   if margin and draw:box(L,y-b-17,W,b+17,sand);box(L,y-b-17,3,b+17,och)
   y-=b+(8 if margin else 0)
   if draw:p.drawOn(c,L+margin,y)
   y-=(6 if font=='T' else 10)*scale+(10 if margin else 0)
 return y
guide=next(i for i,q in enumerate(pages,2) if q[0]=="Forschung")
for no,(a,title,ch,body) in enumerate(pages,2):
 c.bookmarkPage('page'+str(no));c.addOutlineEntry(title,'page'+str(no),level=0 if a else 1)
 txt(L,798,'DER PRIMZAHLAUTOMAT','T',9,teal);txt(w-L,798,('Literatur' if refpage<=no<guide else ch),'S',10,navy,2);line(L,784,w-L,784,'#BFDAD5',.8)
 label=("Literatur" if refpage<=no<guide else (a or ch)).upper()
 if no in deep:
  dest=next(i for i in chapters if chapters[i]==chapters[no])
  txt(w-L,754,"Zum Beispiel   "+str(dest),"T",9,teal,2)
  c.linkRect("",f"page{dest}",(w-L-100,748,w-L,767),relative=0,thickness=0)
 if no>=guide:label="C     /     FORSCHUNG     /     DEUTSCHE KURZFASSUNGEN"
 if no in chapters:
  label="KAPITEL  "+roman[int(chapters[no])]+("     /     B     MATHEMATISCHE VERTIEFUNG" if no in deep else "     /     A     ANSCHAULICH ERKLÄRT")
  if no not in deep:
   dest=bstarts[chapters[no]];txt(w-L,754,"Zum Beweisgang   "+str(dest),"T",9,gold,2)
   c.linkRect("",f"page{dest}",(w-L-110,748,w-L,767),relative=0,thickness=0)
 txt(L,754,label,'T',10,gold if no in deep else teal)
 c.linkRect("","page3",(L,23,L+126,45),relative=0,thickness=0)
 txt(L,707,title,'B',min(30,W/fm.stringWidth(title,'B',1)),navy)
 line(L,52,w-L,52,'#BFDAD5',.7);txt(L,32,'Birke Heeren     /     Zum Inhalt','S',9,teal);txt(w-L,31,f'{no:02}','T',12,teal,2)
 if no in chapters:
  txt(w-L-40,32,"Bildtafeln     /     Literatur","S",9,teal,2)
  txt(225,32,"Forschungsarbeiten","T",9,teal)
  c.linkRect("",f"page{guide}",(218,23,331,45),relative=0,thickness=0)
  target=refpage+([0,0,0,1,1,1,2,2,3]+[4]*11)[int(chapters[no])-1]
  for idx,pg in enumerate((indexpage,target)):
   c.linkRect("",f"page{pg}",(w-L-148+idx*55,23,w-L-93+idx*55,45),relative=0,thickness=0)
 scale=1.08
 while compose(body,scale,False)<62 and scale>.72:scale-=.005
 print(no,round(scale,3),round(compose(body,scale,True)),title)
 c.showPage()
c.save()
import json
json.dump([guide,len(pages)+1],open('seiten.json','w'))
c=Canvas('Ende.pdf',pagesize=A4)
txt(L,798,'DER PRIMZAHLAUTOMAT','T',9,teal)
line(L,784,w-L,784,aqua)
txt(L,705,'Eine Einladung','B',32)
compose(['Am Anfang waren da ein paar Papierstreifen, die Wellen aus der Ozeanographie und die Neugier einer Biologin auf die nächste Generation.','Immer wieder wollte ich wissen, was aus den Kindern wird. Ich konnte sie zählen. Ich konnte einer Familie über beliebig viele Generationen folgen. Aber wo würde ein überlebendes Paar auftauchen?','Erinnerst du dich an die 167 und die 169? Ein einziges kleines Quadrat hat das Schicksal dieses Paars entschieden. Elf Zweige seiner Familie haben denselben Filter überstanden. Welche ihrer Nachkommen erreichen das Fenster gemeinsam?','Ich würde die beiden Papierstreifen aus Kapitel XX aufheben. Auf dem einen ließ der siebte Punkt noch eine Öffnung. Auf dem anderen nicht. Was können uns die Stellen verraten, an denen die Punkte zusammenfallen?','Meine Freundin im Sandkasten hatte recht. Primzahlen sind interessant.','Die Zwillingsprimzahlvermutung ist offen. Meine Suche konnte ich nicht zu Ende bringen.','Birke Heeren'],1.05,True)
txt(w/2,125,'Vielleicht möchtest du weiterforschen.','B',20,teal,1)
c.showPage()
c.save()
out=fitz.open("Rohsatz.pdf")
for n,k,src,dst in overlays:out[n-1].show_pdf_page(dst,mathdoc,k,clip=src)
out.save("Kern.pdf",garbage=4,deflate=True)
