import java.io.*;
import java.nio.file.*;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Usage: java Extract <fully.qualified.Class> <float param> <outfile> */
public class Extract {
   public static void main(String[] a) throws Exception {
      Class<?> c = Class.forName(a[0]);
      PartDefinition root = new PartDefinition();
      c.getMethod("createBodyModel", PartDefinition.class, float.class).invoke(null, root, Float.parseFloat(a[1]));
      Files.write(Paths.get(a[2]), root.out);
      System.out.println(a[0] + " -> " + root.out.size() + " lines");
   }
}
