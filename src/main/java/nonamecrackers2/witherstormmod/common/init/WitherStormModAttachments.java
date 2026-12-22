package nonamecrackers2.witherstormmod.common.init;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Persistent, client-synchronised state used by the Wither Sickness tracker. */
public final class WitherStormModAttachments {
   public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
      DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, "witherstormmod");

   public static final DeferredHolder<AttachmentType<?>, AttachmentType<CompoundTag>> WITHER_SICKNESS_TRACKER =
      ATTACHMENTS.register("wither_sickness_tracker", () ->
         AttachmentType.<CompoundTag>builder(() -> new CompoundTag())
            .serialize(CompoundTag.CODEC)
            .copyOnDeath()
            .sync(ByteBufCodecs.COMPOUND_TAG)
            .build());

   private WitherStormModAttachments() {
   }
}
