.class Ldev/pixelsuite/status/ported/SignalDrawable$1;
.super Ljava/lang/Object;
.source "SignalDrawable.java"

# interfaces
.implements Ljava/lang/Runnable;


# annotations
.annotation system Ldalvik/annotation/EnclosingClass;
    value = Ldev/pixelsuite/status/ported/SignalDrawable;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x0
    name = null
.end annotation


# instance fields
.field final synthetic this$0:Ldev/pixelsuite/status/ported/SignalDrawable;


# direct methods
.method constructor <init>(Ldev/pixelsuite/status/ported/SignalDrawable;)V
    .registers 2

    .line 262
    iput-object p1, p0, Ldev/pixelsuite/status/ported/SignalDrawable$1;->this$0:Ldev/pixelsuite/status/ported/SignalDrawable;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public run()V
    .registers 4

    .line 265
    iget-object v0, p0, Ldev/pixelsuite/status/ported/SignalDrawable$1;->this$0:Ldev/pixelsuite/status/ported/SignalDrawable;

    invoke-static {v0}, Ldev/pixelsuite/status/ported/SignalDrawable;->access$004(Ldev/pixelsuite/status/ported/SignalDrawable;)I

    move-result v0

    const/4 v1, 0x3

    if-ne v0, v1, :cond_f

    .line 266
    iget-object v0, p0, Ldev/pixelsuite/status/ported/SignalDrawable$1;->this$0:Ldev/pixelsuite/status/ported/SignalDrawable;

    const/4 v1, 0x0

    invoke-static {v0, v1}, Ldev/pixelsuite/status/ported/SignalDrawable;->access$002(Ldev/pixelsuite/status/ported/SignalDrawable;I)I

    .line 268
    :cond_f
    iget-object v0, p0, Ldev/pixelsuite/status/ported/SignalDrawable$1;->this$0:Ldev/pixelsuite/status/ported/SignalDrawable;

    invoke-virtual {v0}, Landroid/graphics/drawable/DrawableWrapper;->invalidateSelf()V

    .line 269
    iget-object v0, p0, Ldev/pixelsuite/status/ported/SignalDrawable$1;->this$0:Ldev/pixelsuite/status/ported/SignalDrawable;

    invoke-static {v0}, Ldev/pixelsuite/status/ported/SignalDrawable;->access$200(Ldev/pixelsuite/status/ported/SignalDrawable;)Landroid/os/Handler;

    move-result-object v0

    iget-object p0, p0, Ldev/pixelsuite/status/ported/SignalDrawable$1;->this$0:Ldev/pixelsuite/status/ported/SignalDrawable;

    invoke-static {p0}, Ldev/pixelsuite/status/ported/SignalDrawable;->access$100(Ldev/pixelsuite/status/ported/SignalDrawable;)Ljava/lang/Runnable;

    move-result-object p0

    const-wide/16 v1, 0x3e8

    invoke-virtual {v0, p0, v1, v2}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    return-void
.end method
