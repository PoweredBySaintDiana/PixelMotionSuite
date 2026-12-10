.class public Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;
.super Landroid/widget/RelativeLayout;
.source "KeyguardClockSwitch.java"


# annotations
.annotation system Ldalvik/annotation/MemberClasses;
    value = {
        Ldev/pixelsuite/clock/ported/KeyguardClockSwitch$ClockVisibilityTransition;
    }
.end annotation


# instance fields
.field private mBigClockContainer:Landroid/view/ViewGroup;

.field private final mBoldClockTransition:Ldev/pixelsuite/clock/ported/KeyguardClockSwitch$ClockVisibilityTransition;

.field private mClockChangedListener:Ldev/pixelsuite/clock/ClockServices$ClockChangedListener;

.field private final mClockManager:Ldev/pixelsuite/clock/ClockServices$Manager;

.field private mClockPlugin:Ldev/pixelsuite/clock/ClockServices$Plugin;

.field private final mClockTransition:Ldev/pixelsuite/clock/ported/KeyguardClockSwitch$ClockVisibilityTransition;

.field private mClockView:Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;

.field private mClockViewBold:Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;

.field private mColorPalette:[I

.field private final mColorsListener:Ldev/pixelsuite/clock/ClockServices$OnColorsChangedListener;

.field private mDarkAmount:F

.field private mHasVisibleNotifications:Z

.field private mKeyguardStatusArea:Landroid/view/View;

.field private mShowingHeader:Z

.field private mSmallClockFrame:Landroid/widget/FrameLayout;

.field private final mStateListener:Ldev/pixelsuite/clock/ClockServices$StateListener;

.field private mStatusBarState:I

.field private final mStatusBarStateController:Ldev/pixelsuite/clock/ClockServices$StatusController;

.field private mSupportsDarkText:Z

.field private final mSysuiColorExtractor:Ldev/pixelsuite/clock/ClockServices$SysuiColorExtractor;

.field private final mTransition:Landroid/transition/Transition;


# direct methods
.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;Ldev/pixelsuite/clock/ClockServices$StatusController;Ldev/pixelsuite/clock/ClockServices$SysuiColorExtractor;Ldev/pixelsuite/clock/ClockServices$Manager;)V
    .locals 0

    .line 164
    invoke-direct {p0, p1, p2}, Landroid/widget/RelativeLayout;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V

    .line 138
    new-instance p1, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch$1;

    invoke-direct {p1, p0}, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch$1;-><init>(Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;)V

    iput-object p1, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mStateListener:Ldev/pixelsuite/clock/ClockServices$StateListener;

    .line 147
    new-instance p1, Ldev/pixelsuite/clock/ported/-$$Lambda$KeyguardClockSwitch$H31kNGqlEfE-tZQZgrBtirdKZKc;

    invoke-direct {p1, p0}, Ldev/pixelsuite/clock/ported/-$$Lambda$KeyguardClockSwitch$H31kNGqlEfE-tZQZgrBtirdKZKc;-><init>(Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;)V

    iput-object p1, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockChangedListener:Ldev/pixelsuite/clock/ClockServices$ClockChangedListener;

    .line 154
    new-instance p1, Ldev/pixelsuite/clock/ported/-$$Lambda$KeyguardClockSwitch$1K4q2TFTethGttjK4WWfYw-lPoo;

    invoke-direct {p1, p0}, Ldev/pixelsuite/clock/ported/-$$Lambda$KeyguardClockSwitch$1K4q2TFTethGttjK4WWfYw-lPoo;-><init>(Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;)V

    iput-object p1, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mColorsListener:Ldev/pixelsuite/clock/ClockServices$OnColorsChangedListener;

    .line 165
    iput-object p3, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mStatusBarStateController:Ldev/pixelsuite/clock/ClockServices$StatusController;

    .line 166
    iget-object p1, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mStatusBarStateController:Ldev/pixelsuite/clock/ClockServices$StatusController;

    invoke-interface {p1}, Ldev/pixelsuite/clock/ClockServices$StatusController;->getState()I

    move-result p1

    iput p1, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mStatusBarState:I

    .line 167
    iput-object p4, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mSysuiColorExtractor:Ldev/pixelsuite/clock/ClockServices$SysuiColorExtractor;

    .line 168
    iput-object p5, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockManager:Ldev/pixelsuite/clock/ClockServices$Manager;

    .line 170
    new-instance p1, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch$ClockVisibilityTransition;

    invoke-direct {p1, p0}, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch$ClockVisibilityTransition;-><init>(Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;)V

    const p2, 0x3e99999a    # 0.3f

    invoke-virtual {p1, p2}, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch$ClockVisibilityTransition;->setCutoff(F)Ldev/pixelsuite/clock/ported/KeyguardClockSwitch$ClockVisibilityTransition;

    iput-object p1, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockTransition:Ldev/pixelsuite/clock/ported/KeyguardClockSwitch$ClockVisibilityTransition;

    .line 172
    iget-object p1, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockTransition:Ldev/pixelsuite/clock/ported/KeyguardClockSwitch$ClockVisibilityTransition;

    sget p2, Ldev/pixelsuite/clock/ClockServices$Ids;->default_clock_view:I

    invoke-virtual {p1, p2}, Landroid/transition/Visibility;->addTarget(I)Landroid/transition/Transition;

    .line 173
    new-instance p1, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch$ClockVisibilityTransition;

    invoke-direct {p1, p0}, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch$ClockVisibilityTransition;-><init>(Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;)V

    const p2, 0x3f333333    # 0.7f

    invoke-virtual {p1, p2}, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch$ClockVisibilityTransition;->setCutoff(F)Ldev/pixelsuite/clock/ported/KeyguardClockSwitch$ClockVisibilityTransition;

    iput-object p1, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mBoldClockTransition:Ldev/pixelsuite/clock/ported/KeyguardClockSwitch$ClockVisibilityTransition;

    .line 175
    iget-object p1, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mBoldClockTransition:Ldev/pixelsuite/clock/ported/KeyguardClockSwitch$ClockVisibilityTransition;

    sget p2, Ldev/pixelsuite/clock/ClockServices$Ids;->default_clock_view_bold:I

    invoke-virtual {p1, p2}, Landroid/transition/Visibility;->addTarget(I)Landroid/transition/Transition;

    .line 176
    new-instance p1, Landroid/transition/TransitionSet;

    invoke-direct {p1}, Landroid/transition/TransitionSet;-><init>()V

    const/4 p2, 0x0

    .line 177
    invoke-virtual {p1, p2}, Landroid/transition/TransitionSet;->setOrdering(I)Landroid/transition/TransitionSet;

    move-result-object p1

    iget-object p2, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockTransition:Ldev/pixelsuite/clock/ported/KeyguardClockSwitch$ClockVisibilityTransition;

    .line 178
    invoke-virtual {p1, p2}, Landroid/transition/TransitionSet;->addTransition(Landroid/transition/Transition;)Landroid/transition/TransitionSet;

    move-result-object p1

    iget-object p2, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mBoldClockTransition:Ldev/pixelsuite/clock/ported/KeyguardClockSwitch$ClockVisibilityTransition;

    .line 179
    invoke-virtual {p1, p2}, Landroid/transition/TransitionSet;->addTransition(Landroid/transition/Transition;)Landroid/transition/TransitionSet;

    move-result-object p1

    const-wide/16 p2, 0x113

    .line 180
    invoke-virtual {p1, p2, p3}, Landroid/transition/TransitionSet;->setDuration(J)Landroid/transition/TransitionSet;

    move-result-object p1

    sget-object p2, Ldev/pixelsuite/clock/ClockServices$Interpolators;->LINEAR_OUT_SLOW_IN:Landroid/view/animation/Interpolator;

    .line 181
    invoke-virtual {p1, p2}, Landroid/transition/TransitionSet;->setInterpolator(Landroid/animation/TimeInterpolator;)Landroid/transition/TransitionSet;

    move-result-object p1

    iput-object p1, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mTransition:Landroid/transition/Transition;

    return-void
.end method

.method static synthetic access$002(Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;I)I
    .locals 0

    .line 51
    iput p1, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mStatusBarState:I

    return p1
.end method

.method static synthetic access$100(Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;)V
    .locals 0

    .line 51
    invoke-direct {p0}, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->updateBigClockVisibility()V

    return-void
.end method

.method static synthetic access$200(Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;)Z
    .locals 0

    .line 51
    iget-boolean p0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mShowingHeader:Z

    return p0
.end method

.method static synthetic access$300(Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;)Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;
    .locals 0

    .line 51
    iget-object p0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockView:Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;

    return-object p0
.end method

.method public static synthetic lambda$H31kNGqlEfE-tZQZgrBtirdKZKc(Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;Ldev/pixelsuite/clock/ClockServices$Plugin;)V
    .locals 0

    invoke-direct {p0, p1}, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->setClockPlugin(Ldev/pixelsuite/clock/ClockServices$Plugin;)V

    return-void
.end method

.method private setClockPlugin(Ldev/pixelsuite/clock/ClockServices$Plugin;)V
    .locals 6

    .line 224
    iget-object v0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockPlugin:Ldev/pixelsuite/clock/ClockServices$Plugin;

    if-eqz v0, :cond_2

    .line 225
    invoke-interface {v0}, Ldev/pixelsuite/clock/ClockServices$Plugin;->getView()Landroid/view/View;

    move-result-object v0

    if-eqz v0, :cond_0

    .line 226
    invoke-virtual {v0}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    move-result-object v1

    iget-object v2, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mSmallClockFrame:Landroid/widget/FrameLayout;

    if-ne v1, v2, :cond_0

    .line 227
    invoke-virtual {v2, v0}, Landroid/widget/FrameLayout;->removeView(Landroid/view/View;)V

    .line 229
    :cond_0
    iget-object v0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mBigClockContainer:Landroid/view/ViewGroup;

    if-eqz v0, :cond_1

    .line 230
    invoke-virtual {v0}, Landroid/view/ViewGroup;->removeAllViews()V

    .line 231
    invoke-direct {p0}, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->updateBigClockVisibility()V

    .line 233
    :cond_1
    iget-object v0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockPlugin:Ldev/pixelsuite/clock/ClockServices$Plugin;

    invoke-interface {v0}, Ldev/pixelsuite/clock/ClockServices$Plugin;->onDestroyView()V

    const/4 v0, 0x0

    .line 234
    iput-object v0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockPlugin:Ldev/pixelsuite/clock/ClockServices$Plugin;

    :cond_2
    const/16 v0, 0x8

    if-nez p1, :cond_4

    .line 237
    iget-boolean p1, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mShowingHeader:Z

    const/4 v1, 0x0

    if-eqz p1, :cond_3

    .line 238
    iget-object p1, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockView:Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;

    invoke-virtual {p1, v0}, Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;->setVisibility(I)V

    .line 239
    iget-object p1, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockViewBold:Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;

    invoke-virtual {p1, v1}, Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;->setVisibility(I)V

    goto :goto_0

    .line 241
    :cond_3
    iget-object p1, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockView:Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;

    invoke-virtual {p1, v1}, Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;->setVisibility(I)V

    .line 242
    iget-object p1, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockViewBold:Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;

    const/4 v0, 0x4

    invoke-virtual {p1, v0}, Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;->setVisibility(I)V

    .line 244
    :goto_0
    iget-object p0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mKeyguardStatusArea:Landroid/view/View;

    invoke-virtual {p0, v1}, Landroid/view/View;->setVisibility(I)V

    return-void

    .line 248
    :cond_4
    invoke-interface {p1}, Ldev/pixelsuite/clock/ClockServices$Plugin;->getView()Landroid/view/View;

    move-result-object v1

    if-eqz v1, :cond_5

    .line 250
    iget-object v2, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mSmallClockFrame:Landroid/widget/FrameLayout;

    new-instance v3, Landroid/view/ViewGroup$LayoutParams;

    const/4 v4, -0x2

    const/4 v5, -0x1

    invoke-direct {v3, v5, v4}, Landroid/view/ViewGroup$LayoutParams;-><init>(II)V

    invoke-virtual {v2, v1, v5, v3}, Landroid/widget/FrameLayout;->addView(Landroid/view/View;ILandroid/view/ViewGroup$LayoutParams;)V

    .line 253
    iget-object v1, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockView:Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;

    invoke-virtual {v1, v0}, Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;->setVisibility(I)V

    .line 254
    iget-object v1, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockViewBold:Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;

    invoke-virtual {v1, v0}, Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;->setVisibility(I)V

    .line 256
    :cond_5
    invoke-interface {p1}, Ldev/pixelsuite/clock/ClockServices$Plugin;->getBigClockView()Landroid/view/View;

    move-result-object v1

    if-eqz v1, :cond_6

    .line 257
    iget-object v2, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mBigClockContainer:Landroid/view/ViewGroup;

    if-eqz v2, :cond_6

    .line 258
    invoke-virtual {v2, v1}, Landroid/view/ViewGroup;->addView(Landroid/view/View;)V

    .line 259
    invoke-direct {p0}, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->updateBigClockVisibility()V

    .line 262
    :cond_6
    invoke-interface {p1}, Ldev/pixelsuite/clock/ClockServices$Plugin;->shouldShowStatusArea()Z

    move-result v1

    if-nez v1, :cond_7

    .line 263
    iget-object v1, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mKeyguardStatusArea:Landroid/view/View;

    invoke-virtual {v1, v0}, Landroid/view/View;->setVisibility(I)V

    .line 266
    :cond_7
    iput-object p1, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockPlugin:Ldev/pixelsuite/clock/ClockServices$Plugin;

    .line 267
    iget-object p1, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockPlugin:Ldev/pixelsuite/clock/ClockServices$Plugin;

    invoke-virtual {p0}, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->getPaint()Landroid/graphics/Paint;

    move-result-object v0

    invoke-virtual {v0}, Landroid/graphics/Paint;->getStyle()Landroid/graphics/Paint$Style;

    move-result-object v0

    invoke-interface {p1, v0}, Ldev/pixelsuite/clock/ClockServices$Plugin;->setStyle(Landroid/graphics/Paint$Style;)V

    .line 268
    iget-object p1, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockPlugin:Ldev/pixelsuite/clock/ClockServices$Plugin;

    invoke-virtual {p0}, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->getCurrentTextColor()I

    move-result v0

    invoke-interface {p1, v0}, Ldev/pixelsuite/clock/ClockServices$Plugin;->setTextColor(I)V

    .line 269
    iget-object p1, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockPlugin:Ldev/pixelsuite/clock/ClockServices$Plugin;

    iget v0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mDarkAmount:F

    invoke-interface {p1, v0}, Ldev/pixelsuite/clock/ClockServices$Plugin;->setDarkAmount(F)V

    .line 270
    iget-object p1, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mColorPalette:[I

    if-eqz p1, :cond_8

    .line 271
    iget-object v0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockPlugin:Ldev/pixelsuite/clock/ClockServices$Plugin;

    iget-boolean p0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mSupportsDarkText:Z

    invoke-interface {v0, p0, p1}, Ldev/pixelsuite/clock/ClockServices$Plugin;->setColorPalette(Z[I)V

    :cond_8
    return-void
.end method

.method private updateBigClockAlpha()V
    .locals 2

    .line 435
    iget-object v0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mBigClockContainer:Landroid/view/ViewGroup;

    if-eqz v0, :cond_2

    .line 436
    iget-boolean v0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mHasVisibleNotifications:Z

    if-eqz v0, :cond_0

    iget v0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mDarkAmount:F

    goto :goto_0

    :cond_0
    const/high16 v0, 0x3f800000    # 1.0f

    .line 437
    :goto_0
    iget-object v1, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mBigClockContainer:Landroid/view/ViewGroup;

    invoke-virtual {v1, v0}, Landroid/view/ViewGroup;->setAlpha(F)V

    const/4 v1, 0x0

    cmpl-float v0, v0, v1

    const/4 v1, 0x4

    if-nez v0, :cond_1

    .line 439
    iget-object p0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mBigClockContainer:Landroid/view/ViewGroup;

    invoke-virtual {p0, v1}, Landroid/view/ViewGroup;->setVisibility(I)V

    goto :goto_1

    .line 440
    :cond_1
    iget-object v0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mBigClockContainer:Landroid/view/ViewGroup;

    invoke-virtual {v0}, Landroid/view/ViewGroup;->getVisibility()I

    move-result v0

    if-ne v0, v1, :cond_2

    .line 441
    iget-object p0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mBigClockContainer:Landroid/view/ViewGroup;

    const/4 v0, 0x0

    invoke-virtual {p0, v0}, Landroid/view/ViewGroup;->setVisibility(I)V

    :cond_2
    :goto_1
    return-void
.end method

.method private updateBigClockVisibility()V
    .locals 4

    .line 421
    iget-object v0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mBigClockContainer:Landroid/view/ViewGroup;

    if-nez v0, :cond_0

    return-void

    .line 424
    :cond_0
    iget v0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mStatusBarState:I

    const/4 v1, 0x0

    const/4 v2, 0x1

    if-eq v0, v2, :cond_2

    const/4 v3, 0x2

    if-ne v0, v3, :cond_1

    goto :goto_0

    :cond_1
    move v2, v1

    :cond_2
    :goto_0
    if-eqz v2, :cond_3

    .line 427
    iget-object v0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mBigClockContainer:Landroid/view/ViewGroup;

    invoke-virtual {v0}, Landroid/view/ViewGroup;->getChildCount()I

    move-result v0

    if-eqz v0, :cond_3

    goto :goto_1

    :cond_3
    const/16 v1, 0x8

    .line 429
    :goto_1
    iget-object v0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mBigClockContainer:Landroid/view/ViewGroup;

    invoke-virtual {v0}, Landroid/view/ViewGroup;->getVisibility()I

    move-result v0

    if-eq v0, v1, :cond_4

    .line 430
    iget-object p0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mBigClockContainer:Landroid/view/ViewGroup;

    invoke-virtual {p0, v1}, Landroid/view/ViewGroup;->setVisibility(I)V

    :cond_4
    return-void
.end method

.method private updateColors()V
    .locals 2

    .line 411
    iget-object v0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mSysuiColorExtractor:Ldev/pixelsuite/clock/ClockServices$SysuiColorExtractor;

    const/4 v1, 0x2

    invoke-virtual {v0, v1}, Ldev/pixelsuite/clock/ClockServices$ColorExtractor;->getColors(I)Ldev/pixelsuite/clock/ClockServices$GradientColors;

    move-result-object v0

    .line 413
    invoke-virtual {v0}, Ldev/pixelsuite/clock/ClockServices$GradientColors;->supportsDarkText()Z

    move-result v1

    iput-boolean v1, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mSupportsDarkText:Z

    .line 414
    invoke-virtual {v0}, Ldev/pixelsuite/clock/ClockServices$GradientColors;->getColorPalette()[I

    move-result-object v0

    iput-object v0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mColorPalette:[I

    .line 415
    iget-object v0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockPlugin:Ldev/pixelsuite/clock/ClockServices$Plugin;

    if-eqz v0, :cond_0

    .line 416
    iget-boolean v1, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mSupportsDarkText:Z

    iget-object p0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mColorPalette:[I

    invoke-interface {v0, v1, p0}, Ldev/pixelsuite/clock/ClockServices$Plugin;->setColorPalette(Z[I)V

    :cond_0
    return-void
.end method


# virtual methods
.method public dump(Ljava/io/FileDescriptor;Ljava/io/PrintWriter;[Ljava/lang/String;)V
    .locals 0

    const-string p1, "KeyguardClockSwitch:"

    .line 511
    invoke-virtual {p2, p1}, Ljava/io/PrintWriter;->println(Ljava/lang/String;)V

    .line 512
    new-instance p1, Ljava/lang/StringBuilder;

    invoke-direct {p1}, Ljava/lang/StringBuilder;-><init>()V

    const-string p3, "  mClockPlugin: "

    invoke-virtual {p1, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    iget-object p3, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockPlugin:Ldev/pixelsuite/clock/ClockServices$Plugin;

    invoke-virtual {p1, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-virtual {p2, p1}, Ljava/io/PrintWriter;->println(Ljava/lang/String;)V

    .line 513
    new-instance p1, Ljava/lang/StringBuilder;

    invoke-direct {p1}, Ljava/lang/StringBuilder;-><init>()V

    const-string p3, "  mClockView: "

    invoke-virtual {p1, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    iget-object p3, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockView:Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;

    invoke-virtual {p1, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-virtual {p2, p1}, Ljava/io/PrintWriter;->println(Ljava/lang/String;)V

    .line 514
    new-instance p1, Ljava/lang/StringBuilder;

    invoke-direct {p1}, Ljava/lang/StringBuilder;-><init>()V

    const-string p3, "  mClockViewBold: "

    invoke-virtual {p1, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    iget-object p3, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockViewBold:Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;

    invoke-virtual {p1, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-virtual {p2, p1}, Ljava/io/PrintWriter;->println(Ljava/lang/String;)V

    .line 515
    new-instance p1, Ljava/lang/StringBuilder;

    invoke-direct {p1}, Ljava/lang/StringBuilder;-><init>()V

    const-string p3, "  mSmallClockFrame: "

    invoke-virtual {p1, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    iget-object p3, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mSmallClockFrame:Landroid/widget/FrameLayout;

    invoke-virtual {p1, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-virtual {p2, p1}, Ljava/io/PrintWriter;->println(Ljava/lang/String;)V

    .line 516
    new-instance p1, Ljava/lang/StringBuilder;

    invoke-direct {p1}, Ljava/lang/StringBuilder;-><init>()V

    const-string p3, "  mBigClockContainer: "

    invoke-virtual {p1, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    iget-object p3, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mBigClockContainer:Landroid/view/ViewGroup;

    invoke-virtual {p1, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-virtual {p2, p1}, Ljava/io/PrintWriter;->println(Ljava/lang/String;)V

    .line 517
    new-instance p1, Ljava/lang/StringBuilder;

    invoke-direct {p1}, Ljava/lang/StringBuilder;-><init>()V

    const-string p3, "  mKeyguardStatusArea: "

    invoke-virtual {p1, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    iget-object p3, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mKeyguardStatusArea:Landroid/view/View;

    invoke-virtual {p1, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-virtual {p2, p1}, Ljava/io/PrintWriter;->println(Ljava/lang/String;)V

    .line 518
    new-instance p1, Ljava/lang/StringBuilder;

    invoke-direct {p1}, Ljava/lang/StringBuilder;-><init>()V

    const-string p3, "  mDarkAmount: "

    invoke-virtual {p1, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    iget p3, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mDarkAmount:F

    invoke-virtual {p1, p3}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-virtual {p2, p1}, Ljava/io/PrintWriter;->println(Ljava/lang/String;)V

    .line 519
    new-instance p1, Ljava/lang/StringBuilder;

    invoke-direct {p1}, Ljava/lang/StringBuilder;-><init>()V

    const-string p3, "  mShowingHeader: "

    invoke-virtual {p1, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    iget-boolean p3, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mShowingHeader:Z

    invoke-virtual {p1, p3}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-virtual {p2, p1}, Ljava/io/PrintWriter;->println(Ljava/lang/String;)V

    .line 520
    new-instance p1, Ljava/lang/StringBuilder;

    invoke-direct {p1}, Ljava/lang/StringBuilder;-><init>()V

    const-string p3, "  mSupportsDarkText: "

    invoke-virtual {p1, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    iget-boolean p3, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mSupportsDarkText:Z

    invoke-virtual {p1, p3}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-virtual {p2, p1}, Ljava/io/PrintWriter;->println(Ljava/lang/String;)V

    .line 521
    new-instance p1, Ljava/lang/StringBuilder;

    invoke-direct {p1}, Ljava/lang/StringBuilder;-><init>()V

    const-string p3, "  mColorPalette: "

    invoke-virtual {p1, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    iget-object p0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mColorPalette:[I

    invoke-static {p0}, Ljava/util/Arrays;->toString([I)Ljava/lang/String;

    move-result-object p0

    invoke-virtual {p1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0

    invoke-virtual {p2, p0}, Ljava/io/PrintWriter;->println(Ljava/lang/String;)V

    return-void
.end method

.method getClockChangedListener()Ldev/pixelsuite/clock/ClockServices$ClockChangedListener;
    .locals 0

    .line 502
    iget-object p0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockChangedListener:Ldev/pixelsuite/clock/ClockServices$ClockChangedListener;

    return-object p0
.end method

.method public getCurrentTextColor()I
    .locals 0

    .line 365
    iget-object p0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockView:Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;

    invoke-virtual {p0}, Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;->getCurrentTextColor()I

    move-result p0

    return p0
.end method

.method public getPaint()Landroid/graphics/Paint;
    .locals 0

    .line 361
    iget-object p0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockView:Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;

    invoke-virtual {p0}, Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;->getPaint()Landroid/text/TextPaint;

    move-result-object p0

    return-object p0
.end method

.method getPreferredY(I)I
    .locals 0

    .line 379
    iget-object p0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockPlugin:Ldev/pixelsuite/clock/ClockServices$Plugin;

    if-eqz p0, :cond_0

    .line 380
    invoke-interface {p0, p1}, Ldev/pixelsuite/clock/ClockServices$Plugin;->getPreferredY(I)I

    move-result p0

    return p0

    .line 382
    :cond_0
    div-int/lit8 p1, p1, 0x2

    return p1
.end method

.method getStateListener()Ldev/pixelsuite/clock/ClockServices$StateListener;
    .locals 0

    .line 507
    iget-object p0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mStateListener:Ldev/pixelsuite/clock/ClockServices$StateListener;

    return-object p0
.end method

.method public getTextSize()F
    .locals 0

    .line 369
    iget-object p0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockView:Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;

    invoke-virtual {p0}, Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;->getTextSize()F

    move-result p0

    return p0
.end method

.method public hasCustomClock()Z
    .locals 0

    .line 188
    iget-object p0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockPlugin:Ldev/pixelsuite/clock/ClockServices$Plugin;

    if-eqz p0, :cond_0

    const/4 p0, 0x1

    goto :goto_0

    :cond_0
    const/4 p0, 0x0

    :goto_0
    return p0
.end method

.method public synthetic lambda$new$0$KeyguardClockSwitch(Ldev/pixelsuite/clock/ClockServices$ColorExtractor;I)V
    .locals 0

    and-int/lit8 p1, p2, 0x2

    if-eqz p1, :cond_0

    .line 156
    invoke-direct {p0}, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->updateColors()V

    :cond_0
    return-void
.end method

.method protected onAttachedToWindow()V
    .locals 2

    .line 202
    invoke-super {p0}, Landroid/widget/RelativeLayout;->onAttachedToWindow()V

    .line 206
    iget-object v0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mStatusBarStateController:Ldev/pixelsuite/clock/ClockServices$StatusController;

    iget-object v1, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mStateListener:Ldev/pixelsuite/clock/ClockServices$StateListener;

    invoke-interface {v0, v1}, Ldev/pixelsuite/clock/ClockServices$StatusController;->addCallback(Ldev/pixelsuite/clock/ClockServices$StateListener;)V

    .line 207
    iget-object v0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mSysuiColorExtractor:Ldev/pixelsuite/clock/ClockServices$SysuiColorExtractor;

    iget-object v1, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mColorsListener:Ldev/pixelsuite/clock/ClockServices$OnColorsChangedListener;

    invoke-virtual {v0, v1}, Ldev/pixelsuite/clock/ClockServices$ColorExtractor;->addOnColorsChangedListener(Ldev/pixelsuite/clock/ClockServices$OnColorsChangedListener;)V

    .line 208
    invoke-direct {p0}, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->updateColors()V

    return-void
.end method

.method protected onDetachedFromWindow()V
    .locals 2

    .line 213
    invoke-super {p0}, Landroid/widget/RelativeLayout;->onDetachedFromWindow()V

    .line 217
    iget-object v0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mStatusBarStateController:Ldev/pixelsuite/clock/ClockServices$StatusController;

    iget-object v1, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mStateListener:Ldev/pixelsuite/clock/ClockServices$StateListener;

    invoke-interface {v0, v1}, Ldev/pixelsuite/clock/ClockServices$StatusController;->removeCallback(Ldev/pixelsuite/clock/ClockServices$StateListener;)V

    .line 218
    iget-object v0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mSysuiColorExtractor:Ldev/pixelsuite/clock/ClockServices$SysuiColorExtractor;

    iget-object v1, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mColorsListener:Ldev/pixelsuite/clock/ClockServices$OnColorsChangedListener;

    invoke-virtual {v0, v1}, Ldev/pixelsuite/clock/ClockServices$ColorExtractor;->removeOnColorsChangedListener(Ldev/pixelsuite/clock/ClockServices$OnColorsChangedListener;)V

    const/4 v0, 0x0

    .line 219
    invoke-direct {p0, v0}, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->setClockPlugin(Ldev/pixelsuite/clock/ClockServices$Plugin;)V

    return-void
.end method

.method protected onFinishInflate()V
    .locals 1

    .line 193
    invoke-super {p0}, Landroid/widget/RelativeLayout;->onFinishInflate()V

    .line 194
    sget v0, Ldev/pixelsuite/clock/ClockServices$Ids;->default_clock_view:I

    invoke-virtual {p0, v0}, Landroid/widget/RelativeLayout;->findViewById(I)Landroid/view/View;

    move-result-object v0

    check-cast v0, Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;

    iput-object v0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockView:Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;

    .line 195
    sget v0, Ldev/pixelsuite/clock/ClockServices$Ids;->default_clock_view_bold:I

    invoke-virtual {p0, v0}, Landroid/widget/RelativeLayout;->findViewById(I)Landroid/view/View;

    move-result-object v0

    check-cast v0, Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;

    iput-object v0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockViewBold:Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;

    .line 196
    sget v0, Ldev/pixelsuite/clock/ClockServices$Ids;->clock_view:I

    invoke-virtual {p0, v0}, Landroid/widget/RelativeLayout;->findViewById(I)Landroid/view/View;

    move-result-object v0

    check-cast v0, Landroid/widget/FrameLayout;

    iput-object v0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mSmallClockFrame:Landroid/widget/FrameLayout;

    .line 197
    sget v0, Ldev/pixelsuite/clock/ClockServices$Ids;->keyguard_status_area:I

    invoke-virtual {p0, v0}, Landroid/widget/RelativeLayout;->findViewById(I)Landroid/view/View;

    move-result-object v0

    iput-object v0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mKeyguardStatusArea:Landroid/view/View;

    return-void
.end method

.method public onTimeZoneChanged(Ljava/util/TimeZone;)V
    .locals 0

    .line 405
    iget-object p0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockPlugin:Ldev/pixelsuite/clock/ClockServices$Plugin;

    if-eqz p0, :cond_0

    .line 406
    invoke-interface {p0, p1}, Ldev/pixelsuite/clock/ClockServices$Plugin;->onTimeZoneChanged(Ljava/util/TimeZone;)V

    :cond_0
    return-void
.end method

.method public refresh()V
    .locals 2

    .line 390
    iget-object v0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockView:Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;

    invoke-virtual {v0}, Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;->refresh()V

    .line 391
    iget-object v0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockViewBold:Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;

    invoke-virtual {v0}, Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;->refresh()V

    .line 392
    iget-object v0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockPlugin:Ldev/pixelsuite/clock/ClockServices$Plugin;

    if-eqz v0, :cond_0

    .line 393
    invoke-interface {v0}, Ldev/pixelsuite/clock/ClockServices$Plugin;->onTimeTick()V

    .line 395
    :cond_0
    sget-boolean v0, Landroid/os/Build;->IS_DEBUGGABLE:Z

    if-eqz v0, :cond_1

    .line 397
    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    const-string v1, "Updating clock: "

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    iget-object p0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockView:Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;

    invoke-virtual {p0}, Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;->getText()Ljava/lang/CharSequence;

    move-result-object p0

    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0

    const-string v0, "KeyguardClockSwitch"

    invoke-static {v0, p0}, Landroid/util/Log;->d(Ljava/lang/String;Ljava/lang/String;)I

    :cond_1
    return-void
.end method

.method public setBigClockContainer(Landroid/view/ViewGroup;)V
    .locals 1

    .line 279
    iget-object v0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockPlugin:Ldev/pixelsuite/clock/ClockServices$Plugin;

    if-eqz v0, :cond_0

    if-eqz p1, :cond_0

    .line 280
    invoke-interface {v0}, Ldev/pixelsuite/clock/ClockServices$Plugin;->getBigClockView()Landroid/view/View;

    move-result-object v0

    if-eqz v0, :cond_0

    .line 282
    invoke-virtual {p1, v0}, Landroid/view/ViewGroup;->addView(Landroid/view/View;)V

    .line 285
    :cond_0
    iput-object p1, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mBigClockContainer:Landroid/view/ViewGroup;

    .line 286
    invoke-direct {p0}, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->updateBigClockVisibility()V

    return-void
.end method

.method public setDarkAmount(F)V
    .locals 1

    .line 336
    iput p1, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mDarkAmount:F

    .line 337
    iget-object v0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockPlugin:Ldev/pixelsuite/clock/ClockServices$Plugin;

    if-eqz v0, :cond_0

    .line 338
    invoke-interface {v0, p1}, Ldev/pixelsuite/clock/ClockServices$Plugin;->setDarkAmount(F)V

    .line 340
    :cond_0
    invoke-direct {p0}, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->updateBigClockAlpha()V

    return-void
.end method

.method public setFormat12Hour(Ljava/lang/CharSequence;)V
    .locals 1

    .line 321
    iget-object v0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockView:Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;

    invoke-virtual {v0, p1}, Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;->setFormat12Hour(Ljava/lang/CharSequence;)V

    .line 322
    iget-object p0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockViewBold:Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;

    invoke-virtual {p0, p1}, Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;->setFormat12Hour(Ljava/lang/CharSequence;)V

    return-void
.end method

.method public setFormat24Hour(Ljava/lang/CharSequence;)V
    .locals 1

    .line 326
    iget-object v0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockView:Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;

    invoke-virtual {v0, p1}, Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;->setFormat24Hour(Ljava/lang/CharSequence;)V

    .line 327
    iget-object p0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockViewBold:Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;

    invoke-virtual {p0, p1}, Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;->setFormat24Hour(Ljava/lang/CharSequence;)V

    return-void
.end method

.method setHasVisibleNotifications(Z)V
    .locals 3

    .line 347
    iget-boolean v0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mHasVisibleNotifications:Z

    if-ne p1, v0, :cond_0

    return-void

    .line 350
    :cond_0
    iput-boolean p1, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mHasVisibleNotifications:Z

    .line 351
    iget p1, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mDarkAmount:F

    const/4 v0, 0x0

    cmpl-float p1, p1, v0

    if-nez p1, :cond_1

    iget-object p1, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mBigClockContainer:Landroid/view/ViewGroup;

    if-eqz p1, :cond_1

    .line 353
    new-instance v0, Landroid/transition/Fade;

    invoke-direct {v0}, Landroid/transition/Fade;-><init>()V

    const-wide/16 v1, 0x113

    .line 354
    invoke-virtual {v0, v1, v2}, Landroid/transition/Fade;->setDuration(J)Landroid/transition/Transition;

    move-result-object v0

    iget-object v1, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mBigClockContainer:Landroid/view/ViewGroup;

    invoke-virtual {v0, v1}, Landroid/transition/Transition;->addTarget(Landroid/view/View;)Landroid/transition/Transition;

    move-result-object v0

    .line 353
    invoke-static {p1, v0}, Landroid/transition/TransitionManager;->beginDelayedTransition(Landroid/view/ViewGroup;Landroid/transition/Transition;)V

    .line 357
    :cond_1
    invoke-direct {p0}, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->updateBigClockAlpha()V

    return-void
.end method

.method setKeyguardShowingHeader(Z)V
    .locals 4

    .line 451
    iget-boolean v0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mShowingHeader:Z

    if-ne v0, p1, :cond_0

    return-void

    .line 454
    :cond_0
    iput-boolean p1, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mShowingHeader:Z

    .line 455
    invoke-virtual {p0}, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->hasCustomClock()Z

    move-result v0

    if-eqz v0, :cond_1

    return-void

    .line 459
    :cond_1
    iget-object v0, p0, Landroid/widget/RelativeLayout;->mContext:Landroid/content/Context;

    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object v0

    sget v1, Ldev/pixelsuite/clock/ClockServices$Dimens;->widget_small_font_size:I

    invoke-virtual {v0, v1}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    move-result v0

    int-to-float v0, v0

    .line 461
    iget-object v1, p0, Landroid/widget/RelativeLayout;->mContext:Landroid/content/Context;

    invoke-virtual {v1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object v1

    sget v2, Ldev/pixelsuite/clock/ClockServices$Dimens;->widget_big_font_size:I

    invoke-virtual {v1, v2}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    move-result v1

    int-to-float v1, v1

    .line 463
    iget-object v2, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockTransition:Ldev/pixelsuite/clock/ported/KeyguardClockSwitch$ClockVisibilityTransition;

    div-float v3, v0, v1

    invoke-virtual {v2, v3}, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch$ClockVisibilityTransition;->setScale(F)Ldev/pixelsuite/clock/ported/KeyguardClockSwitch$ClockVisibilityTransition;

    .line 464
    iget-object v2, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mBoldClockTransition:Ldev/pixelsuite/clock/ported/KeyguardClockSwitch$ClockVisibilityTransition;

    div-float/2addr v1, v0

    invoke-virtual {v2, v1}, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch$ClockVisibilityTransition;->setScale(F)Ldev/pixelsuite/clock/ported/KeyguardClockSwitch$ClockVisibilityTransition;

    .line 469
    iget-object v0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockView:Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;

    invoke-virtual {v0}, Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;->getParent()Landroid/view/ViewParent;

    move-result-object v0

    check-cast v0, Landroid/view/ViewGroup;

    invoke-static {v0}, Landroid/transition/TransitionManager;->endTransitions(Landroid/view/ViewGroup;)V

    if-eqz p1, :cond_2

    .line 474
    iget-object v0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mTransition:Landroid/transition/Transition;

    new-instance v1, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch$2;

    invoke-direct {v1, p0}, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch$2;-><init>(Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;)V

    invoke-virtual {v0, v1}, Landroid/transition/Transition;->addListener(Landroid/transition/Transition$TransitionListener;)Landroid/transition/Transition;

    .line 489
    :cond_2
    iget-object v0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockView:Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;

    invoke-virtual {v0}, Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;->getParent()Landroid/view/ViewParent;

    move-result-object v0

    check-cast v0, Landroid/view/ViewGroup;

    iget-object v1, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mTransition:Landroid/transition/Transition;

    invoke-static {v0, v1}, Landroid/transition/TransitionManager;->beginDelayedTransition(Landroid/view/ViewGroup;Landroid/transition/Transition;)V

    .line 490
    iget-object v0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockView:Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;

    const/4 v1, 0x4

    const/4 v2, 0x0

    if-eqz p1, :cond_3

    move v3, v1

    goto :goto_0

    :cond_3
    move v3, v2

    :goto_0
    invoke-virtual {v0, v3}, Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;->setVisibility(I)V

    .line 491
    iget-object v0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockViewBold:Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;

    if-eqz p1, :cond_4

    move v1, v2

    :cond_4
    invoke-virtual {v0, v1}, Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;->setVisibility(I)V

    .line 492
    iget-object v0, p0, Landroid/widget/RelativeLayout;->mContext:Landroid/content/Context;

    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object v0

    if-eqz p1, :cond_5

    .line 493
    sget p1, Ldev/pixelsuite/clock/ClockServices$Dimens;->widget_vertical_padding_clock:I

    goto :goto_1

    :cond_5
    sget p1, Ldev/pixelsuite/clock/ClockServices$Dimens;->title_clock_padding:I

    .line 492
    :goto_1
    invoke-virtual {v0, p1}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    move-result p1

    .line 494
    iget-object v0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockView:Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;

    invoke-virtual {v0}, Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;->getPaddingLeft()I

    move-result v1

    iget-object v2, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockView:Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;

    invoke-virtual {v2}, Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;->getPaddingTop()I

    move-result v2

    iget-object v3, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockView:Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;

    .line 495
    invoke-virtual {v3}, Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;->getPaddingRight()I

    move-result v3

    .line 494
    invoke-virtual {v0, v1, v2, v3, p1}, Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;->setPadding(IIII)V

    .line 496
    iget-object v0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockViewBold:Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;

    invoke-virtual {v0}, Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;->getPaddingLeft()I

    move-result v1

    iget-object v2, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockViewBold:Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;

    invoke-virtual {v2}, Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;->getPaddingTop()I

    move-result v2

    iget-object p0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockViewBold:Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;

    .line 497
    invoke-virtual {p0}, Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;->getPaddingRight()I

    move-result p0

    .line 496
    invoke-virtual {v0, v1, v2, p0, p1}, Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;->setPadding(IIII)V

    return-void
.end method

.method public setShowCurrentUserTime(Z)V
    .locals 1

    .line 312
    iget-object v0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockView:Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;

    invoke-virtual {v0, p1}, Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;->setShowCurrentUserTime(Z)V

    .line 313
    iget-object p0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockViewBold:Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;

    invoke-virtual {p0, p1}, Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;->setShowCurrentUserTime(Z)V

    return-void
.end method

.method public setTextColor(I)V
    .locals 1

    .line 304
    iget-object v0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockView:Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;

    invoke-virtual {v0, p1}, Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;->setTextColor(I)V

    .line 305
    iget-object v0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockViewBold:Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;

    invoke-virtual {v0, p1}, Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;->setTextColor(I)V

    .line 306
    iget-object p0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockPlugin:Ldev/pixelsuite/clock/ClockServices$Plugin;

    if-eqz p0, :cond_0

    .line 307
    invoke-interface {p0, p1}, Ldev/pixelsuite/clock/ClockServices$Plugin;->setTextColor(I)V

    :cond_0
    return-void
.end method

.method public setTextSize(IF)V
    .locals 0

    .line 317
    iget-object p0, p0, Ldev/pixelsuite/clock/ported/KeyguardClockSwitch;->mClockView:Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;

    invoke-virtual {p0, p1, p2}, Ldev/pixelsuite/clock/ClockServices$LegacyTextClock;->setTextSize(IF)V

    return-void
.end method
