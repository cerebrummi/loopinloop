import fitz,json,secrets
from pathlib import Path
d=fitz.open('Kern.pdf')
guide,end=json.load(open('seiten.json'))
assert end==len(d)
roman='0 I II III IV V VI VII VIII IX X XI XII XIII XIV XV XVI'.split()
toc=d.get_toc()
color=(0,.41,.38)
def nav(n,x,y,label,to):
 p=d[n-1]
 length=p.insert_text((x,y),label,fontname='IPB',fontfile='Schriften/artifacts/ibm-plex-sans/IBMPlexSans_700Bold.ttf',fontsize=9,color=color)
 p.insert_link(dict(kind=1,page=to-1,to=fitz.Point(0,0),**{'from':fitz.Rect(x-3,y-11,x+106,y+5)}))
for i,(r,title,_,_) in enumerate(json.load(open('Quellen/index.json'))):
 a=fitz.open(f'Quellen/{i+1}.pdf')
 offset=len(d)
 d.insert_pdf(a,links=False)
 toc.append([1,r+'   '+title,offset+1])
 for k,t,n in a.get_toc():toc.append([k+1,t,offset+n])
 idx=guide+i//2
 nav(idx,215+147*(i%2),810,'Original '+r+'     /     '+str(offset+1),offset+1)
 for j,p in enumerate(a):
  n=offset+j+1
  nav(n,60,37,'Kurzfassung '+r+'     /     '+str(idx),idx)
  nav(n,258,37,'Zum Inhalt',3)
  nav(n,430,37,'Artikel '+r+'     /     '+str(n),offset+1)
  d[n-1].draw_line((60,46),(535,46),color=(.73,.85,.82),width=.65)
  for l in p.get_links():
   if l['kind']==2:d[n-1].insert_link(dict(kind=2,uri=l['uri'],**{'from':l['from']}))
   else:
    t=l['page'];u=int(t)-1 if isinstance(t,str) else t
    assert 0<=u<len(a)
    d[n-1].insert_link(dict(kind=1,page=offset+u,to=fitz.Point(0,0),**{'from':l['from']}))
d.insert_pdf(fitz.open('Ende.pdf'))
toc.append([1,'Eine Einladung',len(d)])
nav(len(d),60,810,'Zum Inhalt',3)
nav(3,396,760,'Zur Einladung   '+str(len(d)),len(d))
d.set_toc(toc)
d.set_metadata(dict(title='Der Primzahlautomat – Wie ich die Primzahlen kennenlernte',author='Birke Heeren',subject='Deutsche Leseausgabe VII mit englischen Originalarbeiten'))
d.xref_set_key(d.pdf_catalog(),'Lang','(de-DE)')
d.subset_fonts()
file='Der_Primzahlautomat_VII_DE.pdf'
d.save(file,garbage=2,deflate=True,encryption=fitz.PDF_ENCRYPT_AES_256,owner_pw=secrets.token_hex(20),user_pw='',permissions=fitz.PDF_PERM_PRINT|fitz.PDF_PERM_PRINT_HQ|fitz.PDF_PERM_ACCESSIBILITY|fitz.PDF_PERM_COPY)
v=fitz.open(file)
assert not v.needs_pass and not v.permissions & (fitz.PDF_PERM_MODIFY|fitz.PDF_PERM_ANNOTATE|fitz.PDF_PERM_FORM|fitz.PDF_PERM_ASSEMBLE)
ln=0
for p in v:
 assert p.get_text().strip() and '�' not in p.get_text(),p.number
 for l in p.get_links():
  ln+=1
  if l['kind']==1:assert 0<=l['page']<len(v)
  if l['kind']==4:assert 1<=int(l['page'])<=len(v)
print(len(v),ln,v.metadata['encryption'])
for i in [1,3,11,101,141,149,len(v)]:v[i-1].get_pixmap(matrix=fitz.Matrix(.6,.6)).save('/tmp/aus%d.png'%i)
