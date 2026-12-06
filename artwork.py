from PIL import Image,ImageDraw
from pathlib import Path
import random, math
P=Path(__file__).parent/'resources/pixel'
# Each product is drawn independently on a transparent 48px canvas.
colors=['#e98a46','#e85b53','#49b7df','#e6a43a','#c54754','#91c9e6','#bd7142','#ed91b4','#e3b447','#b2bcc8','#8451a8','#df7baf','#e6bc72','#ce82af','#55b9b0','#9ac94b','#b27840','#8c6dba','#5394b8','#e9b940','#865b43','#d38d4f','#aa75de','#65a66a','#bb583b','#78bd75','#73b2df','#d99a47','#5c8bcc','#565f77','#9b83bf','#df9c6d','#9d506b','#82ad72','#c54f4d']
O='#45352e'; W='#fff1d1'
for i,col in enumerate(colors):
 im=Image.new('RGBA',(48,48));d=ImageDraw.Draw(im)
 def r(b,f,edge=None):d.rectangle(b,fill=f,outline=edge,width=2 if edge else 1)
 def p(pts,f):d.polygon(pts,fill=f,outline=O,width=2)
 def box(x=7,y=9,w=34,h=31):r((x,y,x+w,y+h),col,O);r((x+3,y+3,x+w-3,y+6),W);r((x+5,y+12,x+w-5,y+h-5),W);r((x+7,y+14,x+w-7,y+17),col)
 def bottle():p([(18,4),(30,4),(30,10),(35,16),(35,42),(13,42),(13,16),(18,10)],col);r((18,3,30,8),O);r((16,20,32,32),W);r((19,22,29,25),col);r((16,12,18,17),'#ffffff')
 def can():r((12,6,36,42),col,O);d.ellipse((12,3,36,12),fill='#d8d9d2',outline=O,width=2);r((16,16,19,34),W);r((23,19,32,28),W);r((24,21,30,23),col)
 if i==0:p([(24,5),(43,39),(5,39)],W);r((16,24,32,39),'#344b40');r((21,11,26,14),'#f3d6a4')
 elif i in (1,20):p([(8,12),(40,12),(35,43),(13,43)],col);d.ellipse((6,5,42,17),fill=W,outline=O,width=2);r((16,23,32,31),W);d.line((19,26,29,26),fill=O,width=2)
 elif i in (2,4,17,25,32):bottle()
 elif i in (8,15):can()
 elif i in (3,10,26,31):p([(8,5),(40,5),(37,13),(40,40),(8,40),(11,13)],col);r((11,9,37,12),W);d.ellipse((15,17,33,34),fill=W,outline=O,width=2);d.ellipse((19,21,29,29),fill=col)
 elif i==5:p([(11,15),(11,43),(36,43),(36,15),(29,5),(18,5)],W);r((13,20,34,34),col);r((16,6,31,10),col)
 elif i in (6,24):r((4,12,44,40),O);r((7,15,41,37),W);r((9,17,23,35),'#fff8e5');r((25,17,39,25),'#e4a058');r((25,27,39,35),'#63934b');r((9,21,20,25),'#e7d7b5')
 elif i==7:p([(15,23),(33,23),(24,44)],'#d3a15e');d.ellipse((11,5,37,30),fill=col,outline=O,width=2);r((18,10,22,14),W)
 elif i in (9,33):box(12,6,24,36);r((15,9,33,15),col);r((16,29,32,33),O)
 elif i in (11,22):box();d.ellipse((16,17,32,32),fill=col,outline=O,width=2);r((19,22,21,24),O);r((27,22,29,24),O)
 elif i==12:p([(5,36),(23,8),(43,36)],'#e3b475');p([(9,31),(23,12),(39,31)],'#7fa65b');p([(8,27),(23,7),(40,27)],W)
 elif i==13:r((9,35,39,40),O);p([(12,34),(15,16),(33,16),(36,34)],'#eab3b1');r((14,22,34,26),W);d.ellipse((20,9,28,17),fill='#d95755',outline=O)
 elif i in (14,18,23):box(6,14,36,27);r((15,7,33,14),O);r((18,9,30,12),W);r((20,19,28,36),col);r((14,25,34,29),col)
 elif i in (16,34):box(4,12,40,28);r((21,13,27,39),'#e9c36a');r((5,22,43,27),'#e9c36a');p([(24,12),(13,5),(13,13),(24,17),(35,5),(35,13)],col)
 elif i==19:r((4,13,44,35),W,O);r((7,16,40,21),col);[r((9+j*8,25,13+j*8,30),O) for j in range(4)]
 elif i==21:d.ellipse((5,13,43,36),fill=col,outline=O,width=2);[d.line((x,17,x-5,24),fill=W,width=3) for x in (17,25,33)]
 elif i==27:d.ellipse((6,7,33,32),fill=col,outline=O,width=2);d.line((27,26,38,38),fill='#e7cda3',width=7);d.ellipse((32,33,43,43),fill=W,outline=O,width=2)
 elif i==28:p([(3,23),(8,12),(15,7),(24,5),(33,7),(40,12),(45,23)],col);d.line((24,5,24,39,29,43,34,39),fill=O,width=3);d.line((4,23,44,23),fill=O,width=2)
 elif i==29:r((9,6,39,42),col,O);r((16,3,32,7),O);r((15,14,33,27),W);r((23,17,26,24),'#82ab69');r((15,34,19,37),W)
 elif i==30:d.line([(10,8),(10,30),(15,37),(32,37),(37,30),(37,16)],fill=O,width=6);d.line([(10,8),(10,30),(15,37),(32,37),(37,30),(37,16)],fill=col,width=3);r((5,4,15,12),W,O);r((32,8,42,17),W,O)
 else:box()
 im.save(P/f'p{i}.png')
# Twelve independently drawn pixel settings; unchanged original character art is composited at native resolution.
scenes=['living','beach','park','cherry','cabin','train','studio','library','garden','market','cafe','night']
pal=[('#efd1ae','#a97e63'),('#83c9df','#e8cb91'),('#a6d8ba','#83ac6b'),('#f4c1d2','#9bc37c'),('#a1c4d4','#d5b18d'),('#a8c5de','#8e9caa'),('#d5c3e0','#ab8f76'),('#e6c89f','#99775c'),('#b7d8ae','#75a65d'),('#f0d1a0','#b49071'),('#efd5bb','#bd977e'),('#455374','#786481')]
def scene(i):
 rng=random.Random(170+i); im=Image.new('RGB',(480,300));d=ImageDraw.Draw(im); sky,floor=pal[i%12];d.rectangle((0,0,480,300),fill=sky);d.rectangle((0,190,480,300),fill=floor)
 def rect(b,c,o=None):d.rectangle(b,fill=c,outline=o,width=2 if o else 1)
 def tree(x,y,leaf='#6b9e69'):
  rect((x-5,y,x+5,y+60),'#805c45');
  for a,b,r in [(-17,-10,18),(16,-10,18),(0,-24,22),(0,2,25)]:d.ellipse((x+a-r,y+b-r,x+a+r,y+b+r),fill=leaf,outline='#506b4d')
 def window(x,y,w,h):
  rect((x,y,x+w,y+h),'#8e6248',O);rect((x+5,y+5,x+w-5,y+h-5),'#a9d7e6');rect((x+w//2-2,y+4,x+w//2+2,y+h-4),'#a67f62');rect((x+4,y+h//2-2,x+w-4,y+h//2+2),'#a67f62')
 def table(x,y,w=90):rect((x,y,x+w,y+9),'#a16c48',O);rect((x+8,y+9,x+13,y+45),'#79553c');rect((x+w-13,y+9,x+w-8,y+45),'#79553c')
 def shelf(x,y,w=85):
  rect((x,y,x+w,y+115),'#986c4e',O)
  for k in range(3):
   yy=y+9+k*35
   for j in range(7):rect((x+5+j*10,yy+rng.randrange(0,6),x+11+j*10,yy+23),rng.choice(colors),O)
   rect((x+3,yy+25,x+w-3,yy+29),'#d6a675')
 def hills():
  for x in range(-40,500,100):d.polygon([(x,190),(x+75,85+rng.randrange(25)),(x+160,190)],fill='#8fac9b');
  for x in range(0,480,10):rect((x,190,x+9,194),'#90b37d')
 if i in (0,4,6,7,10):
  for y in range(195,300,15):d.line((0,y,480,y),fill='#997a63');
  for x in range(0,480,48):d.line((x,190,x,300),fill='#997a63')
  if i==0:window(32,28,160,105);rect((18,154,170,209),'#779d88',O);rect((24,138,165,173),'#a7c6a4',O);table(178,211,86)
  elif i==4:window(20,30,130,90);rect((180,56,275,192),'#94664b',O);rect((199,118,256,180),'#4d3933',O);d.polygon([(207,173),(219,132),(230,157),(244,141),(250,173)],fill='#f6a149');table(32,200)
  elif i==6:window(35,22,145,100);table(45,166,160);rect((70,124,144,164),'#4e6372',O);rect((75,129,139,156),'#abc9dd');shelf(250,50)
  elif i==7:shelf(14,42,100);shelf(128,42,100);table(45,208,110);rect((68,193,106,207),W,O)
  else:window(25,25,155,100);table(35,185,145);rect((58,174,82,186),W,O);d.ellipse((108,174,144,188),fill='#d69b58',outline=O);shelf(250,48)
 elif i==1:
  rect((0,125,480,203),'#4da9c9');
  for y in range(135,205,12):
   for x in range(rng.randrange(20),480,60):rect((x,y,x+25,y+1),'#d7eef1')
  d.ellipse((350,20,400,70),fill='#fff2ac');d.polygon([(30,145),(96,90),(162,145)],fill='#ef776e',outline=O);rect((94,145,98,234),'#875c48');rect((34,230,160,260),'#f2d7ac',O)
 elif i in (2,3,8):
  hills();
  for x in (25,115,320,450):tree(x,130,'#de8fba' if i==3 else '#6eaa68')
  d.polygon([(160,300),(220,190),(265,190),(360,300)],fill='#d7bc93')
  if i==8:
   for x in (20,82,144):rect((x,205,x+48,255),'#a07a50',O);[d.ellipse((x+j*10,215,x+j*10+7,225),fill='#e3a2b8') for j in range(4)]
  else:rect((35,206,120,217),'#aa7449',O);rect((43,218,49,238),O);rect((105,218,111,238),O)
 elif i==5:
  rect((0,0,480,190),'#c6a78e');window(20,24,205,115);window(250,24,205,115);rect((0,154,480,170),'#7c6572');rect((15,180,185,240),'#617d94',O);rect((25,155,175,191),'#8199ad',O);table(190,218,100)
 elif i==9:
  for x in (12,145,278):
   rect((x,95,x+112,213),'#a87e57',O);d.polygon([(x-5,96),(x+10,57),(x+102,57),(x+118,96)],fill=colors[x%35],outline=O);rect((x+5,142,x+107,157),'#e0b47f');
   for j in range(5):d.ellipse((x+10+j*19,125,x+24+j*19,144),fill=colors[(j+x)%35],outline=O)
 else:
  for x in range(0,480,35):
   h=rng.randrange(45,130);rect((x,190-h,x+30,190),'#384761');
   for yy in range(195-h,180,14):rect((x+5,yy,x+10,yy+5),'#f7d49a')
  d.ellipse((345,20,389,64),fill='#f7e1b0');rect((0,205,480,212),'#b79b86');
  for x in range(20,480,70):rect((x,210,x+4,260),'#9a8177')
 # small consistent protagonist sprite, positioned differently across scenes
 x=[100,113,123,135,110,105,130,116,132,100,120,140][i];y=220
 d.ellipse((x-16,y+20,x+16,y+26),fill='#786b60');rect((x-8,y+3,x+8,y+20),'#34475c',O);rect((x-10,y-15,x+10,y+6),'#d9a17c',O);rect((x-12,y-20,x+11,y-10),'#49362e',O);rect((x-7,y-5,x-5,y-3),O);rect((x+5,y-5,x+7,y-3),O);rect((x-12,y+5,x+12,y+14),'#587f93',O)
 return im
for i in range(12):
 im=scene(i).resize((1440,900),Image.Resampling.NEAREST).convert('RGBA'); c=Image.open(P/f'c{i}.png').convert('RGBA'); # preserve exact original pixels, no redrawing
 x=[890,860,900,920,885,910,900,865,910,880,905,875][i];y=420
 im.alpha_composite(c,(x,y));im.convert('RGB').save(P/f'ending{i}.png')
# Existing lottery and bankruptcy artwork kept, since requested retirement revisions focus on original characters.
