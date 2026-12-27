/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.event;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEffects;

public class RenderWitherSicknessOverlay {
    private static final ResourceLocation WITHER_SICKNESS_ICONS = new ResourceLocation("witherstormmod", "textures/gui/wither_sickness.png");
    private final RandomSource random = RandomSource.m_216327_();
    private int lastHealth;
    private int displayHealth;
    private long lastHealthTime;
    private long healthBlinkTime;

    @SubscribeEvent
    public void renderOverlay(RenderGuiOverlayEvent.Pre event) {
        Minecraft mc = Minecraft.m_91087_();
        ForgeGui gui = (ForgeGui)mc.f_91065_;
        if (event.getOverlay() == VanillaGuiOverlay.PLAYER_HEALTH.type()) {
            if (!mc.f_91066_.f_92062_) {
                if (gui.shouldDrawSurvivalElements()) {
                    LocalPlayer player = mc.f_91074_;
                    if (player.m_21023_((MobEffect)WitherStormModEffects.WITHER_SICKNESS.get())) {
                        gui.setupOverlayRenderState(true, false);
                        int width = event.getWindow().m_85445_();
                        int height = event.getWindow().m_85446_();
                        event.setCanceled(true);
                        RenderSystem.enableBlend();
                        int health = Mth.m_14167_(player.m_21223_());
                        int tickCount = gui.m_93079_();
                        boolean highlight = !(this.healthBlinkTime <= (long)tickCount) && (!((this.healthBlinkTime - (long)tickCount) / 3L % 2L != 1L));
                        if (health < this.lastHealth && player.f_19802_ > 0) {
                            this.lastHealthTime = Util.m_137550_();
                            this.healthBlinkTime = (long)(tickCount + 20);
                        } else {
                            if (health > this.lastHealth) {
                                if (player.f_19802_ > 0) {
                                    this.lastHealthTime = Util.m_137550_();
                                    this.healthBlinkTime = (long)(tickCount + 10);
                                }
                            }
                        }
                        if (Util.m_137550_() - this.lastHealthTime > 1000L) {
                            this.lastHealth = health;
                            this.displayHealth = health;
                            this.lastHealthTime = Util.m_137550_();
                        }
                        this.lastHealth = health;
                        int healthLast = this.displayHealth;
                        AttributeInstance maxHealth = player.m_21051_(Attributes.f_22276_);
                        float healthMax = (float)maxHealth.m_22135_();
                        int absorbtion = Mth.m_14167_(player.m_6103_());
                        int healthRows = Mth.m_14167_((healthMax + (float)absorbtion) / 2f / 10f);
                        int rowHeight = Math.max(10 - (healthRows - 2), 3);
                        this.random.m_188584_((long)(tickCount * 312871));
                        int left = width / 2 - 91;
                        int top = height - gui.leftHeight;
                        gui.leftHeight = gui.leftHeight + healthRows * rowHeight;
                        if (rowHeight != 10) {
                            gui.leftHeight = gui.leftHeight + (10 - rowHeight);
                        }
                        int regen = -1;
                        if (player.m_21023_(MobEffects.f_19605_)) {
                            regen = tickCount % Mth.m_14167_(healthMax + 5f);
                        }
                        int TOP = player.m_9236_().m_6106_().m_5466_() ? 9 : 0;
                        int BACKGROUND = highlight ? 25 : 16;
                        int margin = 34;
                        float absorbtionRemaining = (float)absorbtion;
                        int i = Mth.m_14167_((healthMax + (float)absorbtion) / 2f) - 1;
                        while (i >= 0) {
                            int row = Mth.m_14167_((float)(i + 1) / 10f) - 1;
                            int x = left + i % 10 * 8;
                            int y = top - row * rowHeight;
                            if (health <= 4) {
                                y = y + this.random.m_188503_(2);
                            }
                            if (i == regen) {
                                y += -2;
                            }
                            event.getGuiGraphics().m_280218_(WITHER_SICKNESS_ICONS, x, y, BACKGROUND, TOP, 9, 9);
                            if (highlight) {
                                if (i * 2 + 1 < healthLast) {
                                    event.getGuiGraphics().m_280218_(WITHER_SICKNESS_ICONS, x, y, margin, TOP, 9, 9);
                                } else {
                                    if (i * 2 + 1 == healthLast) {
                                        event.getGuiGraphics().m_280218_(WITHER_SICKNESS_ICONS, x, y, margin + 9, TOP, 9, 9);
                                    }
                                }
                            }
                            if (absorbtionRemaining > 0f) {
                                if (absorbtionRemaining == (float)absorbtion) {
                                    if ((float)absorbtion % 2f == 1f) {
                                        event.getGuiGraphics().m_280218_(WITHER_SICKNESS_ICONS, x, y, margin + 9, TOP, 9, 9);
                                        absorbtionRemaining = absorbtionRemaining - 1f;
                                        i--;
                                        continue;
                                    }
                                }
                                event.getGuiGraphics().m_280218_(WITHER_SICKNESS_ICONS, x, y, margin, TOP, 9, 9);
                                absorbtionRemaining = absorbtionRemaining - 2f;
                                i--;
                                continue;
                            }
                            if (i * 2 + 1 < health) {
                                event.getGuiGraphics().m_280218_(WITHER_SICKNESS_ICONS, x, y, margin, TOP, 9, 9);
                                i--;
                                continue;
                            }
                            if (i * 2 + 1 != health) {
                                i--;
                                continue;
                            }
                            event.getGuiGraphics().m_280218_(WITHER_SICKNESS_ICONS, x, y, margin + 9, TOP, 9, 9);
                            i--;
                        }
                        RenderSystem.disableBlend();
                    }
                }
            }
        }
    }
}
