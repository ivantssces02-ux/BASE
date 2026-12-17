#!/usr/bin/env python3
"""Generate only link-time declarations for public Apple symbols used by App.m.
No Apple SDK or framework binary is distributed."""
from pathlib import Path
import sys
out=Path(sys.argv[1]);out.mkdir(parents=True,exist_ok=True)
libs = {
 'libSystem': ('/usr/lib/libSystem.B.dylib',['dyld_stub_binder']),
 'libobjc': ('/usr/lib/libobjc.A.dylib',['__objc_empty_cache','_objc_alloc','_objc_alloc_init','_objc_autoreleasePoolPop','_objc_autoreleasePoolPush','_objc_msgSend','_objc_release','_objc_retain','_objc_retainAutoreleasedReturnValue','_objc_storeStrong','_objc_unsafeClaimAutoreleasedReturnValue']),
 'Foundation': ('/System/Library/Frameworks/Foundation.framework/Foundation', ['_OBJC_CLASS_$_'+x for x in ('NSBundle','NSObject','NSString','NSUserDefaults')]+['_OBJC_METACLASS_$_NSObject']),
 'UIKit': ('/System/Library/Frameworks/UIKit.framework/UIKit', ['_OBJC_CLASS_$_'+x for x in ('UIColor','UIResponder','UIViewController','UIWindow','UIWindowScene')]+['_OBJC_METACLASS_$_UIResponder','_UIApplicationMain']),
 'WebKit': ('/System/Library/Frameworks/WebKit.framework/WebKit', ['_OBJC_CLASS_$_'+x for x in ('WKUserScript','WKWebView','WKWebViewConfiguration')]),
 'CoreFoundation': ('/System/Library/Frameworks/CoreFoundation.framework/CoreFoundation',['___CFConstantStringClassReference'])
}
for name,(install,symbols) in libs.items():
    path=out/(name+'.tbd')
    path.write_text('--- !tapi-tbd\ntbd-version: 4\ntargets: [ arm64-ios ]\ninstall-name: '+install+'\nexports:\n  - targets: [ arm64-ios ]\n    symbols: [ '+', '.join(symbols)+' ]\n...\n')
