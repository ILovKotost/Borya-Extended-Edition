import java.nio.file.Path;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;
import java.util.zip.ZipEntry;
import java.nio.file.Files;
import net.fabricmc.loader.impl.lib.accesswidener.AccessWidener;
import net.fabricmc.loader.impl.lib.accesswidener.AccessWidenerClassVisitor;
import net.fabricmc.loader.impl.lib.accesswidener.AccessWidenerReader;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;

class WidenForCompile {
    public static void main(String[] args) throws Exception {
        AccessWidener widener = new AccessWidener();
        try (ZipFile fabric = new ZipFile(args[1])) {
            var entry = fabric.getEntry("fabric-transitive-access-wideners-v1.accesswidener");
            new AccessWidenerReader(widener).read(fabric.getInputStream(entry).readAllBytes(), "intermediary");
        }
        try (ZipFile game = new ZipFile(args[0]);
                ZipOutputStream out = new ZipOutputStream(Files.newOutputStream(Path.of(args[2])))) {
            for (String name : widener.getTargets().stream().sorted().toList()) {
                String path = name.replace('.', '/') + ".class";
                var entry = game.getEntry(path);
                if (entry == null) continue;
                var reader = new ClassReader(game.getInputStream(entry).readAllBytes());
                var writer = new ClassWriter(0);
                reader.accept(AccessWidenerClassVisitor.createClassVisitor(Opcodes.ASM9, writer, widener), 0);
                out.putNextEntry(new ZipEntry(path));
                out.write(writer.toByteArray());
                out.closeEntry();
            }
        }
    }
}
