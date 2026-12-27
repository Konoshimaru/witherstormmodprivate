package nonamecrackers2.witherstormmod.client.model;

import net.minecraft.client.model.CowModel;
import net.minecraft.client.model.geom.ModelPart;
import nonamecrackers2.witherstormmod.common.entity.SickenedMushroomCow;

/** Vanilla mooshroom geometry with the animated parts exposed for the tainted mushroom layer. */
public final class SickenedMushroomCowModel extends CowModel<SickenedMushroomCow> {
   public SickenedMushroomCowModel(ModelPart root) {
      super(root);
   }

   public ModelPart bodyPart() {
      return this.body;
   }

   public ModelPart headPart() {
      return this.head;
   }
}
