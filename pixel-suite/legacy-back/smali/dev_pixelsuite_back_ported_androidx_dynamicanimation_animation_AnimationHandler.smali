.class Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;
.super Ljava/lang/Object;
.source "AnimationHandler.java"


# annotations
.annotation system Ldalvik/annotation/MemberClasses;
    value = {
        Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$AnimationFrameCallbackProvider;,
        Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$FrameCallbackProvider14;,
        Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$FrameCallbackProvider16;,
        Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$AnimationCallbackDispatcher;,
        Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$AnimationFrameCallback;
    }
.end annotation


# static fields
.field public static final sAnimatorHandler:Ljava/lang/ThreadLocal;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/lang/ThreadLocal<",
            "Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;",
            ">;"
        }
    .end annotation
.end field


# instance fields
.field final mAnimationCallbacks:Ljava/util/ArrayList;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/ArrayList<",
            "Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$AnimationFrameCallback;",
            ">;"
        }
    .end annotation
.end field

.field private final mCallbackDispatcher:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$AnimationCallbackDispatcher;

.field mCurrentFrameTime:J

.field private final mDelayedCallbackStartTime:Ldev/pixelsuite/back/ported/androidx/collection/SimpleArrayMap;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ldev/pixelsuite/back/ported/androidx/collection/SimpleArrayMap<",
            "Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$AnimationFrameCallback;",
            "Ljava/lang/Long;",
            ">;"
        }
    .end annotation
.end field

.field private mListDirty:Z

.field private mProvider:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$AnimationFrameCallbackProvider;


# direct methods
.method static constructor <clinit>()V
    .registers 1

    .line 69
    new-instance v0, Ljava/lang/ThreadLocal;

    invoke-direct {v0}, Ljava/lang/ThreadLocal;-><init>()V

    sput-object v0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;->sAnimatorHandler:Ljava/lang/ThreadLocal;

    return-void
.end method

.method constructor <init>()V
    .registers 3

    .line 40
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 75
    new-instance v0, Ldev/pixelsuite/back/ported/androidx/collection/SimpleArrayMap;

    invoke-direct {v0}, Ldev/pixelsuite/back/ported/androidx/collection/SimpleArrayMap;-><init>()V

    iput-object v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;->mDelayedCallbackStartTime:Ldev/pixelsuite/back/ported/androidx/collection/SimpleArrayMap;

    .line 77
    new-instance v0, Ljava/util/ArrayList;

    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    iput-object v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;->mAnimationCallbacks:Ljava/util/ArrayList;

    .line 79
    new-instance v0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$AnimationCallbackDispatcher;

    invoke-direct {v0, p0}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$AnimationCallbackDispatcher;-><init>(Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;)V

    iput-object v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;->mCallbackDispatcher:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$AnimationCallbackDispatcher;

    const-wide/16 v0, 0x0

    .line 83
    iput-wide v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;->mCurrentFrameTime:J

    const/4 v0, 0x0

    .line 85
    iput-boolean v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;->mListDirty:Z

    return-void
.end method

.method private cleanUpList()V
    .registers 3

    .line 183
    iget-boolean v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;->mListDirty:Z

    if-eqz v0, :cond_21

    .line 184
    iget-object v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;->mAnimationCallbacks:Ljava/util/ArrayList;

    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    move-result v0

    add-int/lit8 v0, v0, -0x1

    :goto_c
    if-ltz v0, :cond_1e

    .line 185
    iget-object v1, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;->mAnimationCallbacks:Ljava/util/ArrayList;

    invoke-virtual {v1, v0}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v1

    if-nez v1, :cond_1b

    .line 186
    iget-object v1, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;->mAnimationCallbacks:Ljava/util/ArrayList;

    invoke-virtual {v1, v0}, Ljava/util/ArrayList;->remove(I)Ljava/lang/Object;

    :cond_1b
    add-int/lit8 v0, v0, -0x1

    goto :goto_c

    :cond_1e
    const/4 v0, 0x0

    .line 189
    iput-boolean v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;->mListDirty:Z

    :cond_21
    return-void
.end method

.method public static getInstance()Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;
    .registers 2

    .line 88
    sget-object v0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;->sAnimatorHandler:Ljava/lang/ThreadLocal;

    invoke-virtual {v0}, Ljava/lang/ThreadLocal;->get()Ljava/lang/Object;

    move-result-object v0

    if-nez v0, :cond_12

    .line 89
    sget-object v0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;->sAnimatorHandler:Ljava/lang/ThreadLocal;

    new-instance v1, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;

    invoke-direct {v1}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;-><init>()V

    invoke-virtual {v0, v1}, Ljava/lang/ThreadLocal;->set(Ljava/lang/Object;)V

    .line 91
    :cond_12
    sget-object v0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;->sAnimatorHandler:Ljava/lang/ThreadLocal;

    invoke-virtual {v0}, Ljava/lang/ThreadLocal;->get()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;

    return-object v0
.end method

.method private isCallbackDue(Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$AnimationFrameCallback;J)Z
    .registers 8

    .line 171
    iget-object v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;->mDelayedCallbackStartTime:Ldev/pixelsuite/back/ported/androidx/collection/SimpleArrayMap;

    invoke-virtual {v0, p1}, Ldev/pixelsuite/back/ported/androidx/collection/SimpleArrayMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/lang/Long;

    const/4 v1, 0x1

    if-nez v0, :cond_c

    return v1

    .line 175
    :cond_c
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    move-result-wide v2

    cmp-long p2, v2, p2

    if-gez p2, :cond_1a

    .line 176
    iget-object p0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;->mDelayedCallbackStartTime:Ldev/pixelsuite/back/ported/androidx/collection/SimpleArrayMap;

    invoke-virtual {p0, p1}, Ldev/pixelsuite/back/ported/androidx/collection/SimpleArrayMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    return v1

    :cond_1a
    const/4 p0, 0x0

    return p0
.end method


# virtual methods
.method public addAnimationFrameCallback(Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$AnimationFrameCallback;J)V
    .registers 6

    .line 125
    iget-object v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;->mAnimationCallbacks:Ljava/util/ArrayList;

    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    move-result v0

    if-nez v0, :cond_f

    .line 126
    invoke-virtual {p0}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;->getProvider()Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$AnimationFrameCallbackProvider;

    move-result-object v0

    invoke-virtual {v0}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$AnimationFrameCallbackProvider;->postFrameCallback()V

    .line 128
    :cond_f
    iget-object v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;->mAnimationCallbacks:Ljava/util/ArrayList;

    invoke-virtual {v0, p1}, Ljava/util/ArrayList;->contains(Ljava/lang/Object;)Z

    move-result v0

    if-nez v0, :cond_1c

    .line 129
    iget-object v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;->mAnimationCallbacks:Ljava/util/ArrayList;

    invoke-virtual {v0, p1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    :cond_1c
    const-wide/16 v0, 0x0

    cmp-long v0, p2, v0

    if-lez v0, :cond_30

    .line 133
    iget-object p0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;->mDelayedCallbackStartTime:Ldev/pixelsuite/back/ported/androidx/collection/SimpleArrayMap;

    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    move-result-wide v0

    add-long/2addr v0, p2

    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object p2

    invoke-virtual {p0, p1, p2}, Ldev/pixelsuite/back/ported/androidx/collection/SimpleArrayMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    :cond_30
    return-void
.end method

.method doAnimationFrame(J)V
    .registers 8

    .line 151
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    move-result-wide v0

    const/4 v2, 0x0

    .line 152
    :goto_5
    iget-object v3, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;->mAnimationCallbacks:Ljava/util/ArrayList;

    invoke-virtual {v3}, Ljava/util/ArrayList;->size()I

    move-result v3

    if-ge v2, v3, :cond_24

    .line 153
    iget-object v3, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;->mAnimationCallbacks:Ljava/util/ArrayList;

    invoke-virtual {v3, v2}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$AnimationFrameCallback;

    if-nez v3, :cond_18

    goto :goto_21

    .line 157
    :cond_18
    invoke-direct {p0, v3, v0, v1}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;->isCallbackDue(Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$AnimationFrameCallback;J)Z

    move-result v4

    if-eqz v4, :cond_21

    .line 158
    invoke-interface {v3, p1, p2}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$AnimationFrameCallback;->doAnimationFrame(J)Z

    :cond_21
    :goto_21
    add-int/lit8 v2, v2, 0x1

    goto :goto_5

    .line 161
    :cond_24
    invoke-direct {p0}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;->cleanUpList()V

    return-void
.end method

.method getProvider()Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$AnimationFrameCallbackProvider;
    .registers 3

    .line 111
    iget-object v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;->mProvider:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$AnimationFrameCallbackProvider;

    if-nez v0, :cond_1d

    .line 112
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v1, 0x10

    if-lt v0, v1, :cond_14

    .line 113
    new-instance v0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$FrameCallbackProvider16;

    iget-object v1, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;->mCallbackDispatcher:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$AnimationCallbackDispatcher;

    invoke-direct {v0, v1}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$FrameCallbackProvider16;-><init>(Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$AnimationCallbackDispatcher;)V

    iput-object v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;->mProvider:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$AnimationFrameCallbackProvider;

    goto :goto_1d

    .line 115
    :cond_14
    new-instance v0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$FrameCallbackProvider14;

    iget-object v1, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;->mCallbackDispatcher:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$AnimationCallbackDispatcher;

    invoke-direct {v0, v1}, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$FrameCallbackProvider14;-><init>(Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$AnimationCallbackDispatcher;)V

    iput-object v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;->mProvider:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$AnimationFrameCallbackProvider;

    .line 118
    :cond_1d
    :goto_1d
    iget-object p0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;->mProvider:Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$AnimationFrameCallbackProvider;

    return-object p0
.end method

.method public removeCallback(Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler$AnimationFrameCallback;)V
    .registers 4

    .line 141
    iget-object v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;->mDelayedCallbackStartTime:Ldev/pixelsuite/back/ported/androidx/collection/SimpleArrayMap;

    invoke-virtual {v0, p1}, Ldev/pixelsuite/back/ported/androidx/collection/SimpleArrayMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 142
    iget-object v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;->mAnimationCallbacks:Ljava/util/ArrayList;

    invoke-virtual {v0, p1}, Ljava/util/ArrayList;->indexOf(Ljava/lang/Object;)I

    move-result p1

    if-ltz p1, :cond_16

    .line 144
    iget-object v0, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;->mAnimationCallbacks:Ljava/util/ArrayList;

    const/4 v1, 0x0

    invoke-virtual {v0, p1, v1}, Ljava/util/ArrayList;->set(ILjava/lang/Object;)Ljava/lang/Object;

    const/4 p1, 0x1

    .line 145
    iput-boolean p1, p0, Ldev/pixelsuite/back/ported/androidx/dynamicanimation/animation/AnimationHandler;->mListDirty:Z

    :cond_16
    return-void
.end method
