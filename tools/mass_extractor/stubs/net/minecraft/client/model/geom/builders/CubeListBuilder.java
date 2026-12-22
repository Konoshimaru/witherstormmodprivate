package net.minecraft.client.model.geom.builders;
import java.util.*;
/** Recorder stub. Method names are the 1.20.1 SRG names the original classes call. */
public class CubeListBuilder {
   public final List<String> cubes = new ArrayList<>();
   private int u, v;
   public static CubeListBuilder m_171558_() { return new CubeListBuilder(); }                 // create()
   public CubeListBuilder m_171514_(int u, int v) { this.u = u; this.v = v; return this; }      // texOffs(u, v)
   public CubeListBuilder m_171496_(float x, float y, float z, float w, float h, float d, CubeDeformation def, float su, float sv) { // addBox(...)
      cubes.add(u + " " + v + " " + x + " " + y + " " + z + " " + w + " " + h + " " + d + " " + def.v + " " + su + " " + sv);
      return this;
   }
}
