.class Ldev/pixelsuite/clock/ported/KeyguardClockSwitch$2;
.super Landroid/transition/TransitionListenerAdapter;
.source "KeyguardClockSwitch.java"


# annotations
.annotation system Ldalvik/annotation/EnclosingMethod;
    value = Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->setKeyguardShowingHeader(Z)V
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

    .line 474
    iput-object p1, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch$2;->this$0:Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;

    invoke-direct {p0}, Landroid/transition/TransitionListenerAdapter;-><init>()V

    return-void
.end method


# virtual methods
.method public onTransitionEnd(Landroid/transition/Transition;)V
    .locals 2

    .line 477
    invoke-super {p0, p1}, Landroid/transition/TransitionListenerAdapter;->onTransitionEnd(Landroid/transition/Transition;)V

    .line 481
    iget-object v0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch$2;->this$0:Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;

    invoke-static {v0}, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->access$200(Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;)Z

    move-result v0

    if-eqz v0, :cond_0

    .line 482
    iget-object v0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch$2;->this$0:Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;

    invoke-static {v0}, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->access$300(Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;)Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;

    move-result-object v0

    const/16 v1, 0x8

    invoke-virtual {v0, v1}, Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;->setVisibility(I)V

    .line 484
    :cond_0
    invoke-virtual {p1, p0}, Landroid/transition/Transition;->removeListener(Landroid/transition/Transition$TransitionListener;)Landroid/transition/Transition;

    return-void
.end method
