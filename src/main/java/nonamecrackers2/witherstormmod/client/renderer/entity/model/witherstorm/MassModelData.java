package nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * Builds the huge phase 4+ body meshes from text files in assets/witherstormmod/mass_models.
 * The files were recorded from the original classes by tools/mass_extractor, because those classes
 * are too large for decompilers. Format: "P name x y z" starts a part, and every other line is one
 * cube: u v x y z w h d deformation texScaleU texScaleV.
 */
public final class MassModelData {
   private MassModelData() {
   }

   public static void createBodyModel(PartDefinition root, String name) {
      String path = "/assets/witherstormmod/mass_models/" + name + ".txt";
      try (InputStream in = MassModelData.class.getResourceAsStream(path)) {
         if (in == null) throw new IllegalStateException("Missing mass model data " + path);
         BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
         String partName = null;
         PartPose pose = PartPose.ZERO;
         CubeListBuilder builder = null;
         String line;
         while ((line = reader.readLine()) != null) {
            if (line.isEmpty()) continue;
            String[] t = line.split(" ");
            if (t[0].equals("P")) {
               if (partName != null) root.addOrReplaceChild(partName, builder, pose);
               partName = t[1];
               pose = PartPose.offset(Float.parseFloat(t[2]), Float.parseFloat(t[3]), Float.parseFloat(t[4]));
               builder = CubeListBuilder.create();
            } else {
               builder.texOffs(Integer.parseInt(t[0]), Integer.parseInt(t[1])).addBox(
                  Float.parseFloat(t[2]), Float.parseFloat(t[3]), Float.parseFloat(t[4]),
                  Float.parseFloat(t[5]), Float.parseFloat(t[6]), Float.parseFloat(t[7]),
                  new CubeDeformation(Float.parseFloat(t[8])), Float.parseFloat(t[9]), Float.parseFloat(t[10]));
            }
         }
         if (partName != null) root.addOrReplaceChild(partName, builder, pose);
      } catch (IOException e) {
         throw new UncheckedIOException(e);
      }
   }
}
