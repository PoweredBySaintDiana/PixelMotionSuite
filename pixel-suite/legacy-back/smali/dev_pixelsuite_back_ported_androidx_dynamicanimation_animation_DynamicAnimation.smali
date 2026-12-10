.class public abstract Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;
.super Ljava/lang/Object;
.source "DynamicAnimation.java"

# interfaces
.implements Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$AnimationFrameCallback;


# annotations
.annotation system Ldalvik/annotation/MemberClasses;
    value = {
        Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$OnAnimationUpdateListener;,
        Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$OnAnimationEndListener;,
        Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$MassState;,
        Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$ViewProperty;
    }
.end annotation

.annotation system Ldalvik/annotation/Signature;
    value = {
        "<T:",
        "Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation<",
        "TT;>;>",
        "Ljava/lang/Object;",
        "Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$AnimationFrameCallback;"
    }
.end annotation


# static fields
.field public static final ALPHA:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$ViewProperty;

.field public static final ROTATION:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$ViewProperty;

.field public static final ROTATION_X:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$ViewProperty;

.field public static final ROTATION_Y:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$ViewProperty;

.field public static final SCALE_X:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$ViewProperty;

.field public static final SCALE_Y:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$ViewProperty;

.field public static final SCROLL_X:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$ViewProperty;

.field public static final SCROLL_Y:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$ViewProperty;

.field public static final TRANSLATION_X:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$ViewProperty;

.field public static final TRANSLATION_Y:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$ViewProperty;

.field public static final TRANSLATION_Z:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$ViewProperty;

.field public static final X:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$ViewProperty;

.field public static final Y:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$ViewProperty;

.field public static final Z:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$ViewProperty;


# instance fields
.field private final mEndListeners:Ljava/util/ArrayList;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/ArrayList<",
            "Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$OnAnimationEndListener;",
            ">;"
        }
    .end annotation
.end field

.field private mLastFrameTime:J

.field mMaxValue:F

.field mMinValue:F

.field private mMinVisibleChange:F

.field final mProperty:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/FloatPropertyCompat;

.field mRunning:Z

.field mStartValueIsSet:Z

.field final mTarget:Ljava/lang/Object;

.field private final mUpdateListeners:Ljava/util/ArrayList;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/ArrayList<",
            "Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$OnAnimationUpdateListener;",
            ">;"
        }
    .end annotation
.end field

.field mValue:F

.field mVelocity:F


# direct methods
.method static constructor <clinit>()V
    .registers 2

    .line 58
    new-instance v0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$1;

    const-string v1, "translationX"

    invoke-direct {v0, v1}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$1;-><init>(Ljava/lang/String;)V

    sput-object v0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->TRANSLATION_X:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$ViewProperty;

    .line 73
    new-instance v0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$2;

    const-string v1, "translationY"

    invoke-direct {v0, v1}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$2;-><init>(Ljava/lang/String;)V

    sput-object v0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->TRANSLATION_Y:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$ViewProperty;

    .line 88
    new-instance v0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$3;

    const-string v1, "translationZ"

    invoke-direct {v0, v1}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$3;-><init>(Ljava/lang/String;)V

    sput-object v0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->TRANSLATION_Z:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$ViewProperty;

    .line 103
    new-instance v0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$4;

    const-string v1, "scaleX"

    invoke-direct {v0, v1}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$4;-><init>(Ljava/lang/String;)V

    sput-object v0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->SCALE_X:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$ViewProperty;

    .line 118
    new-instance v0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$5;

    const-string v1, "scaleY"

    invoke-direct {v0, v1}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$5;-><init>(Ljava/lang/String;)V

    sput-object v0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->SCALE_Y:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$ViewProperty;

    .line 133
    new-instance v0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$6;

    const-string v1, "rotation"

    invoke-direct {v0, v1}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$6;-><init>(Ljava/lang/String;)V

    sput-object v0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->ROTATION:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$ViewProperty;

    .line 148
    new-instance v0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$7;

    const-string v1, "rotationX"

    invoke-direct {v0, v1}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$7;-><init>(Ljava/lang/String;)V

    sput-object v0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->ROTATION_X:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$ViewProperty;

    .line 163
    new-instance v0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$8;

    const-string v1, "rotationY"

    invoke-direct {v0, v1}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$8;-><init>(Ljava/lang/String;)V

    sput-object v0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->ROTATION_Y:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$ViewProperty;

    .line 178
    new-instance v0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$9;

    const-string v1, "x"

    invoke-direct {v0, v1}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$9;-><init>(Ljava/lang/String;)V

    sput-object v0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->X:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$ViewProperty;

    .line 193
    new-instance v0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$10;

    const-string v1, "y"

    invoke-direct {v0, v1}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$10;-><init>(Ljava/lang/String;)V

    sput-object v0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->Y:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$ViewProperty;

    .line 208
    new-instance v0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$11;

    const-string v1, "z"

    invoke-direct {v0, v1}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$11;-><init>(Ljava/lang/String;)V

    sput-object v0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->Z:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$ViewProperty;

    .line 223
    new-instance v0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$12;

    const-string v1, "alpha"

    invoke-direct {v0, v1}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$12;-><init>(Ljava/lang/String;)V

    sput-object v0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->ALPHA:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$ViewProperty;

    .line 239
    new-instance v0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$13;

    const-string v1, "scrollX"

    invoke-direct {v0, v1}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$13;-><init>(Ljava/lang/String;)V

    sput-object v0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->SCROLL_X:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$ViewProperty;

    .line 254
    new-instance v0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$14;

    const-string v1, "scrollY"

    invoke-direct {v0, v1}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$14;-><init>(Ljava/lang/String;)V

    sput-object v0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->SCROLL_Y:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$ViewProperty;

    return-void
.end method

.method constructor <init>(Ljava/lang/Object;Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/FloatPropertyCompat;)V
    .registers 5
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "<K:",
            "Ljava/lang/Object;",
            ">(TK;",
            "Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/FloatPropertyCompat<",
            "TK;>;)V"
        }
    .end annotation

    .line 357
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const/4 v0, 0x0

    .line 290
    iput v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mVelocity:F

    const v0, 0x7f7fffff    # Float.MAX_VALUE

    .line 293
    iput v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mValue:F

    const/4 v1, 0x0

    .line 297
    iput-boolean v1, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mStartValueIsSet:Z

    .line 306
    iput-boolean v1, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mRunning:Z

    .line 309
    iput v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mMaxValue:F

    .line 310
    iget v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mMaxValue:F

    neg-float v0, v0

    iput v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mMinValue:F

    const-wide/16 v0, 0x0

    .line 313
    iput-wide v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mLastFrameTime:J

    .line 318
    new-instance v0, Ljava/util/ArrayList;

    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    iput-object v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mEndListeners:Ljava/util/ArrayList;

    .line 321
    new-instance v0, Ljava/util/ArrayList;

    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    iput-object v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mUpdateListeners:Ljava/util/ArrayList;

    .line 358
    iput-object p1, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mTarget:Ljava/lang/Object;

    .line 359
    iput-object p2, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mProperty:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/FloatPropertyCompat;

    .line 360
    iget-object p1, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mProperty:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/FloatPropertyCompat;

    sget-object p2, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->ROTATION:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$ViewProperty;

    if-eq p1, p2, :cond_56

    sget-object p2, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->ROTATION_X:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$ViewProperty;

    if-eq p1, p2, :cond_56

    sget-object p2, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->ROTATION_Y:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$ViewProperty;

    if-ne p1, p2, :cond_3c

    goto :goto_56

    .line 363
    :cond_3c
    sget-object p2, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->ALPHA:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$ViewProperty;

    const/high16 v0, 0x3b800000    # 0.00390625f

    if-ne p1, p2, :cond_45

    .line 364
    iput v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mMinVisibleChange:F

    goto :goto_5b

    .line 365
    :cond_45
    sget-object p2, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->SCALE_X:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$ViewProperty;

    if-eq p1, p2, :cond_53

    sget-object p2, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->SCALE_Y:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$ViewProperty;

    if-ne p1, p2, :cond_4e

    goto :goto_53

    :cond_4e
    const/high16 p1, 0x3f800000    # 1.0f

    .line 368
    iput p1, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mMinVisibleChange:F

    goto :goto_5b

    .line 366
    :cond_53
    :goto_53
    iput v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mMinVisibleChange:F

    goto :goto_5b

    :cond_56
    :goto_56
    const p1, 0x3dcccccd    # 0.1f

    .line 362
    iput p1, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mMinVisibleChange:F

    :goto_5b
    return-void
.end method

.method private endAnimationInternal(Z)V
    .registers 6

    const/4 v0, 0x0

    .line 677
    iput-boolean v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mRunning:Z

    .line 678
    invoke-static {}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;->getInstance()Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;

    move-result-object v1

    invoke-virtual {v1, p0}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;->removeCallback(Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$AnimationFrameCallback;)V

    const-wide/16 v1, 0x0

    .line 679
    iput-wide v1, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mLastFrameTime:J

    .line 680
    iput-boolean v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mStartValueIsSet:Z

    .line 681
    :goto_10
    iget-object v1, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mEndListeners:Ljava/util/ArrayList;

    invoke-virtual {v1}, Ljava/util/ArrayList;->size()I

    move-result v1

    if-ge v0, v1, :cond_32

    .line 682
    iget-object v1, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mEndListeners:Ljava/util/ArrayList;

    invoke-virtual {v1, v0}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v1

    if-eqz v1, :cond_2f

    .line 683
    iget-object v1, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mEndListeners:Ljava/util/ArrayList;

    invoke-virtual {v1, v0}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$OnAnimationEndListener;

    iget v2, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mValue:F

    iget v3, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mVelocity:F

    invoke-interface {v1, p0, p1, v2, v3}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$OnAnimationEndListener;->onAnimationEnd(Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;ZFF)V

    :cond_2f
    add-int/lit8 v0, v0, 0x1

    goto :goto_10

    .line 686
    :cond_32
    iget-object p0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mEndListeners:Ljava/util/ArrayList;

    invoke-static {p0}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->removeNullEntries(Ljava/util/ArrayList;)V

    return-void
.end method

.method private getPropertyValue()F
    .registers 2

    .line 713
    iget-object v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mProperty:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/FloatPropertyCompat;

    iget-object p0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mTarget:Ljava/lang/Object;

    invoke-virtual {v0, p0}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/FloatPropertyCompat;->getValue(Ljava/lang/Object;)F

    move-result p0

    return p0
.end method

.method private static removeEntry(Ljava/util/ArrayList;Ljava/lang/Object;)V
    .registers 3
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "<T:",
            "Ljava/lang/Object;",
            ">(",
            "Ljava/util/ArrayList<",
            "TT;>;TT;)V"
        }
    .end annotation

    .line 559
    invoke-virtual {p0, p1}, Ljava/util/ArrayList;->indexOf(Ljava/lang/Object;)I

    move-result p1

    if-ltz p1, :cond_a

    const/4 v0, 0x0

    .line 561
    invoke-virtual {p0, p1, v0}, Ljava/util/ArrayList;->set(ILjava/lang/Object;)Ljava/lang/Object;

    :cond_a
    return-void
.end method

.method private static removeNullEntries(Ljava/util/ArrayList;)V
    .registers 3
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "<T:",
            "Ljava/lang/Object;",
            ">(",
            "Ljava/util/ArrayList<",
            "TT;>;)V"
        }
    .end annotation

    .line 548
    invoke-virtual {p0}, Ljava/util/ArrayList;->size()I

    move-result v0

    add-int/lit8 v0, v0, -0x1

    :goto_6
    if-ltz v0, :cond_14

    .line 549
    invoke-virtual {p0, v0}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v1

    if-nez v1, :cond_11

    .line 550
    invoke-virtual {p0, v0}, Ljava/util/ArrayList;->remove(I)Ljava/lang/Object;

    :cond_11
    add-int/lit8 v0, v0, -0x1

    goto :goto_6

    :cond_14
    return-void
.end method

.method private startAnimationInternal()V
    .registers 4

    .line 616
    iget-boolean v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mRunning:Z

    if-nez v0, :cond_31

    const/4 v0, 0x1

    .line 617
    iput-boolean v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mRunning:Z

    .line 618
    iget-boolean v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mStartValueIsSet:Z

    if-nez v0, :cond_11

    .line 619
    invoke-direct {p0}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->getPropertyValue()F

    move-result v0

    iput v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mValue:F

    .line 622
    :cond_11
    iget v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mValue:F

    iget v1, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mMaxValue:F

    cmpl-float v1, v0, v1

    if-gtz v1, :cond_29

    iget v1, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mMinValue:F

    cmpg-float v0, v0, v1

    if-ltz v0, :cond_29

    .line 626
    invoke-static {}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;->getInstance()Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;

    move-result-object v0

    const-wide/16 v1, 0x0

    invoke-virtual {v0, p0, v1, v2}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;->addAnimationFrameCallback(Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$AnimationFrameCallback;J)V

    goto :goto_31

    .line 623
    :cond_29
    new-instance p0, Ljava/lang/IllegalArgumentException;

    const-string v0, "Starting value need to be in between min value and max value"

    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw p0

    :cond_31
    :goto_31
    return-void
.end method


# virtual methods
.method public addEndListener(Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$OnAnimationEndListener;)Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;
    .registers 3
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$OnAnimationEndListener;",
            ")TT;"
        }
    .end annotation

    .line 446
    iget-object v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mEndListeners:Ljava/util/ArrayList;

    invoke-virtual {v0, p1}, Ljava/util/ArrayList;->contains(Ljava/lang/Object;)Z

    move-result v0

    if-nez v0, :cond_d

    .line 447
    iget-object v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mEndListeners:Ljava/util/ArrayList;

    invoke-virtual {v0, p1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    :cond_d
    return-object p0
.end method

.method public addUpdateListener(Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$OnAnimationUpdateListener;)Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;
    .registers 3
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$OnAnimationUpdateListener;",
            ")TT;"
        }
    .end annotation

    .line 474
    invoke-virtual {p0}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->isRunning()Z

    move-result v0

    if-nez v0, :cond_14

    .line 480
    iget-object v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mUpdateListeners:Ljava/util/ArrayList;

    invoke-virtual {v0, p1}, Ljava/util/ArrayList;->contains(Ljava/lang/Object;)Z

    move-result v0

    if-nez v0, :cond_13

    .line 481
    iget-object v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mUpdateListeners:Ljava/util/ArrayList;

    invoke-virtual {v0, p1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    :cond_13
    return-object p0

    .line 477
    :cond_14
    new-instance p0, Ljava/lang/UnsupportedOperationException;

    const-string p1, "Error: Update listeners must be added beforethe animation."

    invoke-direct {p0, p1}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    throw p0
.end method

.method public cancel()V
    .registers 3

    .line 594
    invoke-static {}, Landroid/os/Looper;->myLooper()Landroid/os/Looper;

    move-result-object v0

    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    move-result-object v1

    if-ne v0, v1, :cond_13

    .line 597
    iget-boolean v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mRunning:Z

    if-eqz v0, :cond_12

    const/4 v0, 0x1

    .line 598
    invoke-direct {p0, v0}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->endAnimationInternal(Z)V

    :cond_12
    return-void

    .line 595
    :cond_13
    new-instance p0, Landroid/util/AndroidRuntimeException;

    const-string v0, "Animations may only be canceled on the main thread"

    invoke-direct {p0, v0}, Landroid/util/AndroidRuntimeException;-><init>(Ljava/lang/String;)V

    throw p0
.end method

.method public doAnimationFrame(J)Z
    .registers 7

    .line 642
    iget-wide v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mLastFrameTime:J

    const-wide/16 v2, 0x0

    cmp-long v2, v0, v2

    const/4 v3, 0x0

    if-nez v2, :cond_11

    .line 644
    iput-wide p1, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mLastFrameTime:J

    .line 645
    iget p1, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mValue:F

    invoke-virtual {p0, p1}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->setPropertyValue(F)V

    return v3

    :cond_11
    sub-long v0, p1, v0

    .line 649
    iput-wide p1, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mLastFrameTime:J

    .line 650
    invoke-virtual {p0, v0, v1}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->updateValueAndVelocity(J)Z

    move-result p1

    .line 652
    iget p2, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mValue:F

    iget v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mMaxValue:F

    invoke-static {p2, v0}, Ljava/lang/Math;->min(FF)F

    move-result p2

    iput p2, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mValue:F

    .line 653
    iget p2, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mValue:F

    iget v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mMinValue:F

    invoke-static {p2, v0}, Ljava/lang/Math;->max(FF)F

    move-result p2

    iput p2, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mValue:F

    .line 655
    iget p2, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mValue:F

    invoke-virtual {p0, p2}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->setPropertyValue(F)V

    if-eqz p1, :cond_37

    .line 658
    invoke-direct {p0, v3}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->endAnimationInternal(Z)V

    :cond_37
    return p1
.end method

.method getValueThreshold()F
    .registers 2

    .line 706
    iget p0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mMinVisibleChange:F

    const/high16 v0, 0x3f400000    # 0.75f

    mul-float/2addr p0, v0

    return p0
.end method

.method public isRunning()Z
    .registers 1

    .line 608
    iget-boolean p0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mRunning:Z

    return p0
.end method

.method public removeEndListener(Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$OnAnimationEndListener;)V
    .registers 2

    .line 458
    iget-object p0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mEndListeners:Ljava/util/ArrayList;

    invoke-static {p0, p1}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->removeEntry(Ljava/util/ArrayList;Ljava/lang/Object;)V

    return-void
.end method

.method public setMaxValue(F)Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;
    .registers 2
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(F)TT;"
        }
    .end annotation

    .line 421
    iput p1, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mMaxValue:F

    return-object p0
.end method

.method public setMinValue(F)Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;
    .registers 2
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(F)TT;"
        }
    .end annotation

    .line 434
    iput p1, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mMinValue:F

    return-object p0
.end method

.method setPropertyValue(F)V
    .registers 5

    .line 693
    iget-object v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mProperty:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/FloatPropertyCompat;

    iget-object v1, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mTarget:Ljava/lang/Object;

    invoke-virtual {v0, v1, p1}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/FloatPropertyCompat;->setValue(Ljava/lang/Object;F)V

    const/4 p1, 0x0

    .line 694
    :goto_8
    iget-object v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mUpdateListeners:Ljava/util/ArrayList;

    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    move-result v0

    if-ge p1, v0, :cond_2a

    .line 695
    iget-object v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mUpdateListeners:Ljava/util/ArrayList;

    invoke-virtual {v0, p1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v0

    if-eqz v0, :cond_27

    .line 696
    iget-object v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mUpdateListeners:Ljava/util/ArrayList;

    invoke-virtual {v0, p1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$OnAnimationUpdateListener;

    iget v1, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mValue:F

    iget v2, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mVelocity:F

    invoke-interface {v0, p0, v1, v2}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation$OnAnimationUpdateListener;->onAnimationUpdate(Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;FF)V

    :cond_27
    add-int/lit8 p1, p1, 0x1

    goto :goto_8

    .line 699
    :cond_2a
    iget-object p0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mUpdateListeners:Ljava/util/ArrayList;

    invoke-static {p0}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->removeNullEntries(Ljava/util/ArrayList;)V

    return-void
.end method

.method public setStartValue(F)Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;
    .registers 2
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(F)TT;"
        }
    .end annotation

    .line 380
    iput p1, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mValue:F

    const/4 p1, 0x1

    .line 381
    iput-boolean p1, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mStartValueIsSet:Z

    return-object p0
.end method

.method public setStartVelocity(F)Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;
    .registers 2
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(F)TT;"
        }
    .end annotation

    .line 404
    iput p1, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mVelocity:F

    return-object p0
.end method

.method public start()V
    .registers 3

    .line 578
    invoke-static {}, Landroid/os/Looper;->myLooper()Landroid/os/Looper;

    move-result-object v0

    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    move-result-object v1

    if-ne v0, v1, :cond_12

    .line 581
    iget-boolean v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->mRunning:Z

    if-nez v0, :cond_11

    .line 582
    invoke-direct {p0}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/DynamicAnimation;->startAnimationInternal()V

    :cond_11
    return-void

    .line 579
    :cond_12
    new-instance p0, Landroid/util/AndroidRuntimeException;

    const-string v0, "Animations may only be started on the main thread"

    invoke-direct {p0, v0}, Landroid/util/AndroidRuntimeException;-><init>(Ljava/lang/String;)V

    throw p0
.end method

.method abstract updateValueAndVelocity(J)Z
.end method
