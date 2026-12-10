.class Ldev/pixelsuite/clock/ported/KeyguardClockSwitch$1;
.super Ljava/lang/Object;
.source "KeyguardClockSwitch.java"

# interfaces
.implements Ldev/pixelsuite/clock/ClockServices$StateListener;


# annotations
.annotation system Ldalvik/annotation/EnclosingClass;
    value = Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x0
    name = null
.end annotation


# instance fields
.field final synthetic this$0:Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;


# direct methods
.method constructor <init>(Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;)V
    .locals 0

    .line 139
    iput-object p1, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch$1;->this$0:Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public onStateChanged(I)V
    .locals 1

    .line 142
    iget-object v0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch$1;->this$0:Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;

    invoke-static {v0, p1}, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->access$002(Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;I)I

    .line 143
    iget-object p0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch$1;->this$0:Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;

    invoke-static {p0}, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->access$100(Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;)V

    return-void
.end method
