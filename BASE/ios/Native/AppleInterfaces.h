// Minimal declarations of public Apple APIs used by BASE for cross-compilation
// without an Apple SDK. On macOS, App.m includes the genuine SDK headers.
#ifndef BASE_APPLE_INTERFACES
#define BASE_APPLE_INTERFACES
typedef signed char BOOL;
#define YES ((BOOL)1)
#define NO ((BOOL)0)
#define nil ((id)0)
typedef unsigned long NSUInteger;
typedef long NSInteger;
typedef double CGFloat;
typedef struct {CGFloat x,y;} CGPoint;
typedef struct {CGFloat width,height;} CGSize;
typedef struct {CGPoint origin;CGSize size;} CGRect;
static const CGRect CGRectZero={{0,0},{0,0}};
typedef NSInteger UIScrollViewContentInsetAdjustmentBehavior;
enum {UIScrollViewContentInsetAdjustmentNever=2};
typedef NSInteger WKUserScriptInjectionTime;
enum { WKUserScriptInjectionTimeAtDocumentStart=0 };
@class NSString, NSURL, NSArray, NSDictionary, UIColor, UIScrollView, UIApplication;
@class UIScene, UIWindowScene, UISceneSession, UISceneConnectionOptions, UIViewController;
@class WKUserContentController, WKScriptMessage, WKWebView, WKWebViewConfiguration;
@protocol NSObject
@end
__attribute__((objc_root_class))
@interface NSObject <NSObject>
+ (instancetype)alloc;
+ (Class)class;
- (instancetype)init;
- (BOOL)isKindOfClass:(Class)cls;
@end
@interface NSString:NSObject
+ (instancetype)stringWithFormat:(NSString *)format, ...;
- (NSUInteger)length;
@end
@interface NSURL:NSObject
- (instancetype)URLByDeletingLastPathComponent;
@end
@interface NSBundle:NSObject
+ (instancetype)mainBundle;
- (NSURL *)URLForResource:(NSString *)name withExtension:(NSString *)ext subdirectory:(NSString *)subpath;
@end
@interface NSUserDefaults:NSObject
+ (instancetype)standardUserDefaults;
- (NSString *)stringForKey:(NSString *)key;
- (void)setObject:(id)obj forKey:(NSString *)key;
@end
@interface UIResponder:NSObject
@end
@protocol UIApplicationDelegate <NSObject>
@end
@protocol UIWindowSceneDelegate <NSObject>
@end
@protocol WKScriptMessageHandler <NSObject>
- (void)userContentController:(WKUserContentController *)controller didReceiveScriptMessage:(WKScriptMessage *)message;
@end
@protocol WKNavigationDelegate <NSObject>
@end
@interface UIApplication:UIResponder
@end
@interface UIScene:UIResponder
@end
@interface UIWindowScene:UIScene
@end
@interface UISceneSession:NSObject
@end
@interface UISceneConnectionOptions:NSObject
@end
@interface UIColor:NSObject
+ (UIColor *)colorWithRed:(CGFloat)r green:(CGFloat)g blue:(CGFloat)b alpha:(CGFloat)a;
@end
@interface UIView:UIResponder
@property(nonatomic) BOOL opaque;
@property(nonatomic,strong) UIColor *backgroundColor;
@end
@interface UIScrollView:UIView
@property(nonatomic) BOOL bounces;
@property(nonatomic) UIScrollViewContentInsetAdjustmentBehavior contentInsetAdjustmentBehavior;
@end
@interface UIViewController:UIResponder
@property(nonatomic,strong) UIView *view;
@end
@interface UIWindow:UIView
- (instancetype)initWithWindowScene:(UIWindowScene *)scene;
@property(nonatomic,strong) UIViewController *rootViewController;
- (void)makeKeyAndVisible;
@end
@interface WKUserScript:NSObject
- (instancetype)initWithSource:(NSString *)source injectionTime:(WKUserScriptInjectionTime)time forMainFrameOnly:(BOOL)mainFrame;
@end
@interface WKWebViewConfiguration:NSObject
@property(nonatomic,strong,readonly) WKUserContentController *userContentController;
@end
@interface WKUserContentController:NSObject
- (void)addUserScript:(WKUserScript *)script;
- (void)addScriptMessageHandler:(id<WKScriptMessageHandler>)handler name:(NSString *)name;
@end
@interface WKScriptMessage:NSObject
@property(nonatomic,readonly) id body;
@end
@interface WKWebView:UIView
- (instancetype)initWithFrame:(CGRect)frame configuration:(WKWebViewConfiguration *)configuration;
@property(nonatomic,readonly) UIScrollView *scrollView;
@property(nonatomic,weak) id<WKNavigationDelegate> navigationDelegate;
- (id)loadFileURL:(NSURL *)URL allowingReadAccessToURL:(NSURL *)readAccessURL;
- (id)reload;
@end
extern int UIApplicationMain(int argc, char *argv[], NSString *principalClassName, NSString *delegateClassName);
#endif
