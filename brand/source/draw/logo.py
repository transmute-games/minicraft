"""The player logo: the game's own player sprite on a 22 by 22 grid, written as a crisp SVG to res/logo.svg."""
from kit import *
from collections import defaultdict
S=22
def base(fill,edge,tex=None):
    im=Image.new('RGBA',(S,S),(0,0,0,0)); e=hexc(edge)+(255,)
    for y in range(S):
        for x in range(S):
            d=min(x,S-1-x),min(y,S-1-y); a,b=sorted(d)
            if (a,b) in ((0,0),(0,1)): continue
            edgepx = a==0 or (a,b)==(1,1)
            im.putpixel((x,y), e if edgepx else (tex.getpixel(((x+3)%16,(y+3)%16))[:3]+(255,) if tex else hexc(fill)+(255,)))
    return im
def put(im,sp,x,y): im.alpha_composite(sp,(x,y)); return im
skin=Image.open(W+'/resources/textures/skins.png').convert('RGBA').crop((0,0,16,16))
shirt=hexc('#333300')  # the shirt colour the running game gives the default player
def tint(sp,c):
    o=sp.copy()
    for y in range(16):
        for x in range(16):
            r,g,b,a=o.getpixel((x,y))
            if a and r>200 and g>200 and b>200: o.putpixel((x,y),c+(255,))
    return o
grass=Image.open(TX+'/tile/grass.png').convert('RGBA').crop((0,0,16,16))
def portrait():
    im=base('#63A863','#172E17',grass); p=tint(skin,shirt); p=p.crop(p.getbbox()).crop((0,0,16,9)); p=p.resize((p.width*2,p.height*2),0); q=Image.new('RGBA',(p.width+6,p.height),(0,0,0,0)); q.paste(p,(6,0)); p=q
    keep=im.copy(); im.alpha_composite(p.crop((0,0,min(p.width,22),19)),(max(0,(22-p.width)//2),3)) if p.width<=22 else im.alpha_composite(p.crop(((p.width-22)//2,0,(p.width-22)//2+22,19)),(0,3))
    for y in range(S):
        for x in range(S):
            k=keep.getpixel((x,y))
            if k[3]==0 or k[:3]==hexc('#172E17'): im.putpixel((x,y),k)
    return im
def svg(im,label):
    by=defaultdict(list)
    for y in range(S):
        x=0
        while x<S:
            p=im.getpixel((x,y)); r=x
            while r<S and im.getpixel((r,y))==p: r+=1
            if p[3]: by['#%02X%02X%02X'%p[:3]].append(f'M{x} {y}h{r-x}v1h-{r-x}z')
            x=r
    return f'<svg xmlns="http://www.w3.org/2000/svg" width="132" height="132" viewBox="0 0 22 22" role="img" aria-label="{label}"><g shape-rendering="crispEdges">'+''.join(f'<path fill="{c}" d="{"".join(d)}"/>' for c,d in by.items())+'</g></svg>\n'
os.makedirs(RES,exist_ok=True)
open(f'{RES}/logo.svg','w').write(svg(portrait(),'Minicraft'))
