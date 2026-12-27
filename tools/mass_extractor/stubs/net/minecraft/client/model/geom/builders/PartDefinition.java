package net.minecraft.client.model.geom.builders;
import java.util.*;
import net.minecraft.client.model.geom.PartPose;
public class PartDefinition {
   public final List<String> out = new ArrayList<>();
   public PartDefinition m_171599_(String name, CubeListBuilder b, PartPose p) { // addOrReplaceChild
      out.add("P " + name + " " + p.x + " " + p.y + " " + p.z);
      out.addAll(b.cubes);
      return this;
   }
}
