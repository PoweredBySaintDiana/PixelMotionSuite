.class Ldev/pixelsuite/back/ported/NavigationBarEdgePanel$1;
.super Ljava/lang/Object;
.source "NavigationBarEdgePanel.java"

# interfaces
.implements Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$OnAnimationEndListener;


# annotations
.annotation system Ldalvik/annotation/EnclosingClass;
    value = Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;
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

    .line 196
    iput-object p1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel$1;->this$0:Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public onAnimationEnd(Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;ZFF)V
    .registers 5

    .line 200
    invoke-virtual {p1, p0}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->removeEndListener(Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$OnAnimationEndListener;)V

    if-nez p2, :cond_c

    .line 202
    iget-object p0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel$1;->this$0:Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;

    const/16 p1, 0x8

    invoke-virtual {p0, p1}, Landroid/view/View;->setVisibility(I)V

    :cond_c
    return-void
.end method
