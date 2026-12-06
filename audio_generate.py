# Original royalty-free chiptune loops and effects, generated locally.
import math, wave, array
from pathlib import Path
R=22050
out=Path(__file__).parent/'resources/audio'
out.mkdir(exist_ok=True)
def note(dst,at,dur,midi,amp=.15,kind=0):
    f=440*2**((midi-69)/12); start=int(at*R); count=int(dur*R)
    for i in range(count):
        j=start+i
        if j>=len(dst):break
        t=i/R; p=t*f
        env=min(1,t/.012,(dur-t)/.045)
        if kind==0: v=math.sin(2*math.pi*p)+.20*math.sin(6*math.pi*p)
        elif kind==1: v=2*abs(2*(p%1)-1)-1
        else:v=math.sin(2*math.pi*p)*.7+math.sin(4*math.pi*p)*.3
        dst[j]+=amp*max(0,env)*v
def save(name,d):
    with wave.open(str(out/(name+'.wav')),'wb') as w:
        w.setparams((1,2,R,0,'NONE','not compressed'))
        w.writeframes(array.array('h',[int(max(-1,min(1,x))*32767) for x in d]).tobytes())
def tune(name,bpm,chords,melody):
    beat=60/bpm; d=[0.] * int(R*beat*4*len(chords))
    for i,c in enumerate(chords):
        at=i*4*beat
        for j in range(8): note(d,at+j*beat/2,beat*.42,c[j%3]+12,.045,1)
        for j in (0,2):note(d,at+j*beat,beat*1.6,c[0]-12,.08,1)
        for j,n in enumerate(melody[i%len(melody)]):
            if n:note(d,at+j*beat,beat*.78,n,.115,0)
    save(name,d)
tune('game',100,[(60,64,67),(57,60,64),(53,57,60),(55,59,62)]*4,[(72,76,79,76),(69,72,76,74),(72,69,65,69),(67,71,74,0),(76,74,72,67),(69,72,76,0),(65,69,72,74),(71,67,74,0)])
tune('retire',78,[(60,64,67),(55,59,62),(57,60,64),(53,57,60)]*2,[(76,74,72,0),(71,74,79,0),(76,72,69,0),(69,72,77,0)])
tune('bankrupt',66,[(57,60,64),(53,57,60),(50,53,57),(52,55,59)]*2,[(69,67,64,0),(65,64,60,0),(62,65,69,0),(67,64,59,0)])
tune('lottery',132,[(60,64,67),(65,69,72),(67,71,74),(60,64,67)]*2,[(72,76,79,84),(77,81,84,81),(79,83,86,83),(84,79,76,84)])
effects={'click':[76],'buy':[76,81,88],'sale':[84,88],'warning':[55,52],'stock':[64,60],'event':[72,79,74],'unlock':[72,76,79,84],'expand':[55,60,67,72],'debt':[67,72,76],'paid':[60,67,72,79,84],'shake':[45,49,45,49,45],'open':[60,72,84],'good':[72,76,79,84],'bad':[64,61,57],'ending':[60,64,67,72,76],'save':[72,79],'goal':[60,64,67,72,79,84]}
for k,ns in effects.items():
    step=.07 if k in ('click','sale','shake') else .105
    d=[0.]*int(R*(len(ns)*step+.10))
    for i,n in enumerate(ns):note(d,i*step,step+.06,n,.22,2)
    save(k,d)
# Quiet soft tap; deliberately shorter and lower than the reward sound.
save('click',[.075*math.sin(2*math.pi*(470*t-1400*t*t))*min(1,t/.003)*max(0,1-t/.065)**2 for t in (i/R for i in range(int(R*.065)))])
