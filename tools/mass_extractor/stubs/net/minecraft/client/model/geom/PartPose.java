package net.minecraft.client.model.geom;
public class PartPose {
   public final float x, y, z;
   private PartPose(float x, float y, float z) { this.x = x; this.y = y; this.z = z; }
   public static PartPose m_171419_(float x, float y, float z) { return new PartPose(x, y, z); } // offset(x, y, z)
}
