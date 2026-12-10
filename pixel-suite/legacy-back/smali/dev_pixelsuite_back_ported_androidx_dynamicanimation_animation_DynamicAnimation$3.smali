.class final Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$3;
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

    .line 88
    invoke-direct {p0, p1, v0}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$ViewProperty;-><init>(Ljava/lang/String;Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$1;)V

    return-void
.end method


# virtual methods
.method public getValue(Landroid/view/View;)F
    .registers 2

    .line 96
    invoke-static {p1}, Ldev/pixelsuite/back/LegacySupport$Views;->getTranslationZ(Landroid/view/View;)F

    move-result p0

    return p0
.end method

.method public bridge synthetic getValue(Ljava/lang/Object;)F
    .registers 2

    .line 88
    check-cast p1, Landroid/view/View;

    invoke-virtual {p0, p1}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$3;->getValue(Landroid/view/View;)F

    move-result p0

    return p0
.end method

.method public setValue(Landroid/view/View;F)V
    .registers 3

    .line 91
    invoke-static {p1, p2}, Ldev/pixelsuite/back/LegacySupport$Views;->setTranslationZ(Landroid/view/View;F)V

    return-void
.end method

.method public bridge synthetic setValue(Ljava/lang/Object;F)V
    .registers 3

    .line 88
    check-cast p1, Landroid/view/View;

    invoke-virtual {p0, p1, p2}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$3;->setValue(Landroid/view/View;F)V

    return-void
.end method
