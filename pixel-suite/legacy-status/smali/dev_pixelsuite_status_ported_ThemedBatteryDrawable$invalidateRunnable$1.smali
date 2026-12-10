.class final Ldev/pixelsuite/status/ported/ThemedBatteryDrawable$invalidateRunnable$1;
.super Ldev/pixelsuite/status/LegacyGraphics$Lambda;
.source "ThemedBatteryDrawable.kt"

# interfaces
.implements Ldev/pixelsuite/status/LegacyGraphics$Function0;


# annotations
.annotation system Ldalvik/annotation/EnclosingMethod;
    value = Ldev/pixelsuite/status/ported/ThemedBatteryDrawable;-><init>(Landroid/content/Context;I)V
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x18
    name = null
.end annotation

.annotation system Ldalvik/annotation/Signature;
    value = {
        "Ldev/pixelsuite/status/LegacyGraphics$Lambda;",
        "Ldev/pixelsuite/status/LegacyGraphics$Function0<",
        "Ldev/pixelsuite/status/LegacyGraphics$Unit;",
        ">;"
    }
.end annotation


# instance fields
.field final synthetic this$0:Ldev/pixelsuite/status/ported/ThemedBatteryDrawable;


# direct methods
.method constructor <init>(Ldev/pixelsuite/status/ported/ThemedBatteryDrawable;)V
    .registers 2

    iput-object p1, p0, Ldev/pixelsuite/status/ported/ThemedBatteryDrawable$invalidateRunnable$1;->this$0:Ldev/pixelsuite/status/ported/ThemedBatteryDrawable;

    const/4 p1, 0x0

    invoke-direct {p0, p1}, Ldev/pixelsuite/status/LegacyGraphics$Lambda;-><init>(I)V

    return-void
.end method


# virtual methods
.method public bridge synthetic invoke()Ljava/lang/Object;
    .registers 1

    .line 39
    invoke-virtual {p0}, Ldev/pixelsuite/status/ported/ThemedBatteryDrawable$invalidateRunnable$1;->invoke()V

    sget-object p0, Ldev/pixelsuite/status/LegacyGraphics$Unit;->INSTANCE:Ldev/pixelsuite/status/LegacyGraphics$Unit;

    return-object p0
.end method

.method public final invoke()V
    .registers 1

    .line 91
    iget-object p0, p0, Ldev/pixelsuite/status/ported/ThemedBatteryDrawable$invalidateRunnable$1;->this$0:Ldev/pixelsuite/status/ported/ThemedBatteryDrawable;

    invoke-virtual {p0}, Landroid/graphics/drawable/Drawable;->invalidateSelf()V

    return-void
.end method
