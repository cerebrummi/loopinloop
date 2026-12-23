from pathlib import Path
import hashlib,subprocess,sys
forms=[s[1:] for s in Path('Mathematik.txt').read_text(encoding='utf8').splitlines() if s.startswith('$')]
tex=r'''\documentclass[12pt]{article}
\usepackage{amsmath,amssymb,xcolor}
\definecolor{ink}{HTML}{112F40}
\input{glyphtounicode}\pdfgentounicode=1
\pagestyle{empty}\setlength{\textwidth}{650pt}\setlength{\oddsidemargin}{-60pt}\pdfpagewidth=690pt
\begin{document}\color{ink}
'''+ '\n'.join(r'\noindent$\displaystyle '+f+r'$\newpage' for f in forms)+r'\end{document}'
def prepare():
 key=hashlib.sha256(tex.encode()).hexdigest()
 if not Path('Formeln.pdf').exists() or not Path('stamp').exists() or Path('stamp').read_text()!=key:
  Path('Formeln.tex').write_text(tex,encoding='utf8')
  subprocess.run(['pdflatex',*sys.argv[1:],'-interaction=nonstopmode','-halt-on-error','Formeln.tex'],check=True,stdout=open('Formeln.build','w'))
  Path('stamp').write_text(key)
if __name__=='__main__':prepare()
