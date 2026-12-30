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
 * Builds the original low-resolution phase 4+ body meshes from data extracted
 * from the bundled 4.2.1 reference. Cube UV scale, part rotations and mirror
 * state are preserved in the resource records.
 */
public final class LowResMassModelData {
   private LowResMassModelData() {
   }

   public static void createBodyModel(PartDefinition root, String name) {
      String path = "/assets/witherstormmod/lowres_mass_models/" + name + ".txt";
      try (InputStream input = LowResMassModelData.class.getResourceAsStream(path)) {
         if (input == null) {
            throw new IllegalStateException("Missing low-resolution mass model data " + path);
         }

         PartDefinition lowResMass = null;
         String partName = null;
         PartPose pose = PartPose.ZERO;
         CubeListBuilder builder = null;
         boolean rootPart = false;

         try (BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
               if (line.isBlank()) {
                  continue;
               }

               String[] values = line.trim().split("\\s+");
               if (values[0].equals("R") || values[0].equals("P")) {
                  if (builder != null) {
                     if (rootPart) {
                        lowResMass = root.addOrReplaceChild(partName, builder, pose);
                     } else {
                        if (lowResMass == null) {
                           throw new IllegalStateException("Low-resolution model child appears before root: " + path);
                        }
                        lowResMass.addOrReplaceChild(partName, builder, pose);
                     }
                  }

                  if (values.length != 8) {
                     throw new IllegalStateException("Invalid low-resolution model part header in " + path + ": " + line);
                  }
                  rootPart = values[0].equals("R");
                  partName = values[1];
                  float x = Float.parseFloat(values[2]);
                  float y = Float.parseFloat(values[3]);
                  float z = Float.parseFloat(values[4]);
                  float xRot = Float.parseFloat(values[5]);
                  float yRot = Float.parseFloat(values[6]);
                  float zRot = Float.parseFloat(values[7]);
                  pose = xRot == 0.0F && yRot == 0.0F && zRot == 0.0F
                     ? PartPose.offset(x, y, z)
                     : PartPose.offsetAndRotation(x, y, z, xRot, yRot, zRot);
                  builder = CubeListBuilder.create();
               } else {
                  if (builder == null || values.length != 12) {
                     throw new IllegalStateException("Invalid low-resolution model cube in " + path + ": " + line);
                  }
                  int textureU = Integer.parseInt(values[0]);
                  int textureV = Integer.parseInt(values[1]);
                  float x = Float.parseFloat(values[2]);
                  float y = Float.parseFloat(values[3]);
                  float z = Float.parseFloat(values[4]);
                  float width = Float.parseFloat(values[5]);
                  float height = Float.parseFloat(values[6]);
                  float depth = Float.parseFloat(values[7]);
                  float deformation = Float.parseFloat(values[8]);
                  float textureScaleU = Float.parseFloat(values[9]);
                  float textureScaleV = Float.parseFloat(values[10]);
                  boolean mirror = values[11].equals("1");
                  builder.texOffs(textureU, textureV)
                     .mirror(mirror)
                     .addBox(x, y, z, width, height, depth,
                        new CubeDeformation(deformation), textureScaleU, textureScaleV);
               }
            }
         }

         if (builder != null) {
            if (rootPart) {
               lowResMass = root.addOrReplaceChild(partName, builder, pose);
            } else {
               if (lowResMass == null) {
                  throw new IllegalStateException("Low-resolution model is missing its root: " + path);
               }
               lowResMass.addOrReplaceChild(partName, builder, pose);
            }
         }
         if (lowResMass == null) {
            throw new IllegalStateException("Low-resolution model is missing its root: " + path);
         }
      } catch (IOException e) {
         throw new UncheckedIOException(e);
      }
   }
}
