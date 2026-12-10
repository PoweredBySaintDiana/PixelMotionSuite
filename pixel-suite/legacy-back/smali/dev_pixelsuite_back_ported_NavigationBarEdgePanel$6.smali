.class Ldev/pixelsuite/back/ported/NavigationBarEdgePanel$6;
.super Ljava/lang/Object;
.source "NavigationBarEdgePanel.java"

# interfaces
.implements Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$OnAnimationEndListener;


# annotations
.annotation system Ldalvik/annotation/EnclosingMethod;
    value = Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->triggerBack()V
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x0
    name = null
.end annotation


# instance fields
.field final synthetic this$0:Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;

.field final synthetic val$translationEnd:Ljava/lang/Runnable;


# direct methods
.method constructor <init>(Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;Ljava/lang/Runnable;)V
    .registers 3

    .line 562
    iput-object p1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel$6;->this$0:Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;

    iput-object p2, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel$6;->val$translationEnd:Ljava/lang/Runnable;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public onAnimationEnd(Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;ZFF)V
    .registers 5

    .line 567
    invoke-virtual {p1, p0}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->removeEndListener(Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$OnAnimationEndListener;)V

    if-nez p2, :cond_a

    .line 569
    iget-object p0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel$6;->val$translationEnd:Ljava/lang/Runnable;

    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    :cond_a
    return-void
.end method
