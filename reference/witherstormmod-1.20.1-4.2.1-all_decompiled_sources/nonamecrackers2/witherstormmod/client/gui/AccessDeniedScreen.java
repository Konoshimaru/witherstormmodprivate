/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.gui;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import nonamecrackers2.witherstormmod.client.util.Contributors;

@Deprecated
public class AccessDeniedScreen
extends Screen {
    private static final Component TITLE = Component.m_237113_("Whoops!").m_130948_(Style.f_131099_.m_131136_(Boolean.valueOf(true)));
    private static final Component DESCRIPTION = Component.m_237113_("Looks like you do not have access to this build of Cracker's Wither Storm Mod. This is an in-development build exclusive for BETA testers, patrons, etc. The content in this in-development build will be made available freely to the public when it is deemed to be finished.");
    private static final Component PATREON = Component.m_237113_("If you're a nonamecrackers2 patron, open the link below and sign in with your Patreon account to gain access.");
    private static final Component NOTE = Component.m_237113_("NOTE: The Minecraft account used to launch this game will be associated with your Patreon account.").m_130940_(ChatFormatting.DARK_GRAY);
    private static final Component ERROR = Component.m_237113_("Something went wrong while authenticating! Please check your internet connection. If the problem persists, please notify nonamecrackers2 and provide the latest.log file.");
    private Button openLink;
    private Button refresh;
    private Contributors.Result access;
    @Nullable
    private CompletableFuture<Contributors.Result> resultGetter;

    public AccessDeniedScreen(Contributors.Result access) {
        super(Component.m_237119_());
        this.access = access;
    }

    protected void m_7856_() {
        this.openLink = Button.m_253074_(Component.m_237113_("Open Link"), this::lambda$init$1).m_252780_(100).m_252794_(this.f_96543_ / 2 - 120, 210).m_253136_();
        this.refresh = Button.m_253074_(Component.m_237113_("Refresh"), this::lambda$init$2).m_252780_(100).m_252794_(this.f_96543_ / 2 + 20, 210).m_253136_();
        if (this.access != Contributors.Result.ERROR) {
            this.m_142416_(this.openLink);
        } else {
            this.refresh.m_252865_(this.f_96543_ / 2 - this.refresh.m_5711_() / 2);
        }
        this.m_142416_(this.refresh);
    }

    public void m_88315_(GuiGraphics stack, int mouseX, int mouseY, float partialTicks) {
        this.m_280273_(stack);
        int y = this.f_96544_ / 8;
        stack.m_280653_(this.f_96547_, TITLE, this.f_96543_ / 2, y, -1);
        if (this.access != Contributors.Result.ERROR) {
            y = AccessDeniedScreen.drawSplitText(stack, this.f_96547_, DESCRIPTION, this.f_96543_ - 50, this.f_96543_ / 2, y + 30, -1);
            y = AccessDeniedScreen.drawSplitText(stack, this.f_96547_, PATREON, this.f_96543_ - 50, this.f_96543_ / 2, y + 20, -1);
            y = AccessDeniedScreen.drawSplitText(stack, this.f_96547_, NOTE, this.f_96543_ - 50, this.f_96543_ / 2, y + 20, -1);
            this.openLink.m_253211_(y + this.openLink.m_93694_() + 10);
        } else {
            y = AccessDeniedScreen.drawSplitText(stack, this.f_96547_, ERROR, this.f_96543_ - 50, this.f_96543_ / 2, y + 30, -1);
        }
        this.refresh.m_253211_(y + this.openLink.m_93694_() + 10);
        super.m_88315_(stack, mouseX, mouseY, partialTicks);
    }

    private static int drawSplitText(GuiGraphics stack, Font font, Component text, int width, int x, int y, int color) {
        List<FormattedCharSequence> desc = (List<FormattedCharSequence>)(List)font.m_92923_(text, width);
        int lastY = y;
        int i = 0;
        while (true) {
            if (i >= desc.size()) break;
            FormattedCharSequence line = (FormattedCharSequence)desc.get(i);
            Objects.requireNonNull(font);
            lastY = y + i * (9 + 2);
            stack.m_280364_(font, line, x, lastY, color);
            i++;
        }
        return lastY;
    }

    public void m_86600_() {
        this.f_96541_.m_91397_().m_120183_();
        this.f_96541_.m_91106_().m_120389_(false);
        if (this.resultGetter != null) {
            if (this.resultGetter.isDone()) {
                try {
                    this.access = (Contributors.Result)this.resultGetter.get();
                    if (!this.access.canLaunchGame()) {
                        this.m_267719_();
                    } else {
                        this.m_7379_();
                    }
                }
                catch (InterruptedException | ExecutionException e1) {
                }
                this.resultGetter = null;
            }
        }
    }

    public boolean m_6913_() {
        return false;
    }

    public void refresh() {
        this.refresh.f_93623_ = false;
        this.openLink.f_93623_ = false;
        if (this.resultGetter == null) {
            this.resultGetter = CompletableFuture.supplyAsync(this::lambda$refresh$3);
        }
    }
}
