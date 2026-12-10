.class public abstract Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$ViewProperty;
.super Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/FloatPropertyCompat;
.source "DynamicAnimation.java"


# annotations
.annotation system Ldalvik/annotation/EnclosingClass;
    value = Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x409
    name = "ViewProperty"
.end annotation

.annotation system Ldalvik/annotation/Signature;
    value = {
        "Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/FloatPropertyCompat<",
        "Landroid/view/View;",
        ">;"
    }
.end annotation


# direct methods
.method private constructor <init>(Ljava/lang/String;)V
    .registers 2

    .line 51
    invoke-direct {p0, p1}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/FloatPropertyCompat;-><init>(Ljava/lang/String;)V

    return-void
.end method

.method synthetic constructor <init>(Ljava/lang/String;Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$1;)V
    .registers 3

    .line 49
    invoke-direct {p0, p1}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$ViewProperty;-><init>(Ljava/lang/String;)V

    return-void
.end method
