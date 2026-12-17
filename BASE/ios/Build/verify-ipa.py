#!/usr/bin/env python3
import sys,struct,plistlib,zipfile
file=sys.argv[1];p='Payload/BASE.app/'
with zipfile.ZipFile(file) as z:
    assert z.testzip() is None, 'ZIP dañado'
    info=plistlib.loads(z.read(p+'Info.plist')); assert info['CFBundlePackageType']=='APPL'
    assert info['CFBundleSupportedPlatforms']==['iPhoneOS']
    e=p+info['CFBundleExecutable'];b=z.read(e)
    magic,cpu,sub,typ,ncmd,size,flags,res=struct.unpack_from('<8I',b)
    assert magic==0xfeedfacf and cpu==0x0100000c and typ==2,'No es ejecutable ARM64 Mach-O'
    cmds=[];platform=None;signature=None;dylibs=[];off=32
    for i in range(ncmd):
        cmd,sz=struct.unpack_from('<II',b,off);assert sz>=8 and off+sz<=len(b)
        cmds.append(cmd)
        if cmd==0x32: platform,minimum,sdk,ntools=struct.unpack_from('<4I',b,off+8)
        if cmd==0x1d:signature=struct.unpack_from('<II',b,off+8)
        if cmd==0xc:
            start=off+struct.unpack_from('<I',b,off+8)[0]
            dylibs.append(b[start:off+sz].split(b'\x00',1)[0].decode())
        off+=sz
    assert platform==2,'No es plataforma iOS de dispositivo físico'
    assert 0x80000028 in cmds,'Falta LC_MAIN'
    if signature:
        pos,n=signature;assert pos+n<=len(b) and n>0
    assert any('/UIKit.framework/' in x for x in dylibs)
    assert any('/WebKit.framework/' in x for x in dylibs)
    assert z.getinfo(e).external_attr>>16 & 0o111,'Ejecutable sin permisos'
    for f in ['Web/index.html','Web/style.css','Web/app.js','Web/icons.js','Web/assets/logo_full.png','Web/assets/sora.ttf','AppIcon60x60@3x.png']:
        assert p+f in z.namelist(),f'Falta {f}'
    print(f'IPA válida estructuralmente: {info["CFBundleIdentifier"]} • iOS {info["MinimumOSVersion"]}+ • ARM64 • {len(b)} bytes ejecutable • firma provisional: {bool(signature)}')
