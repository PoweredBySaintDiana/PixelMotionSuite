.class Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$FrameCallbackProvider14$1;
.super Ljava/lang/Object;
.source "AnimationHandler.java"

# interfaces
.implements Ljava/lang/Runnable;


# annotations
.annotation system Ldalvik/annotation/EnclosingMethod;
    value = Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$FrameCallbackProvider14;-><init>(Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$AnimationCallbackDispatcher;)V
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x0
    name = null
.end annotation


# instance fields
.field final synthetic this$0:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$FrameCallbackProvider14;


# direct methods
.method constructor <init>(Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$FrameCallbackProvider14;)V
    .registers 2

    .line 230
    iput-object p1, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$FrameCallbackProvider14$1;->this$0:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$FrameCallbackProvider14;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public run()V
    .registers 4

    .line 233
    iget-object v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$FrameCallbackProvider14$1;->this$0:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$FrameCallbackProvider14;

    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    move-result-wide v1

    iput-wide v1, v0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$FrameCallbackProvider14;->mLastFrameTime:J

    .line 234
    iget-object p0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$FrameCallbackProvider14$1;->this$0:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$FrameCallbackProvider14;

    iget-object p0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$AnimationFrameCallbackProvider;->mDispatcher:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$AnimationCallbackDispatcher;

    invoke-virtual {p0}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$AnimationCallbackDispatcher;->dispatchAnimationFrame()V

    return-void
.end method
