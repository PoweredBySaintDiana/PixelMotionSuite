.class final Ldev/pixelsuite/status/ported/ThemedBatteryDrawable$sam$java_lang_Runnable$0;
.super Ljava/lang/Object;
.source "ThemedBatteryDrawable.kt"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic function:Ldev/pixelsuite/status/LegacyGraphics$Function0;


# direct methods
.method constructor <init>(Ldev/pixelsuite/status/LegacyGraphics$Function0;)V
    .registers 2

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ldev/pixelsuite/status/ported/ThemedBatteryDrawable$sam$java_lang_Runnable$0;->function:Ldev/pixelsuite/status/LegacyGraphics$Function0;

    return-void
.end method


# virtual methods
.method public final synthetic run()V
    .registers 2

    iget-object p0, p0, Ldev/pixelsuite/status/ported/ThemedBatteryDrawable$sam$java_lang_Runnable$0;->function:Ldev/pixelsuite/status/LegacyGraphics$Function0;

    invoke-interface {p0}, Ldev/pixelsuite/status/LegacyGraphics$Function0;->invoke()Ljava/lang/Object;

    move-result-object p0

    const-string v0, "invoke(...)"

    invoke-static {p0, v0}, Ldev/pixelsuite/status/LegacyGraphics$Checks;->checkExpressionValueIsNotNull(Ljava/lang/Object;Ljava/lang/String;)V

    return-void
.end method
