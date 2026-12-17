#if __has_include(<UIKit/UIKit.h>)
#import <UIKit/UIKit.h>
#import <WebKit/WebKit.h>
#else
#import "AppleInterfaces.h"
#endif

static NSString *const StateKey = @"BASE.v2.state";

@interface StateBridge : NSObject <WKScriptMessageHandler>
@end
@implementation StateBridge
- (void)userContentController:(WKUserContentController *)controller didReceiveScriptMessage:(WKScriptMessage *)message {
    id body = message.body;
    if ([body isKindOfClass:[NSString class]] && [(NSString *)body length] <= 5000000) {
        [[NSUserDefaults standardUserDefaults] setObject:body forKey:StateKey];
    }
}
@end

@interface AppDelegate : UIResponder <UIApplicationDelegate>
@end
@implementation AppDelegate
@end

@interface SceneDelegate : UIResponder <UIWindowSceneDelegate, WKNavigationDelegate>
@property(nonatomic,strong) UIWindow *window;
@end
@implementation SceneDelegate
- (void)scene:(UIScene *)scene willConnectToSession:(UISceneSession *)session options:(UISceneConnectionOptions *)options {
    if (![scene isKindOfClass:[UIWindowScene class]]) return;
    self.window = [[UIWindow alloc] initWithWindowScene:(UIWindowScene *)scene];
    [self installWebView];
    [self.window makeKeyAndVisible];
}
- (void)installWebView {
    WKWebViewConfiguration *config = [[WKWebViewConfiguration alloc] init];
    WKUserContentController *content = config.userContentController;
    [content addScriptMessageHandler:[[StateBridge alloc] init] name:@"saveState"];
    NSString *saved = [[NSUserDefaults standardUserDefaults] stringForKey:StateKey];
    if (saved.length > 0) {
        NSString *source = [NSString stringWithFormat:@"window.__BASE_STATE__ = %@;", saved];
        WKUserScript *script = [[WKUserScript alloc] initWithSource:source injectionTime:WKUserScriptInjectionTimeAtDocumentStart forMainFrameOnly:YES];
        [content addUserScript:script];
    }
    WKWebView *web = [[WKWebView alloc] initWithFrame:CGRectZero configuration:config];
    web.navigationDelegate = self;
    web.opaque = NO;
    web.backgroundColor = [UIColor colorWithRed:245.0/255.0 green:243.0/255.0 blue:250.0/255.0 alpha:1];
    web.scrollView.backgroundColor = web.backgroundColor;
    web.scrollView.bounces = NO;
    web.scrollView.contentInsetAdjustmentBehavior = UIScrollViewContentInsetAdjustmentNever;
    UIViewController *controller = [[UIViewController alloc] init];
    controller.view = web;
    self.window.rootViewController = controller;
    NSURL *url = [[NSBundle mainBundle] URLForResource:@"index" withExtension:@"html" subdirectory:@"Web"];
    if (url) [web loadFileURL:url allowingReadAccessToURL:[url URLByDeletingLastPathComponent]];
}
- (void)webViewWebContentProcessDidTerminate:(WKWebView *)webView {
    [self installWebView];
}
@end

int main(int argc, char *argv[]) {
    @autoreleasepool {
        return UIApplicationMain(argc, argv, nil, @"AppDelegate");
    }
}
