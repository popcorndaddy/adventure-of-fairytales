from tex import grid, PAL
inner=["cccbcccbcccc","cedaedeadeef","cdeadedaedef","cegadeeagedf","cedaedeadeef","cdeadgdaedef",
       "ceeadedadeef","cdgaedeaedef","cedaeedadgef","cdeadedaedef","cedaedeadeef","cffafffaffff"]
ring=["455553","500002","401112","401112","401112","322221"]
rows=[]
rows.append("5"+"4"*14+"3")
rows.append("46"+"2"*12+"50")
for i in range(12):
    r=list(inner[i])
    y=i+2
    if 5<=y<=10: r[3:9]=list(ring[y-5])
    rows.append("4"+"2"[:0]+"2"+"".join(r)+"10")
rows.append("45"+"1"*12+"30")
rows.append("2"+"0"*15)
assert all(len(r)==16 for r in rows),[len(r) for r in rows]
grid(rows,PAL).save('tex/gearbox.png')
grid(rows,PAL).resize((256,256),0).save('gearbox_zoom.png')
