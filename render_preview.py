from PIL import Image,ImageDraw,ImageFont,ImageFilter
import math,os
W,H=900,1950
FONT="/home/hatch/workspace/Ninebot200ms-refactored/fonts-src/MiSans-Bold.ttf"
def font(s): return ImageFont.truetype(FONT,s)
INK=(17,19,24);GREY=(104,110,122);DIM=(146,152,164);LINE=(219,224,232)
def rr(d,box,r,fill=None,outline=None,width=1): d.rounded_rectangle(box,radius=r,fill=fill,outline=outline,width=width)
def ease(t): return 1-(1-t)**3
def frame(t):
    # t 0..1, 5s: entrance, slider 85->100 at .35-.65, risk row, gloss
    im=Image.new("RGB",(W,H),(242,244,247)); d=ImageDraw.Draw(im,"RGBA")
    for y in range(H):
        f=y/H; d.line([(0,y),(W,y)],fill=(int(248-12*f),int(249-10*f),int(251-7*f)))
    def ent(i):
        p=max(0,min(1,(t*5-0.06-i*0.065)/0.64)); e=ease(p); return e,int((1-e)*36)
    def text(x,y,s,sz,color=INK,anchor="la",alpha=255):
        d.text((x,y),s,font=font(sz),fill=color+(alpha,),anchor=anchor)
    e,dy=ent(0); text(54,66+dy,"MZ MIX 2024",34,GREY,alpha=int(255*e)); text(W-54,66+dy,"MCU",34,DIM,"ra",int(255*e))
    e,dy=ent(1); text(54,118+dy,"控制器调试",92,INK,alpha=int(255*e))
    e,dy=ent(2); text(54,232+dy,"电机控制器 · 母线限流",40,GREY,alpha=int(255*e))
    e,dy=ent(3)
    card=[54,320+dy,W-54,1180+dy]
    rr(d,card,56,fill=(255,255,255,235),outline=(255,255,255),width=2)
    d.line([(110,card[1]+3),(W-110,card[1]+3)],fill=(255,255,255,255),width=3)
    # gloss sweep
    gp=max(0,min(1,(t*5-0.42)/0.9))
    if 0<gp<1:
        gx=card[0]+gp*(card[2]-card[0])
        gloss=Image.new("RGBA",(W,H),(0,0,0,0)); gd=ImageDraw.Draw(gloss)
        gd.polygon([(gx-160,card[1]),(gx,card[1]),(gx-220,card[3]),(gx-380,card[3])],fill=(255,255,255,70))
        mask=Image.new("L",(W,H),0); ImageDraw.Draw(mask).rounded_rectangle(card,radius=56,fill=255)
        im.paste(Image.alpha_composite(im.convert("RGBA"),Image.composite(gloss,Image.new("RGBA",(W,H),(0,0,0,0)),mask)).convert("RGB"),(0,0))
        d=ImageDraw.Draw(im,"RGBA")
    text(100,card[1]+44,"当前母线限流",38,GREY); text(W-100,card[1]+44,"已连接",34,DIM,"ra")
    text(W//2,card[1]+110,"85 A",150,INK,"ma")
    d.line([(100,card[1]+300),(W-100,card[1]+300)],fill=LINE,width=2)
    # slider value
    sp=max(0,min(1,(t*5-1.8)/1.4)); val=85+15*ease(sp)
    text(100,card[1]+340,"目标母线限流",38,GREY)
    text(W//2,card[1]+400,f"{round(val)} A",150,INK,"ma")
    # slider
    x0,x1,cy=126,W-126,card[1]+640
    def xfor(v): return x0+(x1-x0)*(v-40)/80
    d.line([(x0,cy),(x1,cy)],fill=LINE,width=24); d.line([(x0,cy),(xfor(85),cy)],fill=(198,205,216),width=24)
    d.line([(x0,cy),(xfor(val),cy)],fill=INK,width=24)
    for x in (x0,x1): d.ellipse([x-12,cy-12,x+12,cy+12],fill=INK)
    d.line([(xfor(85),cy-32),(xfor(85),cy+32)],fill=GREY,width=7)
    tx=xfor(val); d.ellipse([tx-42,cy-42,tx+42,cy+42],fill=(255,255,255),outline=INK,width=10)
    d.ellipse([tx-10,cy-10,tx+10,cy+10],fill=INK)
    text(x0,cy+58,"40A",34,DIM); text(W//2,cy+58,"85A",34,DIM,"ma"); text(x1,cy+58,"120A",34,DIM,"ra")
    text(W//2,card[3]-64,"40–85A 公开验证区间 · DIS 0xA6 直写回读",33,GREY,"ma")
    y=1216
    if val>85:
        rp=max(0,min(1,(val-85)/4))
        rr(d,[54,y,W-54,y+96],44,fill=(255,251,235,int(255*rp)),outline=(232,220,180),width=2)
        text(90,y+48,"○  超过 85A，我确认高值风险",38,INK,"lm",int(255*rp)); y+=120
    text(W//2,y+44,"当前母线限流 85 A",40,INK,"ma"); y+=104
    rr(d,[54,y,W-54,y+128],64,fill=INK); text(W//2,y+64,"已连接车辆",46,(255,255,255),"mm"); y+=152
    rr(d,[54,y,W//2-12,y+120],60,fill=(255,255,255),outline=LINE,width=2)
    text((54+W//2-12)//2,y+60,"读取当前值",44,INK,"mm")
    rr(d,[W//2+12,y,W-54,y+120],60,fill=INK); text((W//2+12+W-54)//2,y+60,"写入并回读",44,(255,255,255),"mm"); y+=156
    rr(d,[54,y,W-54,y+250],48,fill=(255,255,255,235),outline=(255,255,255),width=2)
    for i,(a,b) in enumerate([("相线电流","未开放"),("弱磁","未开放"),("电机自学习 / 正反转","未开放")]):
        yy=y+42+i*82; text(100,yy,a,40,INK,"lm"); text(W-100,yy,b,36,DIM,"rm")
        if i<2: d.line([(100,yy+41),(W-100,yy+41)],fill=LINE,width=2)
    return im
os.makedirs("/tmp/ctrl-frames",exist_ok=True)
N=300
for i in range(N):
    frame(i/(N-1)).save(f"/tmp/ctrl-frames/{i:04d}.png")
frame(0.82).save("/home/hatch/workspace/your_files/preview/controller-debug-preview.png")
print("frames",N)
