.class public Ldev/pixelsuite/status/ported/SignalDrawable;
.super Landroid/graphics/drawable/DrawableWrapper;
.source "SignalDrawable.java"


# instance fields
.field private mAnimating:Z

.field private final mChangeDot:Ljava/lang/Runnable;

.field private mCurrentDot:I

.field private final mCutoutHeightFraction:F

.field private final mCutoutPath:Landroid/graphics/Path;

.field private final mCutoutWidthFraction:F

.field private mDarkIntensity:F

.field private final mDarkModeFillColor:I

.field private final mForegroundPaint:Landroid/graphics/Paint;

.field private final mForegroundPath:Landroid/graphics/Path;

.field private final mHandler:Landroid/os/Handler;

.field private final mIntrinsicSize:I

.field private final mLightModeFillColor:I

.field private final mScaledXPath:Landroid/graphics/Path;

.field private final mTransparentPaint:Landroid/graphics/Paint;

.field private final mXPath:Landroid/graphics/Path;

.field private final mXScaleMatrix:Landroid/graphics/Matrix;


# direct methods
.method public constructor <init>(Landroid/content/Context;)V
    .registers 4

    const v0, 0x1080511

    .line 87
    invoke-virtual {p1, v0}, Landroid/content/Context;->getDrawable(I)Landroid/graphics/drawable/Drawable;

    move-result-object v0

    invoke-direct {p0, v0}, Landroid/graphics/drawable/DrawableWrapper;-><init>(Landroid/graphics/drawable/Drawable;)V

    .line 69
    new-instance v0, Landroid/graphics/Paint;

    const/4 v1, 0x1

    invoke-direct {v0, v1}, Landroid/graphics/Paint;-><init>(I)V

    iput-object v0, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mForegroundPaint:Landroid/graphics/Paint;

    .line 70
    new-instance v0, Landroid/graphics/Paint;

    invoke-direct {v0, v1}, Landroid/graphics/Paint;-><init>(I)V

    iput-object v0, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mTransparentPaint:Landroid/graphics/Paint;

    .line 73
    new-instance v0, Landroid/graphics/Path;

    invoke-direct {v0}, Landroid/graphics/Path;-><init>()V

    iput-object v0, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mCutoutPath:Landroid/graphics/Path;

    .line 74
    new-instance v0, Landroid/graphics/Path;

    invoke-direct {v0}, Landroid/graphics/Path;-><init>()V

    iput-object v0, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mForegroundPath:Landroid/graphics/Path;

    .line 75
    new-instance v0, Landroid/graphics/Path;

    invoke-direct {v0}, Landroid/graphics/Path;-><init>()V

    iput-object v0, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mXPath:Landroid/graphics/Path;

    .line 76
    new-instance v0, Landroid/graphics/Matrix;

    invoke-direct {v0}, Landroid/graphics/Matrix;-><init>()V

    iput-object v0, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mXScaleMatrix:Landroid/graphics/Matrix;

    .line 77
    new-instance v0, Landroid/graphics/Path;

    invoke-direct {v0}, Landroid/graphics/Path;-><init>()V

    iput-object v0, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mScaledXPath:Landroid/graphics/Path;

    const/high16 v0, -0x40800000    # -1.0f

    .line 81
    iput v0, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mDarkIntensity:F

    .line 262
    new-instance v0, Ldev/pixelsuite/status/ported/SignalDrawable$1;

    invoke-direct {v0, p0}, Ldev/pixelsuite/status/ported/SignalDrawable$1;-><init>(Ldev/pixelsuite/status/ported/SignalDrawable;)V

    iput-object v0, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mChangeDot:Ljava/lang/Runnable;

    const v0, 0x1040199

    .line 88
    invoke-virtual {p1, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    move-result-object v0

    .line 90
    iget-object v1, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mXPath:Landroid/graphics/Path;

    invoke-static {v0}, Ldev/pixelsuite/status/LegacyGraphics$Paths;->createPathFromPathData(Ljava/lang/String;)Landroid/graphics/Path;

    move-result-object v0

    invoke-virtual {v1, v0}, Landroid/graphics/Path;->set(Landroid/graphics/Path;)V

    .line 91
    invoke-direct {p0}, Ldev/pixelsuite/status/ported/SignalDrawable;->updateScaledXPath()V

    .line 92
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object v0

    const v1, 0x10500b5

    invoke-virtual {v0, v1}, Landroid/content/res/Resources;->getFloat(I)F

    move-result v0

    iput v0, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mCutoutWidthFraction:F

    .line 94
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object v0

    const v1, 0x10500b4

    invoke-virtual {v0, v1}, Landroid/content/res/Resources;->getFloat(I)F

    move-result v0

    iput v0, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mCutoutHeightFraction:F

    .line 96
    sget v0, Ldev/pixelsuite/status/LegacyGraphics$ColorIds;->dark_mode_icon_color_single_tone:I

    invoke-static {p1, v0}, Ldev/pixelsuite/status/LegacyGraphics$Utils;->getColorStateListDefaultColor(Landroid/content/Context;I)I

    move-result v0

    iput v0, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mDarkModeFillColor:I

    .line 98
    sget v0, Ldev/pixelsuite/status/LegacyGraphics$ColorIds;->light_mode_icon_color_single_tone:I

    invoke-static {p1, v0}, Ldev/pixelsuite/status/LegacyGraphics$Utils;->getColorStateListDefaultColor(Landroid/content/Context;I)I

    move-result v0

    iput v0, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mLightModeFillColor:I

    .line 100
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object v0

    sget v1, Ldev/pixelsuite/status/LegacyGraphics$DimenIds;->signal_icon_size:I

    invoke-virtual {v0, v1}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    move-result v0

    iput v0, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mIntrinsicSize:I

    .line 101
    iget-object v0, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mTransparentPaint:Landroid/graphics/Paint;

    const v1, 0x106000d

    invoke-virtual {p1, v1}, Landroid/content/Context;->getColor(I)I

    move-result p1

    invoke-virtual {v0, p1}, Landroid/graphics/Paint;->setColor(I)V

    .line 102
    iget-object p1, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mTransparentPaint:Landroid/graphics/Paint;

    new-instance v0, Landroid/graphics/PorterDuffXfermode;

    sget-object v1, Landroid/graphics/PorterDuff$Mode;->SRC_IN:Landroid/graphics/PorterDuff$Mode;

    invoke-direct {v0, v1}, Landroid/graphics/PorterDuffXfermode;-><init>(Landroid/graphics/PorterDuff$Mode;)V

    invoke-virtual {p1, v0}, Landroid/graphics/Paint;->setXfermode(Landroid/graphics/Xfermode;)Landroid/graphics/Xfermode;

    .line 103
    new-instance p1, Landroid/os/Handler;

    invoke-direct {p1}, Landroid/os/Handler;-><init>()V

    iput-object p1, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mHandler:Landroid/os/Handler;

    const/4 p1, 0x0

    .line 104
    invoke-virtual {p0, p1}, Ldev/pixelsuite/status/ported/SignalDrawable;->setDarkIntensity(F)V

    return-void
.end method

.method static synthetic access$002(Ldev/pixelsuite/status/ported/SignalDrawable;I)I
    .registers 2

    .line 45
    iput p1, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mCurrentDot:I

    return p1
.end method

.method static synthetic access$004(Ldev/pixelsuite/status/ported/SignalDrawable;)I
    .registers 2

    .line 45
    iget v0, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mCurrentDot:I

    add-int/lit8 v0, v0, 0x1

    iput v0, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mCurrentDot:I

    return v0
.end method

.method static synthetic access$100(Ldev/pixelsuite/status/ported/SignalDrawable;)Ljava/lang/Runnable;
    .registers 1

    .line 45
    iget-object p0, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mChangeDot:Ljava/lang/Runnable;

    return-object p0
.end method

.method static synthetic access$200(Ldev/pixelsuite/status/ported/SignalDrawable;)Landroid/os/Handler;
    .registers 1

    .line 45
    iget-object p0, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mHandler:Landroid/os/Handler;

    return-object p0
.end method

.method private drawDotAndPadding(FFFFI)V
    .registers 15

    .line 234
    iget v1, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mCurrentDot:I

    if-ne p5, v1, :cond_28

    .line 236
    iget-object v1, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mForegroundPath:Landroid/graphics/Path;

    add-float v7, p1, p4

    add-float v8, p2, p4

    sget-object v6, Landroid/graphics/Path$Direction;->CW:Landroid/graphics/Path$Direction;

    move v2, p1

    move v3, p2

    move v4, v7

    move v5, v8

    invoke-virtual/range {v1 .. v6}, Landroid/graphics/Path;->addRect(FFFFLandroid/graphics/Path$Direction;)V

    .line 238
    iget-object v0, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mCutoutPath:Landroid/graphics/Path;

    sub-float v1, p1, p3

    sub-float v2, p2, p3

    add-float v3, v7, p3

    add-float v4, v8, p3

    sget-object v5, Landroid/graphics/Path$Direction;->CW:Landroid/graphics/Path$Direction;

    move-object p0, v0

    move p1, v1

    move p2, v2

    move p3, v3

    move p4, v4

    move-object p5, v5

    invoke-virtual/range {p0 .. p5}, Landroid/graphics/Path;->addRect(FFFFLandroid/graphics/Path$Direction;)V

    :cond_28
    return-void
.end method

.method public static getCarrierChangeState(I)I
    .registers 2

    shl-int/lit8 p0, p0, 0x8

    const/high16 v0, 0x30000

    or-int/2addr p0, v0

    return p0
.end method

.method private getColorForDarkIntensity(FII)I
    .registers 4

    .line 174
    invoke-static {}, Landroid/animation/ArgbEvaluator;->getInstance()Landroid/animation/ArgbEvaluator;

    move-result-object p0

    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object p2

    invoke-static {p3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object p3

    invoke-virtual {p0, p1, p2, p3}, Landroid/animation/ArgbEvaluator;->evaluate(FLjava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object p0

    check-cast p0, Ljava/lang/Integer;

    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    move-result p0

    return p0
.end method

.method public static getEmptyState(I)I
    .registers 3

    const/4 v0, 0x0

    const/4 v1, 0x1

    .line 294
    invoke-static {v0, p0, v1}, Ldev/pixelsuite/status/ported/SignalDrawable;->getState(IIZ)I

    move-result p0

    return p0
.end method

.method private getFillColor(F)I
    .registers 4

    .line 169
    iget v0, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mLightModeFillColor:I

    iget v1, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mDarkModeFillColor:I

    invoke-direct {p0, p1, v0, v1}, Ldev/pixelsuite/status/ported/SignalDrawable;->getColorForDarkIntensity(FII)I

    move-result p0

    return p0
.end method

.method public static getState(I)I
    .registers 2

    const/high16 v0, 0xff0000

    and-int/2addr p0, v0

    shr-int/lit8 p0, p0, 0x10

    return p0
.end method

.method public static getState(IIZ)I
    .registers 3

    if-eqz p2, :cond_4

    const/4 p2, 0x2

    goto :goto_5

    :cond_4
    const/4 p2, 0x0

    :goto_5
    shl-int/lit8 p2, p2, 0x10

    shl-int/lit8 p1, p1, 0x8

    or-int/2addr p1, p2

    or-int/2addr p0, p1

    return p0
.end method

.method private isInState(I)Z
    .registers 2

    .line 279
    invoke-virtual {p0}, Landroid/graphics/drawable/DrawableWrapper;->getLevel()I

    move-result p0

    invoke-static {p0}, Ldev/pixelsuite/status/ported/SignalDrawable;->getState(I)I

    move-result p0

    if-ne p0, p1, :cond_c

    const/4 p0, 0x1

    goto :goto_d

    :cond_c
    const/4 p0, 0x0

    :goto_d
    return p0
.end method

.method private unpackLevel(I)I
    .registers 3

    const p0, 0xff00

    and-int/2addr p0, p1

    shr-int/lit8 p0, p0, 0x8

    const/4 v0, 0x6

    if-ne p0, v0, :cond_c

    const/16 p0, 0xa

    goto :goto_d

    :cond_c
    const/4 p0, 0x0

    :goto_d
    and-int/lit16 p1, p1, 0xff

    add-int/2addr p1, p0

    return p1
.end method

.method private updateAnimation()V
    .registers 3

    const/4 v0, 0x3

    .line 127
    invoke-direct {p0, v0}, Ldev/pixelsuite/status/ported/SignalDrawable;->isInState(I)Z

    move-result v0

    if-eqz v0, :cond_f

    invoke-virtual {p0}, Landroid/graphics/drawable/DrawableWrapper;->isVisible()Z

    move-result v0

    if-eqz v0, :cond_f

    const/4 v0, 0x1

    goto :goto_10

    :cond_f
    const/4 v0, 0x0

    .line 128
    :goto_10
    iget-boolean v1, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mAnimating:Z

    if-ne v0, v1, :cond_15

    return-void

    .line 129
    :cond_15
    iput-boolean v0, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mAnimating:Z

    if-eqz v0, :cond_1f

    .line 131
    iget-object p0, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mChangeDot:Ljava/lang/Runnable;

    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    goto :goto_26

    .line 133
    :cond_1f
    iget-object v0, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mHandler:Landroid/os/Handler;

    iget-object p0, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mChangeDot:Ljava/lang/Runnable;

    invoke-virtual {v0, p0}, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V

    :goto_26
    return-void
.end method

.method private updateScaledXPath()V
    .registers 5

    .line 108
    invoke-virtual {p0}, Landroid/graphics/drawable/DrawableWrapper;->getBounds()Landroid/graphics/Rect;

    move-result-object v0

    invoke-virtual {v0}, Landroid/graphics/Rect;->isEmpty()Z

    move-result v0

    if-eqz v0, :cond_12

    .line 109
    iget-object v0, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mXScaleMatrix:Landroid/graphics/Matrix;

    const/high16 v1, 0x3f800000    # 1.0f

    invoke-virtual {v0, v1, v1}, Landroid/graphics/Matrix;->setScale(FF)V

    goto :goto_2d

    .line 111
    :cond_12
    iget-object v0, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mXScaleMatrix:Landroid/graphics/Matrix;

    invoke-virtual {p0}, Landroid/graphics/drawable/DrawableWrapper;->getBounds()Landroid/graphics/Rect;

    move-result-object v1

    invoke-virtual {v1}, Landroid/graphics/Rect;->width()I

    move-result v1

    int-to-float v1, v1

    const/high16 v2, 0x41c00000    # 24.0f

    div-float/2addr v1, v2

    invoke-virtual {p0}, Landroid/graphics/drawable/DrawableWrapper;->getBounds()Landroid/graphics/Rect;

    move-result-object v3

    invoke-virtual {v3}, Landroid/graphics/Rect;->height()I

    move-result v3

    int-to-float v3, v3

    div-float/2addr v3, v2

    invoke-virtual {v0, v1, v3}, Landroid/graphics/Matrix;->setScale(FF)V

    .line 113
    :goto_2d
    iget-object v0, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mXPath:Landroid/graphics/Path;

    iget-object v1, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mXScaleMatrix:Landroid/graphics/Matrix;

    iget-object p0, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mScaledXPath:Landroid/graphics/Path;

    invoke-virtual {v0, v1, p0}, Landroid/graphics/Path;->transform(Landroid/graphics/Matrix;Landroid/graphics/Path;)V

    return-void
.end method


# virtual methods
.method public draw(Landroid/graphics/Canvas;)V
    .registers 15

    const/4 v0, 0x0

    .line 186
    invoke-virtual {p1, v0, v0}, Landroid/graphics/Canvas;->saveLayer(Landroid/graphics/RectF;Landroid/graphics/Paint;)I

    .line 187
    invoke-virtual {p0}, Landroid/graphics/drawable/DrawableWrapper;->getBounds()Landroid/graphics/Rect;

    move-result-object v0

    invoke-virtual {v0}, Landroid/graphics/Rect;->width()I

    move-result v0

    int-to-float v0, v0

    .line 188
    invoke-virtual {p0}, Landroid/graphics/drawable/DrawableWrapper;->getBounds()Landroid/graphics/Rect;

    move-result-object v1

    invoke-virtual {v1}, Landroid/graphics/Rect;->height()I

    move-result v1

    int-to-float v1, v1

    .line 190
    invoke-virtual {p0}, Landroid/graphics/drawable/DrawableWrapper;->getLayoutDirection()I

    move-result v2

    const/4 v3, 0x1

    if-ne v2, v3, :cond_1e

    goto :goto_1f

    :cond_1e
    const/4 v3, 0x0

    :goto_1f
    const/4 v2, 0x0

    if-eqz v3, :cond_2f

    .line 192
    invoke-virtual {p1}, Landroid/graphics/Canvas;->save()I

    .line 194
    invoke-virtual {p1, v0, v2}, Landroid/graphics/Canvas;->translate(FF)V

    const/high16 v4, -0x40800000    # -1.0f

    const/high16 v5, 0x3f800000    # 1.0f

    .line 195
    invoke-virtual {p1, v4, v5}, Landroid/graphics/Canvas;->scale(FF)V

    .line 197
    :cond_2f
    invoke-super {p0, p1}, Landroid/graphics/drawable/DrawableWrapper;->draw(Landroid/graphics/Canvas;)V

    .line 198
    iget-object v4, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mCutoutPath:Landroid/graphics/Path;

    invoke-virtual {v4}, Landroid/graphics/Path;->reset()V

    .line 199
    iget-object v4, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mCutoutPath:Landroid/graphics/Path;

    sget-object v5, Landroid/graphics/Path$FillType;->WINDING:Landroid/graphics/Path$FillType;

    invoke-virtual {v4, v5}, Landroid/graphics/Path;->setFillType(Landroid/graphics/Path$FillType;)V

    const v4, 0x3daaaaab

    mul-float/2addr v4, v0

    .line 201
    invoke-static {v4}, Ljava/lang/Math;->round(F)I

    move-result v4

    int-to-float v4, v4

    const/4 v5, 0x3

    .line 203
    invoke-direct {p0, v5}, Ldev/pixelsuite/status/ported/SignalDrawable;->isInState(I)Z

    move-result v5

    if-eqz v5, :cond_87

    const/high16 v2, 0x3e000000    # 0.125f

    mul-float/2addr v2, v1

    const/high16 v5, 0x3d800000    # 0.0625f

    mul-float v11, v1, v5

    add-float v12, v11, v2

    sub-float/2addr v0, v4

    sub-float/2addr v0, v2

    sub-float/2addr v1, v4

    sub-float/2addr v1, v2

    .line 209
    iget-object v4, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mForegroundPath:Landroid/graphics/Path;

    invoke-virtual {v4}, Landroid/graphics/Path;->reset()V

    const/4 v10, 0x2

    move-object v5, p0

    move v6, v0

    move v7, v1

    move v8, v11

    move v9, v2

    .line 210
    invoke-direct/range {v5 .. v10}, Ldev/pixelsuite/status/ported/SignalDrawable;->drawDotAndPadding(FFFFI)V

    sub-float v6, v0, v12

    const/4 v10, 0x1

    .line 211
    invoke-direct/range {v5 .. v10}, Ldev/pixelsuite/status/ported/SignalDrawable;->drawDotAndPadding(FFFFI)V

    const/high16 v4, 0x40000000    # 2.0f

    mul-float/2addr v12, v4

    sub-float v6, v0, v12

    const/4 v10, 0x0

    .line 212
    invoke-direct/range {v5 .. v10}, Ldev/pixelsuite/status/ported/SignalDrawable;->drawDotAndPadding(FFFFI)V

    .line 213
    iget-object v0, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mCutoutPath:Landroid/graphics/Path;

    iget-object v1, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mTransparentPaint:Landroid/graphics/Paint;

    invoke-virtual {p1, v0, v1}, Landroid/graphics/Canvas;->drawPath(Landroid/graphics/Path;Landroid/graphics/Paint;)V

    .line 214
    iget-object v0, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mForegroundPath:Landroid/graphics/Path;

    iget-object p0, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mForegroundPaint:Landroid/graphics/Paint;

    invoke-virtual {p1, v0, p0}, Landroid/graphics/Canvas;->drawPath(Landroid/graphics/Path;Landroid/graphics/Paint;)V

    goto :goto_c1

    :cond_87
    const/4 v4, 0x2

    .line 215
    invoke-direct {p0, v4}, Ldev/pixelsuite/status/ported/SignalDrawable;->isInState(I)Z

    move-result v4

    if-eqz v4, :cond_c1

    .line 216
    iget v4, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mCutoutWidthFraction:F

    mul-float/2addr v4, v0

    const/high16 v5, 0x41c00000    # 24.0f

    div-float/2addr v4, v5

    .line 217
    iget v6, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mCutoutHeightFraction:F

    mul-float/2addr v6, v1

    div-float/2addr v6, v5

    .line 218
    iget-object v5, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mCutoutPath:Landroid/graphics/Path;

    invoke-virtual {v5, v0, v1}, Landroid/graphics/Path;->moveTo(FF)V

    .line 219
    iget-object v0, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mCutoutPath:Landroid/graphics/Path;

    neg-float v1, v4

    invoke-virtual {v0, v1, v2}, Landroid/graphics/Path;->rLineTo(FF)V

    .line 220
    iget-object v0, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mCutoutPath:Landroid/graphics/Path;

    neg-float v1, v6

    invoke-virtual {v0, v2, v1}, Landroid/graphics/Path;->rLineTo(FF)V

    .line 221
    iget-object v0, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mCutoutPath:Landroid/graphics/Path;

    invoke-virtual {v0, v4, v2}, Landroid/graphics/Path;->rLineTo(FF)V

    .line 222
    iget-object v0, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mCutoutPath:Landroid/graphics/Path;

    invoke-virtual {v0, v2, v6}, Landroid/graphics/Path;->rLineTo(FF)V

    .line 223
    iget-object v0, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mCutoutPath:Landroid/graphics/Path;

    iget-object v1, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mTransparentPaint:Landroid/graphics/Paint;

    invoke-virtual {p1, v0, v1}, Landroid/graphics/Canvas;->drawPath(Landroid/graphics/Path;Landroid/graphics/Paint;)V

    .line 224
    iget-object v0, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mScaledXPath:Landroid/graphics/Path;

    iget-object p0, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mForegroundPaint:Landroid/graphics/Paint;

    invoke-virtual {p1, v0, p0}, Landroid/graphics/Canvas;->drawPath(Landroid/graphics/Path;Landroid/graphics/Paint;)V

    :cond_c1
    :goto_c1
    if-eqz v3, :cond_c6

    .line 227
    invoke-virtual {p1}, Landroid/graphics/Canvas;->restore()V

    .line 229
    :cond_c6
    invoke-virtual {p1}, Landroid/graphics/Canvas;->restore()V

    return-void
.end method

.method public getIntrinsicHeight()I
    .registers 1

    .line 123
    iget p0, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mIntrinsicSize:I

    return p0
.end method

.method public getIntrinsicWidth()I
    .registers 1

    .line 118
    iget p0, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mIntrinsicSize:I

    return p0
.end method

.method protected onBoundsChange(Landroid/graphics/Rect;)V
    .registers 2

    .line 179
    invoke-super {p0, p1}, Landroid/graphics/drawable/DrawableWrapper;->onBoundsChange(Landroid/graphics/Rect;)V

    .line 180
    invoke-direct {p0}, Ldev/pixelsuite/status/ported/SignalDrawable;->updateScaledXPath()V

    .line 181
    invoke-virtual {p0}, Landroid/graphics/drawable/DrawableWrapper;->invalidateSelf()V

    return-void
.end method

.method protected onLevelChange(I)Z
    .registers 2

    .line 139
    invoke-direct {p0, p1}, Ldev/pixelsuite/status/ported/SignalDrawable;->unpackLevel(I)I

    move-result p1

    invoke-super {p0, p1}, Landroid/graphics/drawable/DrawableWrapper;->onLevelChange(I)Z

    .line 140
    invoke-direct {p0}, Ldev/pixelsuite/status/ported/SignalDrawable;->updateAnimation()V

    .line 141
    iget-object p1, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mForegroundPaint:Landroid/graphics/Paint;

    invoke-virtual {p1}, Landroid/graphics/Paint;->getColor()I

    move-result p1

    invoke-static {p1}, Landroid/content/res/ColorStateList;->valueOf(I)Landroid/content/res/ColorStateList;

    move-result-object p1

    invoke-virtual {p0, p1}, Ldev/pixelsuite/status/ported/SignalDrawable;->setTintList(Landroid/content/res/ColorStateList;)V

    .line 142
    invoke-virtual {p0}, Landroid/graphics/drawable/DrawableWrapper;->invalidateSelf()V

    const/4 p0, 0x1

    return p0
.end method

.method public setAlpha(I)V
    .registers 2

    .line 245
    invoke-super {p0, p1}, Landroid/graphics/drawable/DrawableWrapper;->setAlpha(I)V

    .line 246
    iget-object p0, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mForegroundPaint:Landroid/graphics/Paint;

    invoke-virtual {p0, p1}, Landroid/graphics/Paint;->setAlpha(I)V

    return-void
.end method

.method public setColorFilter(Landroid/graphics/ColorFilter;)V
    .registers 2

    .line 251
    invoke-super {p0, p1}, Landroid/graphics/drawable/DrawableWrapper;->setColorFilter(Landroid/graphics/ColorFilter;)V

    .line 252
    iget-object p0, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mForegroundPaint:Landroid/graphics/Paint;

    invoke-virtual {p0, p1}, Landroid/graphics/Paint;->setColorFilter(Landroid/graphics/ColorFilter;)Landroid/graphics/ColorFilter;

    return-void
.end method

.method public setDarkIntensity(F)V
    .registers 3

    .line 154
    iget v0, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mDarkIntensity:F

    cmpl-float v0, p1, v0

    if-nez v0, :cond_7

    return-void

    .line 157
    :cond_7
    invoke-direct {p0, p1}, Ldev/pixelsuite/status/ported/SignalDrawable;->getFillColor(F)I

    move-result p1

    invoke-static {p1}, Landroid/content/res/ColorStateList;->valueOf(I)Landroid/content/res/ColorStateList;

    move-result-object p1

    invoke-virtual {p0, p1}, Ldev/pixelsuite/status/ported/SignalDrawable;->setTintList(Landroid/content/res/ColorStateList;)V

    return-void
.end method

.method public setTintList(Landroid/content/res/ColorStateList;)V
    .registers 4

    .line 162
    invoke-super {p0, p1}, Landroid/graphics/drawable/DrawableWrapper;->setTintList(Landroid/content/res/ColorStateList;)V

    .line 163
    iget-object v0, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mForegroundPaint:Landroid/graphics/Paint;

    invoke-virtual {v0}, Landroid/graphics/Paint;->getColor()I

    move-result v0

    .line 164
    iget-object v1, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mForegroundPaint:Landroid/graphics/Paint;

    invoke-virtual {p1}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    move-result p1

    invoke-virtual {v1, p1}, Landroid/graphics/Paint;->setColor(I)V

    .line 165
    iget-object p1, p0, Ldev/pixelsuite/status/ported/SignalDrawable;->mForegroundPaint:Landroid/graphics/Paint;

    invoke-virtual {p1}, Landroid/graphics/Paint;->getColor()I

    move-result p1

    if-eq v0, p1, :cond_1d

    invoke-virtual {p0}, Landroid/graphics/drawable/DrawableWrapper;->invalidateSelf()V

    :cond_1d
    return-void
.end method

.method public setVisible(ZZ)Z
    .registers 3

    .line 257
    invoke-super {p0, p1, p2}, Landroid/graphics/drawable/DrawableWrapper;->setVisible(ZZ)Z

    move-result p1

    .line 258
    invoke-direct {p0}, Ldev/pixelsuite/status/ported/SignalDrawable;->updateAnimation()V

    return p1
.end method
