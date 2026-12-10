.class Ldev/pixelsuite/back/ported/NavigationBarEdgePanel$5;
.super Ljava/lang/Object;
.source "NavigationBarEdgePanel.java"

# interfaces
.implements Landroid/animation/ValueAnimator$AnimatorUpdateListener;


# annotations
.annotation system Ldalvik/annotation/EnclosingMethod;
    value = Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;-><init>(Landroid/content/Context;)V
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x0
    name = null
.end annotation


# instance fields
.field final synthetic this$0:Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;


# direct methods
.method constructor <init>(Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;)V
    .registers 2

    .line 266
    iput-object p1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel$5;->this$0:Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public onAnimationUpdate(Landroid/animation/ValueAnimator;)V
    .registers 4

    .line 269
    iget-object v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel$5;->this$0:Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;

    invoke-static {v0}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->access$600(Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;)I

    move-result v0

    iget-object v1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel$5;->this$0:Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;

    invoke-static {v1}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->access$700(Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;)I

    move-result v1

    .line 270
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedFraction()F

    move-result p1

    .line 269
    invoke-static {v0, v1, p1}, Ldev/pixelsuite/back/LegacySupport$Colors;->blendARGB(IIF)I

    move-result p1

    .line 271
    iget-object p0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel$5;->this$0:Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;

    invoke-static {p0, p1}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->access$800(Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;I)V

    return-void
.end method
