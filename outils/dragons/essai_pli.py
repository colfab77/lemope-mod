import sys, math, commun, matieres, feu, solveur, geo, texture
from rendu import render
m=feu.build()
ey, ez = 94, -30
th=[math.degrees(math.atan2(d[0],d[2])) for d,L in feu.DOIGTS]
plis={'doigt%d_l'%k:(0,th[3]-th[k]-4*(3-k)*0+0,0,0,0,0) for k in range(4)}
d3,L3=feu.DOIGTS[3]; n=math.hypot(d3[0],d3[2])
t3=[128+d3[0]/n*L3*0.95, ey, ez+d3[2]/n*L3*0.95]
cib=[('aile3_l',[128,ey,ez],[30,8,-62],4),('aile2_l',[64,ey,ez],[42,64,-38],1),
     ('doigt3_l',t3,[float(sys.argv[2]),float(sys.argv[3]),float(sys.argv[4])],1)]
r,c=solveur.resoudre(m,['aile1_l','aile2_l','aile3_l'],cib,fixe=plis,iters=8000,pas=60)
print(r,c, {k:round(v[1],1) for k,v in plis.items()})
pose=dict(plis)
for b,v in r.items(): pose[b]=v+(0,0,0)
for b in list(pose):
    v=pose[b]; pose[b[:-1]+'r']=(v[0],-v[1],-v[2],0,0,0)
W,H,pl=texture.pack(m,1024); img,glow=texture.paint(m,W,H,pl)
q=[(v,uv,0) for v,uv,c in geo.world_quads(m,pose)]
from PIL import Image
o=Image.new('RGB',(2100,700))
for i,(y,p) in enumerate(((35,12),(90,3),(0,6))):
    o.paste(render(q,[img],(700,700),y,p,glow_textures=[glow])[0],(i*700,0))
o.save(sys.argv[1])
