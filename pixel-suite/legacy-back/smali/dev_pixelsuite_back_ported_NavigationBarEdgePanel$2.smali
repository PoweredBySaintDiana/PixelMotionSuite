.class Ldev/pixelsuite/back/ported/NavigationBarEdgePanel$2;
.super Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/FloatPropertyCompat;
.source "NavigationBarEdgePanel.java"


# annotations
.annotation system Ldalvik/annotation/EnclosingClass;
    value = Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x0
    name = null
.end annotation

.annotation system Ldalvik/annotation/Signature;
    value = {
        "Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/FloatPropertyCompat<",
        "Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;",
        ">;"
    }
.end annotation


# direct methods
.method constructor <init>(Ljava/lang/String;)V
    .registers 2

    .line 207
    invoke-direct {p0, p1}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/FloatPropertyCompat;-><init>(Ljava/lang/String;)V

    return-void
.end method


# virtual methods
.method public getValue(Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;)F
    .registers 2

    .line 215
    invoke-static {p1}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->access$100(Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;)F

    move-result p0

    return p0
.end method

.method public bridge synthetic getValue(Ljava/lang/Object;)F
    .registers 2

    .line 207
    check-cast p1, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;

    invoke-virtual {p0, p1}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel$2;->getValue(Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;)F

    move-result p0

    return p0
.end method

.method public setValue(Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;F)V
    .registers 3

    .line 210
    invoke-static {p1, p2}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->access$000(Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;F)V

    return-void
.end method

.method public bridge synthetic setValue(Ljava/lang/Object;F)V
    .registers 3

    .line 207
    check-cast p1, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;

    invoke-virtual {p0, p1, p2}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel$2;->setValue(Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;F)V

    return-void
.end method
