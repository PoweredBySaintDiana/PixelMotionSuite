.class public Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;
.super Landroid/view/View;
.source "NavigationBarEdgePanel.java"


# static fields
.field private static final CURRENT_ANGLE:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/FloatPropertyCompat;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/FloatPropertyCompat<",
            "Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;",
            ">;"
        }
    .end annotation
.end field

.field private static final CURRENT_TRANSLATION:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/FloatPropertyCompat;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/FloatPropertyCompat<",
            "Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;",
            ">;"
        }
    .end annotation
.end field

.field private static final CURRENT_VERTICAL_TRANSLATION:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/FloatPropertyCompat;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/FloatPropertyCompat<",
            "Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;",
            ">;"
        }
    .end annotation
.end field

.field private static final RUBBER_BAND_INTERPOLATOR:Landroid/view/animation/Interpolator;

.field private static final RUBBER_BAND_INTERPOLATOR_APPEAR:Landroid/view/animation/Interpolator;


# instance fields
.field private final mAngleAnimation:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;

.field private final mAngleAppearForce:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;

.field private final mAngleDisappearForce:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;

.field private mAngleOffset:F

.field private mArrowColor:I

.field private final mArrowColorAnimator:Landroid/animation/ValueAnimator;

.field private mArrowColorDark:I

.field private mArrowColorLight:I

.field private final mArrowDisappearAnimation:Landroid/animation/ValueAnimator;

.field private final mArrowLength:F

.field private mArrowPaddingEnd:I

.field private final mArrowPath:Landroid/graphics/Path;

.field private mArrowStartColor:I

.field private final mArrowThickness:F

.field private mArrowsPointLeft:Z

.field private final mBaseTranslation:F

.field private mCurrentAngle:F

.field private mCurrentArrowColor:I

.field private mCurrentTranslation:F

.field private final mDensity:F

.field private mDesiredAngle:F

.field private mDesiredTranslation:F

.field private mDesiredVerticalTranslation:F

.field private mDisappearAmount:F

.field private mDragSlopPassed:Z

.field private mIsDark:Z

.field private mIsLeftPanel:Z

.field private mMaxTranslation:F

.field private final mMinDeltaForSwitch:F

.field private final mPaint:Landroid/graphics/Paint;

.field private mPreviousTouchTranslation:F

.field private mProtectionColor:I

.field private mProtectionColorDark:I

.field private mProtectionColorLight:I

.field private final mProtectionPaint:Landroid/graphics/Paint;

.field private final mRegularTranslationSpring:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;

.field private mScreenSize:I

.field private mSetGoneEndListener:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$OnAnimationEndListener;

.field private mShowProtection:Z

.field private mStartX:F

.field private mStartY:F

.field private final mSwipeThreshold:F

.field private mTotalTouchDelta:F

.field private final mTranslationAnimation:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;

.field private mTriggerBack:Z

.field private final mTriggerBackSpring:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;

.field private mVelocityTracker:Landroid/view/VelocityTracker;

.field private mVerticalTranslation:F

.field private final mVerticalTranslationAnimation:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;

.field private mVibrationTime:J

.field private final mVibratorHelper:Ldev/pixelsuite/back/LegacySupport$Haptics;


# direct methods
.method static constructor <clinit>()V
    .registers 3

    .line 103
    new-instance v0, Landroid/view/animation/PathInterpolator;

    const/high16 v1, 0x3f800000    # 1.0f

    const v2, 0x3e4ccccd    # 0.2f

    invoke-direct {v0, v2, v1, v1, v1}, Landroid/view/animation/PathInterpolator;-><init>(FFFF)V

    sput-object v0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->RUBBER_BAND_INTERPOLATOR:Landroid/view/animation/Interpolator;

    .line 114
    new-instance v0, Landroid/view/animation/PathInterpolator;

    const/high16 v2, 0x3e800000    # 0.25f

    invoke-direct {v0, v2, v1, v1, v1}, Landroid/view/animation/PathInterpolator;-><init>(FFFF)V

    sput-object v0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->RUBBER_BAND_INTERPOLATOR_APPEAR:Landroid/view/animation/Interpolator;

    .line 206
    new-instance v0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel$2;

    const-string v1, "currentAngle"

    invoke-direct {v0, v1}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel$2;-><init>(Ljava/lang/String;)V

    sput-object v0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->CURRENT_ANGLE:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/FloatPropertyCompat;

    .line 219
    new-instance v0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel$3;

    const-string v1, "currentTranslation"

    invoke-direct {v0, v1}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel$3;-><init>(Ljava/lang/String;)V

    sput-object v0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->CURRENT_TRANSLATION:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/FloatPropertyCompat;

    .line 232
    new-instance v0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel$4;

    const-string v1, "verticalTranslation"

    invoke-direct {v0, v1}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel$4;-><init>(Ljava/lang/String;)V

    sput-object v0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->CURRENT_VERTICAL_TRANSLATION:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/FloatPropertyCompat;

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .registers 6

    .line 247
    invoke-direct {p0, p1}, Landroid/view/View;-><init>(Landroid/content/Context;)V

    .line 122
    new-instance v0, Landroid/graphics/Paint;

    invoke-direct {v0}, Landroid/graphics/Paint;-><init>()V

    iput-object v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mPaint:Landroid/graphics/Paint;

    .line 139
    new-instance v0, Landroid/graphics/Path;

    invoke-direct {v0}, Landroid/graphics/Path;-><init>()V

    iput-object v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowPath:Landroid/graphics/Path;

    const/4 v0, 0x0

    .line 152
    iput-boolean v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mIsDark:Z

    .line 153
    iput-boolean v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mShowProtection:Z

    .line 195
    new-instance v0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel$1;

    invoke-direct {v0, p0}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel$1;-><init>(Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;)V

    iput-object v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mSetGoneEndListener:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$OnAnimationEndListener;

    .line 249
    const-class v0, Ldev/pixelsuite/back/LegacySupport$Haptics;

    invoke-static {v0}, Ldev/pixelsuite/back/LegacySupport$Dependency;->get(Ljava/lang/Class;)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ldev/pixelsuite/back/LegacySupport$Haptics;

    iput-object v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mVibratorHelper:Ldev/pixelsuite/back/LegacySupport$Haptics;

    .line 251
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object v0

    invoke-virtual {v0}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    move-result-object v0

    iget v0, v0, Landroid/util/DisplayMetrics;->density:F

    iput v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mDensity:F

    const/high16 v0, 0x42000000    # 32.0f

    .line 253
    invoke-direct {p0, v0}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->dp(F)F

    move-result v1

    iput v1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mBaseTranslation:F

    const/high16 v1, 0x41900000    # 18.0f

    .line 254
    invoke-direct {p0, v1}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->dp(F)F

    move-result v1

    iput v1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowLength:F

    const/high16 v1, 0x40200000    # 2.5f

    .line 255
    invoke-direct {p0, v1}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->dp(F)F

    move-result v1

    iput v1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowThickness:F

    .line 256
    invoke-direct {p0, v0}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->dp(F)F

    move-result v0

    iput v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mMinDeltaForSwitch:F

    .line 258
    iget-object v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mPaint:Landroid/graphics/Paint;

    iget v1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowThickness:F

    invoke-virtual {v0, v1}, Landroid/graphics/Paint;->setStrokeWidth(F)V

    .line 259
    iget-object v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mPaint:Landroid/graphics/Paint;

    sget-object v1, Landroid/graphics/Paint$Cap;->ROUND:Landroid/graphics/Paint$Cap;

    invoke-virtual {v0, v1}, Landroid/graphics/Paint;->setStrokeCap(Landroid/graphics/Paint$Cap;)V

    .line 260
    iget-object v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mPaint:Landroid/graphics/Paint;

    const/4 v1, 0x1

    invoke-virtual {v0, v1}, Landroid/graphics/Paint;->setAntiAlias(Z)V

    .line 261
    iget-object v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mPaint:Landroid/graphics/Paint;

    sget-object v1, Landroid/graphics/Paint$Style;->STROKE:Landroid/graphics/Paint$Style;

    invoke-virtual {v0, v1}, Landroid/graphics/Paint;->setStyle(Landroid/graphics/Paint$Style;)V

    .line 262
    iget-object v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mPaint:Landroid/graphics/Paint;

    sget-object v1, Landroid/graphics/Paint$Join;->ROUND:Landroid/graphics/Paint$Join;

    invoke-virtual {v0, v1}, Landroid/graphics/Paint;->setStrokeJoin(Landroid/graphics/Paint$Join;)V

    const/4 v0, 0x2

    new-array v1, v0, [F

    .line 264
    fill-array-data v1, :array_162

    invoke-static {v1}, Landroid/animation/ValueAnimator;->ofFloat([F)Landroid/animation/ValueAnimator;

    move-result-object v1

    iput-object v1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowColorAnimator:Landroid/animation/ValueAnimator;

    .line 265
    iget-object v1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowColorAnimator:Landroid/animation/ValueAnimator;

    const-wide/16 v2, 0x78

    invoke-virtual {v1, v2, v3}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 266
    iget-object v1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowColorAnimator:Landroid/animation/ValueAnimator;

    new-instance v2, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel$5;

    invoke-direct {v2, p0}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel$5;-><init>(Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;)V

    invoke-virtual {v1, v2}, Landroid/animation/ValueAnimator;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    new-array v0, v0, [F

    .line 275
    fill-array-data v0, :array_16a

    invoke-static {v0}, Landroid/animation/ValueAnimator;->ofFloat([F)Landroid/animation/ValueAnimator;

    move-result-object v0

    iput-object v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowDisappearAnimation:Landroid/animation/ValueAnimator;

    .line 276
    iget-object v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowDisappearAnimation:Landroid/animation/ValueAnimator;

    const-wide/16 v1, 0x64

    invoke-virtual {v0, v1, v2}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 277
    iget-object v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowDisappearAnimation:Landroid/animation/ValueAnimator;

    sget-object v1, Ldev/pixelsuite/back/LegacySupport$Interpolators;->FAST_OUT_SLOW_IN:Landroid/view/animation/Interpolator;

    invoke-virtual {v0, v1}, Landroid/animation/ValueAnimator;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    .line 278
    iget-object v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowDisappearAnimation:Landroid/animation/ValueAnimator;

    new-instance v1, Ldev/pixelsuite/back/ported/-$$Lambda$NavigationBarEdgePanel$bOecFcR5bBF6RggHYoy3PBO7S7o;

    invoke-direct {v1, p0}, Ldev/pixelsuite/back/ported/-$$Lambda$NavigationBarEdgePanel$bOecFcR5bBF6RggHYoy3PBO7S7o;-><init>(Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;)V

    invoke-virtual {v0, v1}, Landroid/animation/ValueAnimator;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    .line 283
    new-instance v0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;

    sget-object v1, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->CURRENT_ANGLE:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/FloatPropertyCompat;

    invoke-direct {v0, p0, v1}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;-><init>(Ljava/lang/Object;Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/FloatPropertyCompat;)V

    iput-object v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mAngleAnimation:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;

    .line 285
    new-instance v0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;

    invoke-direct {v0}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;-><init>()V

    const/high16 v1, 0x43fa0000    # 500.0f

    .line 286
    invoke-virtual {v0, v1}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;->setStiffness(F)Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;

    const/high16 v1, 0x3f000000    # 0.5f

    .line 287
    invoke-virtual {v0, v1}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;->setDampingRatio(F)Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;

    iput-object v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mAngleAppearForce:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;

    .line 288
    new-instance v0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;

    invoke-direct {v0}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;-><init>()V

    const v2, 0x44bb8000    # 1500.0f

    .line 289
    invoke-virtual {v0, v2}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;->setStiffness(F)Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;

    .line 290
    invoke-virtual {v0, v1}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;->setDampingRatio(F)Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;

    const/high16 v1, 0x42b40000    # 90.0f

    .line 291
    invoke-virtual {v0, v1}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;->setFinalPosition(F)Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;

    iput-object v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mAngleDisappearForce:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;

    .line 292
    iget-object v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mAngleAnimation:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;

    iget-object v3, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mAngleAppearForce:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;

    invoke-virtual {v0, v3}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;->setSpring(Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;)Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;

    invoke-virtual {v0, v1}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->setMaxValue(F)Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;

    .line 294
    new-instance v0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;

    sget-object v1, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->CURRENT_TRANSLATION:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/FloatPropertyCompat;

    invoke-direct {v0, p0, v1}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;-><init>(Ljava/lang/Object;Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/FloatPropertyCompat;)V

    iput-object v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mTranslationAnimation:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;

    .line 296
    new-instance v0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;

    invoke-direct {v0}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;-><init>()V

    .line 297
    invoke-virtual {v0, v2}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;->setStiffness(F)Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;

    const/high16 v1, 0x3f400000    # 0.75f

    .line 298
    invoke-virtual {v0, v1}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;->setDampingRatio(F)Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;

    iput-object v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mRegularTranslationSpring:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;

    .line 299
    new-instance v0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;

    invoke-direct {v0}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;-><init>()V

    const/high16 v3, 0x43e10000    # 450.0f

    .line 300
    invoke-virtual {v0, v3}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;->setStiffness(F)Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;

    .line 301
    invoke-virtual {v0, v1}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;->setDampingRatio(F)Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;

    iput-object v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mTriggerBackSpring:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;

    .line 302
    iget-object v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mTranslationAnimation:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;

    iget-object v3, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mRegularTranslationSpring:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;

    invoke-virtual {v0, v3}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;->setSpring(Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;)Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;

    .line 303
    new-instance v0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;

    sget-object v3, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->CURRENT_VERTICAL_TRANSLATION:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/FloatPropertyCompat;

    invoke-direct {v0, p0, v3}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;-><init>(Ljava/lang/Object;Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/FloatPropertyCompat;)V

    iput-object v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mVerticalTranslationAnimation:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;

    .line 305
    iget-object v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mVerticalTranslationAnimation:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;

    new-instance v3, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;

    invoke-direct {v3}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;-><init>()V

    .line 307
    invoke-virtual {v3, v2}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;->setStiffness(F)Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;

    .line 308
    invoke-virtual {v3, v1}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;->setDampingRatio(F)Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;

    .line 305
    invoke-virtual {v0, v3}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;->setSpring(Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;)Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;

    .line 310
    new-instance v0, Landroid/graphics/Paint;

    iget-object v1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mPaint:Landroid/graphics/Paint;

    invoke-direct {v0, v1}, Landroid/graphics/Paint;-><init>(Landroid/graphics/Paint;)V

    iput-object v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mProtectionPaint:Landroid/graphics/Paint;

    .line 311
    iget-object v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mProtectionPaint:Landroid/graphics/Paint;

    iget v1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowThickness:F

    const/high16 v2, 0x40000000    # 2.0f

    add-float/2addr v1, v2

    invoke-virtual {v0, v1}, Landroid/graphics/Paint;->setStrokeWidth(F)V

    .line 312
    invoke-direct {p0}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->loadDimens()V

    .line 314
    invoke-direct {p0, p1}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->loadColors(Landroid/content/Context;)V

    .line 315
    invoke-direct {p0}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->updateArrowDirection()V

    .line 317
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object p1

    sget v0, Ldev/pixelsuite/back/LegacySupport$Dimens;->navigation_edge_action_drag_threshold:I

    .line 318
    invoke-virtual {p1, v0}, Landroid/content/res/Resources;->getDimension(I)F

    move-result p1

    iput p1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mSwipeThreshold:F

    const/16 p1, 0x8

    .line 319
    invoke-virtual {p0, p1}, Landroid/view/View;->setVisibility(I)V

    return-void

    nop

    :array_162
    .array-data 4
        0x0
        0x3f800000    # 1.0f
    .end array-data

    :array_16a
    .array-data 4
        0x0
        0x3f800000    # 1.0f
    .end array-data
.end method

.method static synthetic access$000(Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;F)V
    .registers 2

    .line 49
    invoke-direct {p0, p1}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->setCurrentAngle(F)V

    return-void
.end method

.method static synthetic access$100(Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;)F
    .registers 1

    .line 49
    invoke-direct {p0}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->getCurrentAngle()F

    move-result p0

    return p0
.end method

.method static synthetic access$200(Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;F)V
    .registers 2

    .line 49
    invoke-direct {p0, p1}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->setCurrentTranslation(F)V

    return-void
.end method

.method static synthetic access$300(Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;)F
    .registers 1

    .line 49
    invoke-direct {p0}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->getCurrentTranslation()F

    move-result p0

    return p0
.end method

.method static synthetic access$400(Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;F)V
    .registers 2

    .line 49
    invoke-direct {p0, p1}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->setVerticalTranslation(F)V

    return-void
.end method

.method static synthetic access$500(Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;)F
    .registers 1

    .line 49
    invoke-direct {p0}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->getVerticalTranslation()F

    move-result p0

    return p0
.end method

.method static synthetic access$600(Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;)I
    .registers 1

    .line 49
    iget p0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowStartColor:I

    return p0
.end method

.method static synthetic access$700(Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;)I
    .registers 1

    .line 49
    iget p0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowColor:I

    return p0
.end method

.method static synthetic access$800(Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;I)V
    .registers 2

    .line 49
    invoke-direct {p0, p1}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->setCurrentArrowColor(I)V

    return-void
.end method

.method private calculatePath(FF)Landroid/graphics/Path;
    .registers 6

    .line 512
    iget-boolean v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowsPointLeft:Z

    if-nez v0, :cond_5

    neg-float p1, p1

    :cond_5
    const/high16 v0, 0x3f800000    # 1.0f

    const/high16 v1, 0x3f400000    # 0.75f

    .line 515
    iget v2, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mDisappearAmount:F

    invoke-static {v0, v1, v2}, Ldev/pixelsuite/back/LegacySupport$Maths;->lerp(FFF)F

    move-result v0

    mul-float/2addr p1, v0

    mul-float/2addr p2, v0

    .line 518
    iget-object v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowPath:Landroid/graphics/Path;

    invoke-virtual {v0}, Landroid/graphics/Path;->reset()V

    .line 519
    iget-object v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowPath:Landroid/graphics/Path;

    invoke-virtual {v0, p1, p2}, Landroid/graphics/Path;->moveTo(FF)V

    .line 520
    iget-object v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowPath:Landroid/graphics/Path;

    const/4 v1, 0x0

    invoke-virtual {v0, v1, v1}, Landroid/graphics/Path;->lineTo(FF)V

    .line 521
    iget-object v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowPath:Landroid/graphics/Path;

    neg-float p2, p2

    invoke-virtual {v0, p1, p2}, Landroid/graphics/Path;->lineTo(FF)V

    .line 522
    iget-object p0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowPath:Landroid/graphics/Path;

    return-object p0
.end method

.method private dp(F)F
    .registers 2

    .line 752
    iget p0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mDensity:F

    mul-float/2addr p0, p1

    return p0
.end method

.method private getCurrentAngle()F
    .registers 1

    .line 526
    iget p0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mCurrentAngle:F

    return p0
.end method

.method private getCurrentTranslation()F
    .registers 1

    .line 530
    iget p0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mCurrentTranslation:F

    return p0
.end method

.method private getStaticArrowWidth()F
    .registers 2

    const/high16 v0, 0x42600000    # 56.0f

    .line 500
    invoke-direct {p0, v0}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->polarToCartX(F)F

    move-result v0

    iget p0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowLength:F

    mul-float/2addr v0, p0

    return v0
.end method

.method private getVerticalTranslation()F
    .registers 1

    .line 703
    iget p0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mVerticalTranslation:F

    return p0
.end method

.method private handleMoveEvent(Landroid/view/MotionEvent;)V
    .registers 13

    .line 599
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getX()F

    move-result v0

    .line 600
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getY()F

    move-result p1

    .line 601
    iget v1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mStartX:F

    sub-float v1, v0, v1

    invoke-static {v1}, Ldev/pixelsuite/back/LegacySupport$Maths;->abs(F)F

    move-result v1

    .line 602
    iget v2, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mStartY:F

    sub-float/2addr p1, v2

    .line 603
    iget v2, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mPreviousTouchTranslation:F

    sub-float v2, v1, v2

    .line 604
    invoke-static {v2}, Ljava/lang/Math;->abs(F)F

    move-result v3

    const/4 v4, 0x0

    cmpl-float v3, v3, v4

    if-lez v3, :cond_36

    .line 605
    invoke-static {v2}, Ljava/lang/Math;->signum(F)F

    move-result v3

    iget v5, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mTotalTouchDelta:F

    invoke-static {v5}, Ljava/lang/Math;->signum(F)F

    move-result v5

    cmpl-float v3, v3, v5

    if-nez v3, :cond_34

    .line 606
    iget v3, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mTotalTouchDelta:F

    add-float/2addr v3, v2

    iput v3, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mTotalTouchDelta:F

    goto :goto_36

    .line 608
    :cond_34
    iput v2, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mTotalTouchDelta:F

    .line 611
    :cond_36
    :goto_36
    iput v1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mPreviousTouchTranslation:F

    .line 614
    iget-boolean v2, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mDragSlopPassed:Z

    const/high16 v3, 0x3f800000    # 1.0f

    const/4 v5, 0x1

    if-nez v2, :cond_5b

    iget v2, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mSwipeThreshold:F

    cmpl-float v2, v1, v2

    if-lez v2, :cond_5b

    .line 615
    iput-boolean v5, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mDragSlopPassed:Z

    .line 616
    iget-object v2, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mVibratorHelper:Ldev/pixelsuite/back/LegacySupport$Haptics;

    const/4 v6, 0x2

    invoke-virtual {v2, v6}, Ldev/pixelsuite/back/LegacySupport$Haptics;->vibrate(I)V

    .line 617
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    move-result-wide v6

    iput-wide v6, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mVibrationTime:J

    .line 620
    iput v4, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mDisappearAmount:F

    .line 621
    invoke-virtual {p0, v3}, Landroid/view/View;->setAlpha(F)V

    .line 623
    invoke-direct {p0, v5, v5}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->setTriggerBack(ZZ)V

    .line 627
    :cond_5b
    iget v2, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mBaseTranslation:F

    cmpl-float v6, v1, v2

    const/high16 v7, 0x40800000    # 4.0f

    if-lez v6, :cond_7c

    sub-float/2addr v1, v2

    .line 629
    iget v6, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mScreenSize:I

    int-to-float v6, v6

    sub-float/2addr v6, v2

    div-float/2addr v1, v6

    invoke-static {v1}, Ldev/pixelsuite/back/LegacySupport$Maths;->saturate(F)F

    move-result v1

    .line 630
    sget-object v2, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->RUBBER_BAND_INTERPOLATOR:Landroid/view/animation/Interpolator;

    invoke-interface {v2, v1}, Landroid/view/animation/Interpolator;->getInterpolation(F)F

    move-result v1

    iget v2, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mMaxTranslation:F

    iget v6, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mBaseTranslation:F

    sub-float/2addr v2, v6

    mul-float/2addr v1, v2

    add-float/2addr v6, v1

    move v2, v6

    goto :goto_8f

    :cond_7c
    sub-float v1, v2, v1

    div-float/2addr v1, v2

    .line 635
    invoke-static {v1}, Ldev/pixelsuite/back/LegacySupport$Maths;->saturate(F)F

    move-result v1

    .line 636
    sget-object v2, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->RUBBER_BAND_INTERPOLATOR_APPEAR:Landroid/view/animation/Interpolator;

    invoke-interface {v2, v1}, Landroid/view/animation/Interpolator;->getInterpolation(F)F

    move-result v1

    iget v2, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mBaseTranslation:F

    div-float v6, v2, v7

    mul-float/2addr v1, v6

    sub-float/2addr v2, v1

    .line 641
    :goto_8f
    iget-boolean v1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mTriggerBack:Z

    .line 644
    iget v6, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mTotalTouchDelta:F

    invoke-static {v6}, Ljava/lang/Math;->abs(F)F

    move-result v6

    iget v8, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mMinDeltaForSwitch:F

    cmpl-float v6, v6, v8

    const/4 v8, 0x0

    if-lez v6, :cond_a7

    .line 645
    iget v1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mTotalTouchDelta:F

    cmpl-float v1, v1, v4

    if-lez v1, :cond_a6

    move v1, v5

    goto :goto_a7

    :cond_a6
    move v1, v8

    .line 649
    :cond_a7
    :goto_a7
    iget-object v6, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mVelocityTracker:Landroid/view/VelocityTracker;

    const/16 v9, 0x3e8

    invoke-virtual {v6, v9}, Landroid/view/VelocityTracker;->computeCurrentVelocity(I)V

    .line 650
    iget-object v6, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mVelocityTracker:Landroid/view/VelocityTracker;

    invoke-virtual {v6}, Landroid/view/VelocityTracker;->getXVelocity()F

    move-result v6

    .line 651
    iget-object v9, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mVelocityTracker:Landroid/view/VelocityTracker;

    invoke-virtual {v9}, Landroid/view/VelocityTracker;->getYVelocity()F

    move-result v9

    .line 652
    invoke-static {v6, v9}, Ldev/pixelsuite/back/LegacySupport$Maths;->mag(FF)F

    move-result v9

    const/high16 v10, 0x447a0000    # 1000.0f

    div-float/2addr v9, v10

    mul-float/2addr v9, v7

    .line 653
    invoke-static {v9, v7}, Ljava/lang/Math;->min(FF)F

    move-result v7

    .line 654
    invoke-static {v6}, Ljava/lang/Math;->signum(F)F

    move-result v6

    mul-float/2addr v7, v6

    iput v7, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mAngleOffset:F

    .line 655
    iget-boolean v6, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mIsLeftPanel:Z

    if-eqz v6, :cond_d5

    iget-boolean v6, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowsPointLeft:Z

    if-nez v6, :cond_dd

    :cond_d5
    iget-boolean v6, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mIsLeftPanel:Z

    if-nez v6, :cond_e4

    iget-boolean v6, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowsPointLeft:Z

    if-nez v6, :cond_e4

    .line 656
    :cond_dd
    iget v6, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mAngleOffset:F

    const/high16 v7, -0x40800000    # -1.0f

    mul-float/2addr v6, v7

    iput v6, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mAngleOffset:F

    .line 660
    :cond_e4
    invoke-static {p1}, Ljava/lang/Math;->abs(F)F

    move-result v6

    iget v7, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mStartX:F

    sub-float/2addr v0, v7

    invoke-static {v0}, Ljava/lang/Math;->abs(F)F

    move-result v0

    const/high16 v7, 0x40000000    # 2.0f

    mul-float/2addr v0, v7

    cmpl-float v0, v6, v0

    if-lez v0, :cond_f7

    move v1, v8

    .line 663
    :cond_f7
    invoke-direct {p0, v1, v5}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->setTriggerBack(ZZ)V

    .line 665
    iget-boolean v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mTriggerBack:Z

    if-nez v0, :cond_100

    move v0, v4

    goto :goto_118

    .line 667
    :cond_100
    iget-boolean v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mIsLeftPanel:Z

    if-eqz v0, :cond_108

    iget-boolean v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowsPointLeft:Z

    if-nez v0, :cond_110

    :cond_108
    iget-boolean v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mIsLeftPanel:Z

    if-nez v0, :cond_117

    iget-boolean v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowsPointLeft:Z

    if-nez v0, :cond_117

    .line 671
    :cond_110
    invoke-direct {p0}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->getStaticArrowWidth()F

    move-result v0

    sub-float v0, v2, v0

    goto :goto_118

    :cond_117
    move v0, v2

    .line 673
    :goto_118
    invoke-direct {p0, v0, v5}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->setDesiredTranslation(FZ)V

    .line 674
    invoke-direct {p0, v5}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->updateAngle(Z)V

    .line 676
    invoke-virtual {p0}, Landroid/view/View;->getHeight()I

    move-result v0

    int-to-float v0, v0

    div-float/2addr v0, v7

    iget v1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowLength:F

    sub-float/2addr v0, v1

    .line 678
    invoke-static {p1}, Ljava/lang/Math;->abs(F)F

    move-result v1

    const/high16 v2, 0x41700000    # 15.0f

    mul-float/2addr v2, v0

    div-float/2addr v1, v2

    .line 677
    invoke-static {v1, v4, v3}, Ldev/pixelsuite/back/LegacySupport$Maths;->constrain(FFF)F

    move-result v1

    .line 680
    sget-object v2, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->RUBBER_BAND_INTERPOLATOR:Landroid/view/animation/Interpolator;

    invoke-interface {v2, v1}, Landroid/view/animation/Interpolator;->getInterpolation(F)F

    move-result v1

    mul-float/2addr v1, v0

    .line 681
    invoke-static {p1}, Ljava/lang/Math;->signum(F)F

    move-result p1

    mul-float/2addr v1, p1

    .line 682
    invoke-direct {p0, v1, v5}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->setDesiredVerticalTransition(FZ)V

    return-void
.end method

.method private loadColors(Landroid/content/Context;)V
    .registers 5

    .line 468
    sget v0, Ldev/pixelsuite/back/LegacySupport$Attrs;->darkIconTheme:I

    invoke-static {p1, v0}, Ldev/pixelsuite/back/LegacySupport$Theme;->getThemeAttr(Landroid/content/Context;I)I

    move-result v0

    .line 469
    sget v1, Ldev/pixelsuite/back/LegacySupport$Attrs;->lightIconTheme:I

    invoke-static {p1, v1}, Ldev/pixelsuite/back/LegacySupport$Theme;->getThemeAttr(Landroid/content/Context;I)I

    move-result v1

    .line 470
    new-instance v2, Landroid/view/ContextThemeWrapper;

    invoke-direct {v2, p1, v1}, Landroid/view/ContextThemeWrapper;-><init>(Landroid/content/Context;I)V

    .line 471
    new-instance v1, Landroid/view/ContextThemeWrapper;

    invoke-direct {v1, p1, v0}, Landroid/view/ContextThemeWrapper;-><init>(Landroid/content/Context;I)V

    .line 472
    sget p1, Ldev/pixelsuite/back/LegacySupport$Attrs;->singleToneColor:I

    invoke-static {v2, p1}, Ldev/pixelsuite/back/LegacySupport$Theme;->getColorAttrDefaultColor(Landroid/content/Context;I)I

    move-result p1

    iput p1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowColorLight:I

    .line 473
    sget p1, Ldev/pixelsuite/back/LegacySupport$Attrs;->singleToneColor:I

    invoke-static {v1, p1}, Ldev/pixelsuite/back/LegacySupport$Theme;->getColorAttrDefaultColor(Landroid/content/Context;I)I

    move-result p1

    iput p1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowColorDark:I

    .line 474
    iget p1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowColorLight:I

    iput p1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mProtectionColorDark:I

    .line 475
    iget p1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowColorDark:I

    iput p1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mProtectionColorLight:I

    const/4 p1, 0x0

    .line 476
    invoke-direct {p0, p1}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->updateIsDark(Z)V

    return-void
.end method

.method private loadDimens()V
    .registers 3

    .line 455
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    move-result-object v0

    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object v0

    sget v1, Ldev/pixelsuite/back/LegacySupport$Dimens;->navigation_edge_panel_padding:I

    invoke-virtual {v0, v1}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    move-result v0

    iput v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowPaddingEnd:I

    .line 457
    invoke-virtual {p0}, Landroid/view/View;->getResources()Landroid/content/res/Resources;

    move-result-object v0

    invoke-virtual {v0}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    move-result-object v0

    .line 458
    iget v1, v0, Landroid/util/DisplayMetrics;->widthPixels:I

    iget v0, v0, Landroid/util/DisplayMetrics;->heightPixels:I

    invoke-static {v1, v0}, Ljava/lang/Math;->min(II)I

    move-result v0

    iput v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mScreenSize:I

    return-void
.end method

.method private polarToCartX(F)F
    .registers 2

    float-to-double p0, p1

    .line 504
    invoke-static {p0, p1}, Ljava/lang/Math;->toRadians(D)D

    move-result-wide p0

    invoke-static {p0, p1}, Ljava/lang/Math;->cos(D)D

    move-result-wide p0

    double-to-float p0, p0

    return p0
.end method

.method private polarToCartY(F)F
    .registers 2

    float-to-double p0, p1

    .line 508
    invoke-static {p0, p1}, Ljava/lang/Math;->toRadians(D)D

    move-result-wide p0

    invoke-static {p0, p1}, Ljava/lang/Math;->sin(D)D

    move-result-wide p0

    double-to-float p0, p0

    return p0
.end method

.method private resetOnDown()V
    .registers 5

    .line 580
    invoke-virtual {p0}, Landroid/view/View;->animate()Landroid/view/ViewPropertyAnimator;

    move-result-object v0

    invoke-virtual {v0}, Landroid/view/ViewPropertyAnimator;->cancel()V

    .line 581
    iget-object v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mAngleAnimation:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;

    invoke-virtual {v0}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;->cancel()V

    .line 582
    iget-object v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mTranslationAnimation:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;

    invoke-virtual {v0}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;->cancel()V

    .line 583
    iget-object v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mVerticalTranslationAnimation:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;

    invoke-virtual {v0}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;->cancel()V

    .line 584
    iget-object v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowDisappearAnimation:Landroid/animation/ValueAnimator;

    invoke-virtual {v0}, Landroid/animation/ValueAnimator;->cancel()V

    const/4 v0, 0x0

    .line 585
    iput v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mAngleOffset:F

    .line 586
    iget-object v1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mTranslationAnimation:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;

    iget-object v2, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mRegularTranslationSpring:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;

    invoke-virtual {v1, v2}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;->setSpring(Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;)Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;

    const/4 v1, 0x0

    .line 588
    invoke-direct {p0, v1, v1}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->setTriggerBack(ZZ)V

    .line 589
    invoke-direct {p0, v0, v1}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->setDesiredTranslation(FZ)V

    .line 590
    invoke-direct {p0, v0}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->setCurrentTranslation(F)V

    .line 591
    invoke-direct {p0, v1}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->updateAngle(Z)V

    .line 592
    iput v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mPreviousTouchTranslation:F

    .line 593
    iput v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mTotalTouchDelta:F

    const-wide/16 v2, 0x0

    .line 594
    iput-wide v2, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mVibrationTime:J

    .line 595
    invoke-direct {p0, v0, v1}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->setDesiredVerticalTransition(FZ)V

    return-void
.end method

.method private setCurrentAngle(F)V
    .registers 2

    .line 747
    iput p1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mCurrentAngle:F

    .line 748
    invoke-virtual {p0}, Landroid/view/View;->invalidate()V

    return-void
.end method

.method private setCurrentArrowColor(I)V
    .registers 3

    .line 494
    iput p1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mCurrentArrowColor:I

    .line 495
    iget-object v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mPaint:Landroid/graphics/Paint;

    invoke-virtual {v0, p1}, Landroid/graphics/Paint;->setColor(I)V

    .line 496
    invoke-virtual {p0}, Landroid/view/View;->invalidate()V

    return-void
.end method

.method private setCurrentTranslation(F)V
    .registers 2

    .line 718
    iput p1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mCurrentTranslation:F

    .line 719
    invoke-virtual {p0}, Landroid/view/View;->invalidate()V

    return-void
.end method

.method private setDesiredTranslation(FZ)V
    .registers 4

    .line 707
    iget v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mDesiredTranslation:F

    cmpl-float v0, v0, p1

    if-eqz v0, :cond_13

    .line 708
    iput p1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mDesiredTranslation:F

    if-nez p2, :cond_e

    .line 710
    invoke-direct {p0, p1}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->setCurrentTranslation(F)V

    goto :goto_13

    .line 712
    :cond_e
    iget-object p0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mTranslationAnimation:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;

    invoke-virtual {p0, p1}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;->animateToFinalPosition(F)V

    :cond_13
    :goto_13
    return-void
.end method

.method private setDesiredVerticalTransition(FZ)V
    .registers 4

    .line 686
    iget v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mDesiredVerticalTranslation:F

    cmpl-float v0, v0, p1

    if-eqz v0, :cond_16

    .line 687
    iput p1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mDesiredVerticalTranslation:F

    if-nez p2, :cond_e

    .line 689
    invoke-direct {p0, p1}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->setVerticalTranslation(F)V

    goto :goto_13

    .line 691
    :cond_e
    iget-object p2, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mVerticalTranslationAnimation:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;

    invoke-virtual {p2, p1}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;->animateToFinalPosition(F)V

    .line 693
    :goto_13
    invoke-virtual {p0}, Landroid/view/View;->invalidate()V

    :cond_16
    return-void
.end method

.method private setTriggerBack(ZZ)V
    .registers 4

    .line 723
    iget-boolean v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mTriggerBack:Z

    if-eq v0, p1, :cond_13

    .line 724
    iput-boolean p1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mTriggerBack:Z

    .line 725
    iget-object p1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mAngleAnimation:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;

    invoke-virtual {p1}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;->cancel()V

    .line 726
    invoke-direct {p0, p2}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->updateAngle(Z)V

    .line 729
    iget-object p0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mTranslationAnimation:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;

    invoke-virtual {p0}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;->cancel()V

    :cond_13
    return-void
.end method

.method private setVerticalTranslation(F)V
    .registers 2

    .line 698
    iput p1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mVerticalTranslation:F

    .line 699
    invoke-virtual {p0}, Landroid/view/View;->invalidate()V

    return-void
.end method

.method private triggerBack()V
    .registers 8

    .line 534
    iget-object v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mVelocityTracker:Landroid/view/VelocityTracker;

    const/16 v1, 0x3e8

    invoke-virtual {v0, v1}, Landroid/view/VelocityTracker;->computeCurrentVelocity(I)V

    .line 536
    iget-object v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mVelocityTracker:Landroid/view/VelocityTracker;

    invoke-virtual {v0}, Landroid/view/VelocityTracker;->getXVelocity()F

    move-result v0

    invoke-static {v0}, Ljava/lang/Math;->abs(F)F

    move-result v0

    const/high16 v1, 0x43fa0000    # 500.0f

    cmpg-float v0, v0, v1

    const/4 v1, 0x1

    const/4 v2, 0x0

    if-gez v0, :cond_1b

    move v0, v1

    goto :goto_1c

    :cond_1b
    move v0, v2

    :goto_1c
    if-nez v0, :cond_2b

    .line 538
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    move-result-wide v3

    iget-wide v5, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mVibrationTime:J

    sub-long/2addr v3, v5

    const-wide/16 v5, 0x190

    cmp-long v0, v3, v5

    if-ltz v0, :cond_30

    .line 539
    :cond_2b
    iget-object v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mVibratorHelper:Ldev/pixelsuite/back/LegacySupport$Haptics;

    invoke-virtual {v0, v2}, Ldev/pixelsuite/back/LegacySupport$Haptics;->vibrate(I)V

    .line 543
    :cond_30
    iget v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mAngleOffset:F

    const/high16 v2, -0x3f800000    # -4.0f

    cmpl-float v2, v0, v2

    if-lez v2, :cond_46

    const/high16 v2, -0x3f000000    # -8.0f

    const/high16 v3, 0x41000000    # 8.0f

    sub-float/2addr v0, v3

    .line 544
    invoke-static {v2, v0}, Ljava/lang/Math;->max(FF)F

    move-result v0

    iput v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mAngleOffset:F

    .line 545
    invoke-direct {p0, v1}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->updateAngle(Z)V

    .line 549
    :cond_46
    new-instance v0, Ldev/pixelsuite/back/ported/-$$Lambda$NavigationBarEdgePanel$qL_Cvd7_6Xne4NYpi_Ofi326YV0;

    invoke-direct {v0, p0}, Ldev/pixelsuite/back/ported/-$$Lambda$NavigationBarEdgePanel$qL_Cvd7_6Xne4NYpi_Ofi326YV0;-><init>(Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;)V

    .line 561
    iget-object v1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mTranslationAnimation:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;

    invoke-virtual {v1}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->isRunning()Z

    move-result v1

    if-eqz v1, :cond_5e

    .line 562
    iget-object v1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mTranslationAnimation:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;

    new-instance v2, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel$6;

    invoke-direct {v2, p0, v0}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel$6;-><init>(Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;Ljava/lang/Runnable;)V

    invoke-virtual {v1, v2}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->addEndListener(Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$OnAnimationEndListener;)Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;

    goto :goto_61

    .line 574
    :cond_5e
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    :goto_61
    return-void
.end method

.method private updateAngle(Z)V
    .registers 4

    .line 734
    iget-boolean v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mTriggerBack:Z

    if-eqz v0, :cond_a

    const/high16 v0, 0x42600000    # 56.0f

    iget v1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mAngleOffset:F

    add-float/2addr v1, v0

    goto :goto_c

    :cond_a
    const/high16 v1, 0x42b40000    # 90.0f

    .line 735
    :goto_c
    iget v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mDesiredAngle:F

    cmpl-float v0, v1, v0

    if-eqz v0, :cond_2d

    if-nez p1, :cond_18

    .line 737
    invoke-direct {p0, v1}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->setCurrentAngle(F)V

    goto :goto_2b

    .line 739
    :cond_18
    iget-object p1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mAngleAnimation:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;

    iget-boolean v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mTriggerBack:Z

    if-eqz v0, :cond_21

    iget-object v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mAngleAppearForce:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;

    goto :goto_23

    :cond_21
    iget-object v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mAngleDisappearForce:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;

    :goto_23
    invoke-virtual {p1, v0}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;->setSpring(Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;)Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;

    .line 740
    iget-object p1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mAngleAnimation:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;

    invoke-virtual {p1, v1}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;->animateToFinalPosition(F)V

    .line 742
    :goto_2b
    iput v1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mDesiredAngle:F

    :cond_2d
    return-void
.end method

.method private updateArrowDirection()V
    .registers 2

    .line 463
    invoke-virtual {p0}, Landroid/view/View;->getLayoutDirection()I

    move-result v0

    if-nez v0, :cond_8

    const/4 v0, 0x1

    goto :goto_9

    :cond_8
    const/4 v0, 0x0

    :goto_9
    iput-boolean v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowsPointLeft:Z

    .line 464
    invoke-virtual {p0}, Landroid/view/View;->invalidate()V

    return-void
.end method

.method private updateIsDark(Z)V
    .registers 4

    .line 481
    iget-boolean v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mIsDark:Z

    if-eqz v0, :cond_7

    iget v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mProtectionColorDark:I

    goto :goto_9

    :cond_7
    iget v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mProtectionColorLight:I

    :goto_9
    iput v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mProtectionColor:I

    .line 482
    iget-object v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mProtectionPaint:Landroid/graphics/Paint;

    iget v1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mProtectionColor:I

    invoke-virtual {v0, v1}, Landroid/graphics/Paint;->setColor(I)V

    .line 483
    iget-boolean v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mIsDark:Z

    if-eqz v0, :cond_19

    iget v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowColorDark:I

    goto :goto_1b

    :cond_19
    iget v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowColorLight:I

    :goto_1b
    iput v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowColor:I

    .line 484
    iget-object v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowColorAnimator:Landroid/animation/ValueAnimator;

    invoke-virtual {v0}, Landroid/animation/ValueAnimator;->cancel()V

    if-nez p1, :cond_2a

    .line 486
    iget p1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowColor:I

    invoke-direct {p0, p1}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->setCurrentArrowColor(I)V

    goto :goto_33

    .line 488
    :cond_2a
    iget p1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mCurrentArrowColor:I

    iput p1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowStartColor:I

    .line 489
    iget-object p0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowColorAnimator:Landroid/animation/ValueAnimator;

    invoke-virtual {p0}, Landroid/animation/ValueAnimator;->start()V

    :goto_33
    return-void
.end method


# virtual methods
.method public adjustRectToBoundingBox(Landroid/graphics/Rect;)V
    .registers 8

    .line 351
    iget v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mDesiredTranslation:F

    .line 352
    iget-boolean v1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mTriggerBack:Z

    if-nez v1, :cond_1d

    .line 355
    iget v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mBaseTranslation:F

    .line 356
    iget-boolean v1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mIsLeftPanel:Z

    if-eqz v1, :cond_10

    iget-boolean v1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowsPointLeft:Z

    if-nez v1, :cond_18

    :cond_10
    iget-boolean v1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mIsLeftPanel:Z

    if-nez v1, :cond_1d

    iget-boolean v1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowsPointLeft:Z

    if-nez v1, :cond_1d

    .line 360
    :cond_18
    invoke-direct {p0}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->getStaticArrowWidth()F

    move-result v1

    sub-float/2addr v0, v1

    .line 363
    :cond_1d
    iget v1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowThickness:F

    const/high16 v2, 0x40000000    # 2.0f

    div-float/2addr v1, v2

    sub-float/2addr v0, v1

    .line 364
    iget-boolean v1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mIsLeftPanel:Z

    if-eqz v1, :cond_28

    goto :goto_2f

    :cond_28
    invoke-virtual {p1}, Landroid/graphics/Rect;->width()I

    move-result v1

    int-to-float v1, v1

    sub-float v0, v1, v0

    .line 367
    :goto_2f
    invoke-direct {p0}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->getStaticArrowWidth()F

    move-result v1

    const/high16 v3, 0x42600000    # 56.0f

    .line 368
    invoke-direct {p0, v3}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->polarToCartY(F)F

    move-result v3

    iget v4, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowLength:F

    mul-float/2addr v3, v4

    mul-float/2addr v3, v2

    .line 369
    iget-boolean v4, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowsPointLeft:Z

    if-nez v4, :cond_42

    sub-float/2addr v0, v1

    .line 373
    :cond_42
    invoke-virtual {p0}, Landroid/view/View;->getHeight()I

    move-result v4

    int-to-float v4, v4

    const/high16 v5, 0x3f000000    # 0.5f

    mul-float/2addr v4, v5

    iget p0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mDesiredVerticalTranslation:F

    add-float/2addr v4, p0

    div-float p0, v3, v2

    sub-float/2addr v4, p0

    float-to-int p0, v0

    float-to-int v0, v4

    .line 374
    invoke-virtual {p1, p0, v0}, Landroid/graphics/Rect;->offset(II)V

    .line 375
    iget p0, p1, Landroid/graphics/Rect;->left:I

    iget v0, p1, Landroid/graphics/Rect;->top:I

    int-to-float v2, p0

    add-float/2addr v2, v1

    float-to-int v1, v2

    int-to-float v2, v0

    add-float/2addr v2, v3

    float-to-int v2, v2

    invoke-virtual {p1, p0, v0, v1, v2}, Landroid/graphics/Rect;->set(IIII)V

    return-void
.end method

.method public handleTouch(Landroid/view/MotionEvent;)V
    .registers 4

    .line 384
    iget-object v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mVelocityTracker:Landroid/view/VelocityTracker;

    if-nez v0, :cond_a

    .line 385
    invoke-static {}, Landroid/view/VelocityTracker;->obtain()Landroid/view/VelocityTracker;

    move-result-object v0

    iput-object v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mVelocityTracker:Landroid/view/VelocityTracker;

    .line 387
    :cond_a
    iget-object v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mVelocityTracker:Landroid/view/VelocityTracker;

    invoke-virtual {v0, p1}, Landroid/view/VelocityTracker;->addMovement(Landroid/view/MotionEvent;)V

    .line 388
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionMasked()I

    move-result v0

    if-eqz v0, :cond_49

    const/4 v1, 0x1

    if-eq v0, v1, :cond_23

    const/4 v1, 0x2

    if-eq v0, v1, :cond_1f

    const/4 p1, 0x3

    if-eq v0, p1, :cond_23

    goto :goto_5e

    .line 398
    :cond_1f
    invoke-direct {p0, p1}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->handleMoveEvent(Landroid/view/MotionEvent;)V

    goto :goto_5e

    .line 404
    :cond_23
    iget-boolean p1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mTriggerBack:Z

    if-eqz p1, :cond_2b

    .line 405
    invoke-direct {p0}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->triggerBack()V

    goto :goto_40

    .line 407
    :cond_2b
    iget-object p1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mTranslationAnimation:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;

    invoke-virtual {p1}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->isRunning()Z

    move-result p1

    if-eqz p1, :cond_3b

    .line 408
    iget-object p1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mTranslationAnimation:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;

    iget-object v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mSetGoneEndListener:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$OnAnimationEndListener;

    invoke-virtual {p1, v0}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->addEndListener(Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$OnAnimationEndListener;)Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;

    goto :goto_40

    :cond_3b
    const/16 p1, 0x8

    .line 410
    invoke-virtual {p0, p1}, Landroid/view/View;->setVisibility(I)V

    .line 413
    :goto_40
    iget-object p1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mVelocityTracker:Landroid/view/VelocityTracker;

    invoke-virtual {p1}, Landroid/view/VelocityTracker;->recycle()V

    const/4 p1, 0x0

    .line 414
    iput-object p1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mVelocityTracker:Landroid/view/VelocityTracker;

    goto :goto_5e

    :cond_49
    const/4 v0, 0x0

    .line 390
    iput-boolean v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mDragSlopPassed:Z

    .line 391
    invoke-direct {p0}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->resetOnDown()V

    .line 392
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getX()F

    move-result v1

    iput v1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mStartX:F

    .line 393
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getY()F

    move-result p1

    iput p1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mStartY:F

    .line 394
    invoke-virtual {p0, v0}, Landroid/view/View;->setVisibility(I)V

    :goto_5e
    return-void
.end method

.method public hasOverlappingRendering()Z
    .registers 1

    const/4 p0, 0x0

    return p0
.end method

.method public synthetic lambda$new$0$NavigationBarEdgePanel(Landroid/animation/ValueAnimator;)V
    .registers 2

    .line 279
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    move-result-object p1

    check-cast p1, Ljava/lang/Float;

    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    move-result p1

    iput p1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mDisappearAmount:F

    .line 280
    invoke-virtual {p0}, Landroid/view/View;->invalidate()V

    return-void
.end method

.method public synthetic lambda$triggerBack$1$NavigationBarEdgePanel()V
    .registers 2

    const/16 v0, 0x8

    .line 558
    invoke-virtual {p0, v0}, Landroid/view/View;->setVisibility(I)V

    return-void
.end method

.method public synthetic lambda$triggerBack$2$NavigationBarEdgePanel()V
    .registers 5

    .line 551
    iget v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mAngleOffset:F

    const/high16 v1, 0x41000000    # 8.0f

    add-float/2addr v0, v1

    const/4 v1, 0x0

    invoke-static {v1, v0}, Ljava/lang/Math;->max(FF)F

    move-result v0

    iput v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mAngleOffset:F

    const/4 v0, 0x1

    .line 552
    invoke-direct {p0, v0}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->updateAngle(Z)V

    .line 554
    iget-object v2, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mTranslationAnimation:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;

    iget-object v3, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mTriggerBackSpring:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;

    invoke-virtual {v2, v3}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;->setSpring(Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringForce;)Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/SpringAnimation;

    .line 556
    iget v2, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mDesiredTranslation:F

    const/high16 v3, 0x42000000    # 32.0f

    invoke-direct {p0, v3}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->dp(F)F

    move-result v3

    sub-float/2addr v2, v3

    invoke-direct {p0, v2, v0}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->setDesiredTranslation(FZ)V

    .line 557
    invoke-virtual {p0}, Landroid/view/View;->animate()Landroid/view/ViewPropertyAnimator;

    move-result-object v0

    invoke-virtual {v0, v1}, Landroid/view/ViewPropertyAnimator;->alpha(F)Landroid/view/ViewPropertyAnimator;

    move-result-object v0

    const-wide/16 v1, 0x50

    invoke-virtual {v0, v1, v2}, Landroid/view/ViewPropertyAnimator;->setDuration(J)Landroid/view/ViewPropertyAnimator;

    move-result-object v0

    new-instance v1, Ldev/pixelsuite/back/ported/-$$Lambda$NavigationBarEdgePanel$nHEgOL8ws5zs7-Uj7JMc5oUqL9Y;

    invoke-direct {v1, p0}, Ldev/pixelsuite/back/ported/-$$Lambda$NavigationBarEdgePanel$nHEgOL8ws5zs7-Uj7JMc5oUqL9Y;-><init>(Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;)V

    .line 558
    invoke-virtual {v0, v1}, Landroid/view/ViewPropertyAnimator;->withEndAction(Ljava/lang/Runnable;)Landroid/view/ViewPropertyAnimator;

    .line 559
    iget-object p0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowDisappearAnimation:Landroid/animation/ValueAnimator;

    invoke-virtual {p0}, Landroid/animation/ValueAnimator;->start()V

    return-void
.end method

.method protected onConfigurationChanged(Landroid/content/res/Configuration;)V
    .registers 2

    .line 422
    invoke-super {p0, p1}, Landroid/view/View;->onConfigurationChanged(Landroid/content/res/Configuration;)V

    .line 423
    invoke-direct {p0}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->updateArrowDirection()V

    .line 424
    invoke-direct {p0}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->loadDimens()V

    return-void
.end method

.method protected onDraw(Landroid/graphics/Canvas;)V
    .registers 5

    .line 429
    iget v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mCurrentTranslation:F

    iget v1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowThickness:F

    const/high16 v2, 0x40000000    # 2.0f

    div-float/2addr v1, v2

    sub-float/2addr v0, v1

    .line 430
    invoke-virtual {p1}, Landroid/graphics/Canvas;->save()I

    .line 432
    iget-boolean v1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mIsLeftPanel:Z

    if-eqz v1, :cond_10

    goto :goto_17

    :cond_10
    invoke-virtual {p0}, Landroid/view/View;->getWidth()I

    move-result v1

    int-to-float v1, v1

    sub-float v0, v1, v0

    .line 433
    :goto_17
    invoke-virtual {p0}, Landroid/view/View;->getHeight()I

    move-result v1

    int-to-float v1, v1

    const/high16 v2, 0x3f000000    # 0.5f

    mul-float/2addr v1, v2

    iget v2, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mVerticalTranslation:F

    add-float/2addr v1, v2

    .line 431
    invoke-virtual {p1, v0, v1}, Landroid/graphics/Canvas;->translate(FF)V

    .line 436
    iget v0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mCurrentAngle:F

    invoke-direct {p0, v0}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->polarToCartX(F)F

    move-result v0

    iget v1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowLength:F

    mul-float/2addr v0, v1

    .line 437
    iget v1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mCurrentAngle:F

    invoke-direct {p0, v1}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->polarToCartY(F)F

    move-result v1

    iget v2, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowLength:F

    mul-float/2addr v1, v2

    .line 438
    invoke-direct {p0, v0, v1}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->calculatePath(FF)Landroid/graphics/Path;

    move-result-object v0

    .line 439
    iget-boolean v1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mShowProtection:Z

    if-eqz v1, :cond_44

    .line 440
    iget-object v1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mProtectionPaint:Landroid/graphics/Paint;

    invoke-virtual {p1, v0, v1}, Landroid/graphics/Canvas;->drawPath(Landroid/graphics/Path;Landroid/graphics/Paint;)V

    .line 443
    :cond_44
    iget-object p0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mPaint:Landroid/graphics/Paint;

    invoke-virtual {p1, v0, p0}, Landroid/graphics/Canvas;->drawPath(Landroid/graphics/Path;Landroid/graphics/Paint;)V

    .line 444
    invoke-virtual {p1}, Landroid/graphics/Canvas;->restore()V

    return-void
.end method

.method protected onLayout(ZIIII)V
    .registers 6

    .line 449
    invoke-super/range {p0 .. p5}, Landroid/view/View;->onLayout(ZIIII)V

    .line 451
    invoke-virtual {p0}, Landroid/view/View;->getWidth()I

    move-result p1

    iget p2, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mArrowPaddingEnd:I

    sub-int/2addr p1, p2

    int-to-float p1, p1

    iput p1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mMaxTranslation:F

    return-void
.end method

.method public setIsDark(ZZ)V
    .registers 3

    .line 332
    iput-boolean p1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mIsDark:Z

    .line 333
    invoke-direct {p0, p2}, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->updateIsDark(Z)V

    return-void
.end method

.method public setIsLeftPanel(Z)V
    .registers 2

    .line 342
    iput-boolean p1, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mIsLeftPanel:Z

    return-void
.end method

.method public shouldTriggerBack()Z
    .registers 1

    .line 328
    iget-boolean p0, p0, Ldev/pixelsuite/back/ported/NavigationBarEdgePanel;->mTriggerBack:Z

    return p0
.end method
