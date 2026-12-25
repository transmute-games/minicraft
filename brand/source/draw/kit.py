"""Draws with the game's own font, title and frames at whole-pixel scale. Every scene is a recorded game frame."""
import os, sys, subprocess, shutil, glob
from PIL import Image
T=os.path.dirname(os.path.dirname(os.path.abspath(__file__))); CAP=T+'/cap'; RES=T+'/res'  # cap/ holds the unpacked frames.tgz; res/ receives the drawn files
W=os.environ.get('MINICRAFT_RESOURCES', os.path.join(T,'..','..','client','src','main','resources'))  # the game's own assets
TX=W+'/assets/textures'
os.makedirs(RES,exist_ok=True)
CH=("ABCDEFGHIJKLMNOPQRSTUVWXYZ012345""6789.,!?'\"-+=/\\%()<>:;^@ÁÉÍÓÚÑ¿¡""ÃÊÇÔÕĞÇÜİÖŞÆØÅŰŐ[]#|{}_АБВГДЕЁЖЗ""ИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯÀÂÄÈÎÌÏÒ""ÙÛÝ*«»£$&€§ªºabcdefghijklmnopqrs""tuvwxyzáàãâäéèêëíìîïóòõôöúùûüçñý")
FONT=Image.open(TX+'/gui/font.png').convert('RGBA'); TITLE=Image.open(TX+'/gui/title.png').convert('RGBA').crop((3,0,102,16))
def hexc(h): h=h.lstrip('#'); return tuple(int(h[i:i+2],16) for i in (0,2,4))
def text(im,x,y,s,c='#FFFFFF',sh=None,k=1):
    if sh: text(im,x+k,y+k,s,sh,None,k)
    for ch in s:
        i=CH.find(ch)
        if i>=0:
            g=FONT.crop(((i%32)*8,(i//32)*8,(i%32)*8+8,(i//32)*8+8)).split()[3]
            if k>1: g=g.resize((8*k,8*k),0)
            im.paste(hexc(c)+(255,) if im.mode=='RGBA' else hexc(c),(x,y),g)
        x+=8*k
    return x
def tw(s,k=1): return 8*k*len(s)
def title(im,x,y,k=2):
    t=TITLE.resize((TITLE.width*k,TITLE.height*k),0); im.paste(t,(x,y),t); return t.size
def icon(im,x,y,name,k=1,folder='item'):
    i=Image.open(f'{TX}/{folder}/{name}.png').convert('RGBA'); i=i.resize((i.width*k,i.height*k),0); im.paste(i,(x,y),i); return i.size
def rect(im,x,y,w,h,c): im.paste(hexc(c),(x,y,x+w,y+h))
def frame(im,x,y,w,h,edge,fill=None):
    if fill: rect(im,x,y,w,h,fill)
    rect(im,x+1,y,w-2,1,edge); rect(im,x+1,y+h-1,w-2,1,edge); rect(im,x,y+1,1,h-2,edge); rect(im,x+w-1,y+1,1,h-2,edge)
def fr(clip,i): return Image.open(f'{CAP}/{clip}/{i:03d}.png').convert('RGB')
def n(clip): return len(glob.glob(f'{CAP}/{clip}/*.png'))
def still(im,name,k=4): im.resize((im.width*k,im.height*k),0).save(f'{RES}/{name}.png',optimize=True)
def movie(frames,name,k=4,fps=12):
    d=f'{T}/mov/{name}'; shutil.rmtree(d,ignore_errors=True); os.makedirs(d)
    for i,f in enumerate(frames): f.save(f'{d}/{i:04d}.png')
    subprocess.run(['ffmpeg','-y','-v','error','-framerate',str(fps),'-i',f'{d}/%04d.png','-filter_complex',f'scale=iw*{k}:ih*{k}:flags=neighbor,split[a][b];[a]palettegen=max_colors=256:stats_mode=full[p];[b][p]paletteuse=dither=none:diff_mode=rectangle','-loop','0',f'{RES}/{name}.gif'],check=True)
    print(name,len(frames),'frames',frames[0].size,'gif',os.path.getsize(f'{RES}/{name}.gif')//1024,'KB')
