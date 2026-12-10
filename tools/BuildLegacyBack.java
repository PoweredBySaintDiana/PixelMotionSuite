import java.io.File;
import java.nio.file.*;
import brut.androlib.smali.SmaliBuilder;
import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.writer.builder.DexBuilder;
import com.android.tools.smali.dexlib2.writer.io.FileDataStore;

/** Assemble the relocated, otherwise unchanged Android 10 APK classes. */
public final class BuildLegacyBack {
 public static void main(String[] args) throws Exception {
  DexBuilder dex = new DexBuilder(new Opcodes(29));
  SmaliBuilder builder = new SmaliBuilder(29);
  try (java.util.stream.Stream<Path> paths = Files.walk(Paths.get(args[0]))) {
   for (Path path : (Iterable<Path>) paths.filter(p -> p.toString().endsWith(".smali"))::iterator)
    if (!builder.buildFile(path.toFile(), dex)) throw new IllegalStateException("Invalid smali: " + path);
  }
  dex.writeTo(new FileDataStore(new File(args[1])));
 }
}
