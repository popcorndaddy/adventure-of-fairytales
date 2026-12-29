import json
def el(fr,to,tex,rot=None,uvs=None):
    faces={f:{"texture":tex} for f in ['north','south','east','west','up','down']}
    e={"from":fr,"to":to,"faces":faces}
    if rot: e["rotation"]=rot
    return e
def save(n,els,tex):
    json.dump({"textures":tex,"elements":els},open(f'models/block/{n}.json','w'))
# shafts along x
def shaft(n,side,collar):
    els=[el([0,6,6],[16,10,10],'#s')]
    els[0]['faces']['east']['texture']='#e'; els[0]['faces']['west']['texture']='#e'
    for x in (2,13): els.append(el([x,5,5],[x+1,11,11],'#c'))
    save(n,els,{"s":side,"e":side if 'iron' in n else "b1:wood_shaft_end","c":collar})
shaft('wood_shaft','b1:wood_shaft','b1:collar_iron')
shaft('iron_shaft','b1:iron_shaft','b1:collar_copper')
save('gearbox',[el([0,0,0],[16,16,16],'#g')],{"g":"b1:gearbox"})
# flywheel: wheel in the y-z plane, axle along x
R={"origin":[8,8,8],"axis":"x"}
els=[el([0,6,6],[16,10,10],'#s'),el([6,5,5],[10,11,11],'#h')]
for (fr,to) in [([7,13,5],[9,15,11]),([7,1,5],[9,3,11]),([7,5,1],[9,11,3]),([7,5,13],[9,11,15])]:
    els.append(el(fr,to,'#r'))
for a in (45,-45):
    for (fr,to) in [([7,13,5],[9,15,11]),([7,1,5],[9,3,11])]:
        els.append(el(fr,to,'#r',{**R,"angle":a}))
els+= [el([7.5,7,2],[8.5,9,14],'#r'),el([7.5,2,7],[8.5,14,9],'#r')]
save('flywheel',els,{"s":"b1:iron_shaft","h":"b1:collar_copper","r":"b1:iron_rim"})
# fluid pipe along x: copper tube with a glass window showing liquid
els=[el([0,5,5],[5,11,11],'#t'),el([11,5,5],[16,11,11],'#t'),el([5,5,5],[11,11,11],'#w')]
for e in els[:2]: e['faces']['east']['texture']=e['faces']['west']['texture']='#t'
save('fluid_pipe',els,{"t":"b1:fluid_pipe","w":"b1:fluid_pipe_window"})
print('models ok')
