import javax.tools.*;
import com.sun.source.util.JavacTask;
import java.io.*;
import java.nio.file.*;
import java.util.*;
public class ParseSources {
    public static void main(String[] args) throws Exception {
        List<File> files=new ArrayList<>();
        try(var stream=Files.walk(Path.of(args[0]))){stream.filter(p->p.toString().endsWith(".java")).forEach(p->files.add(p.toFile()));}
        var compiler=ToolProvider.getSystemJavaCompiler();var diag=new DiagnosticCollector<JavaFileObject>();
        try(var fm=compiler.getStandardFileManager(diag,null,null)){
            var task=(JavacTask)compiler.getTask(null,fm,diag,List.of("--release","17","-proc:none"),null,fm.getJavaFileObjectsFromFiles(files));
            task.parse();
            for(var d:diag.getDiagnostics())if(d.getKind()==Diagnostic.Kind.ERROR)throw new IllegalStateException(d.toString());
            System.out.println("Java syntax parsed: "+files.size()+" files");
        }
    }
}
