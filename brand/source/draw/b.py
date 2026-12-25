from kit import *
import sys
NAVY,EDGE,YEL='#0F0F5A','#C9CFF2','#FFFF7A'
F=[('Explore','sunflower','explore',0,24,'Every new world is different'),('Chop','iron_axe','gather',2,24,'Cut down trees for wood'),('Craft','workbench','craft',2,18,'Make tools, doors and lanterns'),('Farm','wheat','farm',0,22,'Grow wheat, tomatoes and carrots'),('Fish','iron_fishing_rod','fish',0,14,'Cast a rod into any lake'),('Mine','gem_pickaxe','mine',0,18,'Dig up iron, gold and gems'),('Fight','gem_sword','fight',0,30,'Hold off zombies after dark'),('Boss','gem_bow','boss',4,28,'Shoot down the Air Wizard')]
def build(k,i):
    im=Image.new('RGB',(400,222),hexc(NAVY)); title(im,3,8,1); rect(im,5,30,95,1,'#3A3AA0')
    for j,(nm,ic,*_) in enumerate(F):
        y=42+j*20; on=j==k
        if on: text(im,5,y,'>',YEL)
        icon(im,15,y,ic,1,'item'); x=text(im,28,y,nm,YEL if on else '#FFFFFF')
        if on: text(im,x+3,y,'<',YEL)
    frame(im,106,5,290,194,EDGE); im.paste(fr(F[k][2],i),(107,6)); text(im,251-tw(F[k][5])//2,206,F[k][5],'#FFFFFF'); return im
if 'still' in sys.argv: still(build(6,14),'b')
if 'move' in sys.argv:
    fs=[]
    for k,f in enumerate(F):
        m=n(f[2]); print(f[0],m)
        fs+= [build(k,min(f[3]+i,m-1)) for i in range(f[4])]
    movie(fs,'b')
