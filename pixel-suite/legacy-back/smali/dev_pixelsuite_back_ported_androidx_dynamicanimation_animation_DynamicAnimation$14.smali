.class final Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$14;
.super Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$ViewProperty;
.source "DynamicAnimation.java"


# annotations
.annotation system Ldalvik/annotation/EnclosingClass;
    value = Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x8
    name = null
.end annotation


# direct methods
.method constructor <init>(Ljava/lang/String;)V
    .registers 3

    const/4 v0, 0x0

    .line 254
    invoke-direct {p0, p1, v0}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$ViewProperty;-><init>(Ljava/lang/String;Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$1;)V

    return-void
.end method


# virtual methods
.method public getValue(Landroid/view/View;)F
    .registers 2

    .line 262
    invoke-virtual {p1}, Landroid/view/View;->getScrollY()I

    move-result p0

    int-to-float p0, p0

    return p0
.end method

.method public bridge synthetic getValue(Ljava/lang/Object;)F
    .registers 2

    .line 254
    check-cast p1, Landroid/view/View;

    invoke-virtual {p0, p1}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$14;->getValue(Landroid/view/View;)F

    move-result p0

    return p0
.end method

.method public setValue(Landroid/view/View;F)V
    .registers 3

    float-to-int p0, p2

    .line 257
    invoke-virtual {p1, p0}, Landroid/view/View;->setScrollY(I)V

    return-void
.end method

.method public bridge synthetic setValue(Ljava/lang/Object;F)V
    .registers 3

    .line 254
    check-cast p1, Landroid/view/View;

    invoke-virtual {p0, p1, p2}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$14;->setValue(Landroid/view/View;F)V

    return-void
.end method
