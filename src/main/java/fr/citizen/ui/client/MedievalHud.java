package fr.citizen.ui.client;

import com.mojang.blaze3d.systems.RenderSystem;
import fr.citizen.ui.CitizenInterface;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

import java.util.Set;

import static fr.citizen.ui.client.HudDraw.*;

/**
 * HUD médiéval (obligatoire, pas de retour au HUD classique) : remplace la barre d'objets, la vie, la faim, l'armure, l'air,
 * l'expérience, le saut à cheval, la vie de la monture et le nom de l'objet tenu.
 *
 * Disposition (du bas vers le haut, centré) :
 *   barre d'objets en bois et or  →  bande d'XP + médaillon du niveau
 *   →  vie (gauche) / faim ou monture (droite)  →  armure (gauche) / air (droite)
 */
public final class MedievalHud {
    public static final ResourceLocation LAYER_ID =
            ResourceLocation.fromNamespaceAndPath(CitizenInterface.MOD_ID, "hud_medieval");

    /** Calques vanilla remplacés quand le HUD médiéval est actif. */
    private static final Set<ResourceLocation> REPLACED = Set.of(
            VanillaGuiLayers.HOTBAR,
            VanillaGuiLayers.PLAYER_HEALTH,
            VanillaGuiLayers.ARMOR_LEVEL,
            VanillaGuiLayers.FOOD_LEVEL,
            VanillaGuiLayers.VEHICLE_HEALTH,
            VanillaGuiLayers.AIR_LEVEL,
            VanillaGuiLayers.EXPERIENCE_BAR,
            VanillaGuiLayers.EXPERIENCE_LEVEL,
            VanillaGuiLayers.JUMP_METER,
            VanillaGuiLayers.SELECTED_ITEM_NAME);

    // Icônes vanilla (atlas des sprites du HUD 1.21.1)
    private static final ResourceLocation HEART = mc("hud/heart/full");
    private static final ResourceLocation HEART_POISON = mc("hud/heart/poisoned_full");
    private static final ResourceLocation HEART_WITHER = mc("hud/heart/withered_full");
    private static final ResourceLocation HEART_FROZEN = mc("hud/heart/frozen_full");
    private static final ResourceLocation HEART_MOUNT = mc("hud/heart/vehicle_full");
    private static final ResourceLocation FOOD = mc("hud/food_full");
    private static final ResourceLocation FOOD_HUNGER = mc("hud/food_full_hunger");
    private static final ResourceLocation ARMOR = mc("hud/armor_full");
    private static final ResourceLocation AIR = mc("hud/air");

    private static final int SLOT = 20;
    /** Citizen Nutrition remplace la faim de Minecraft : sa barre n'est plus affichée. */
    private static final boolean NUTRITION = net.neoforged.fml.ModList.get().isLoaded("citizennutrition");
    private static final int HOTBAR_W = 9 * SLOT + 4; // 184
    private static final int HOTBAR_H = SLOT + 4;     // 24

    // État de la traînée de dégâts
    private static float lastHp = -1, ghostHp = -1;
    private static long lastHitMs, lastFrameMs;

    // Nom de l'objet sélectionné
    private static int highlightTicks;
    private static ItemStack lastSelected = ItemStack.EMPTY;

    private MedievalHud() {}

    private static ResourceLocation mc(String path) {
        return ResourceLocation.withDefaultNamespace(path);
    }

    private static boolean active() {
        Minecraft mc = Minecraft.getInstance();
        return mc.player != null
                && mc.gameMode != null
                && mc.gameMode.getPlayerMode() != GameType.SPECTATOR;
    }

    // ---------------------------------------------------------------- événements

    public static void onRenderLayerPre(RenderGuiLayerEvent.Pre event) {
        if (REPLACED.contains(event.getName()) && active()) {
            event.setCanceled(true);
        }
    }

    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        Player p = mc.player;
        if (p == null) return;
        ItemStack st = p.getInventory().getSelected();
        if (st.isEmpty()) {
            highlightTicks = 0;
        } else if (!lastSelected.isEmpty() && st.getItem() == lastSelected.getItem()
                && st.getHoverName().equals(lastSelected.getHoverName())) {
            if (highlightTicks > 0) highlightTicks--;
        } else {
            highlightTicks = (int) (40.0 * mc.options.notificationDisplayTime().get());
        }
        lastSelected = st.copy();
    }

    // ---------------------------------------------------------------- rendu

    public static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (!active() || mc.options.hideGui) return;
        LocalPlayer player = mc.player;
        Font font = mc.font;
        int w = g.guiWidth(), h = g.guiHeight();
        int cx = w / 2;
        int left = cx - HOTBAR_W / 2, right = cx + HOTBAR_W / 2;
        long now = Util.getMillis();

        RenderSystem.enableBlend();

        // 1. Barre d'objets
        drawHotbar(g, mc, player, font, cx, h);

        int stackTop = h - HOTBAR_H; // haut de ce qui est déjà dessiné

        // 2. Bande d'XP (ou charge du saut à cheval)
        boolean jumping = player.jumpableVehicle() != null;
        if (mc.gameMode.hasExperience() || jumping) {
            drawXp(g, mc, player, font, cx, left, right, h, jumping);
            stackTop = h - 38;
        }

        // 3. Jauges de survie
        if (mc.gameMode.canHurtPlayer()) {
            int barY = h - 43, barH = 9;
            int leftBarX = left + 12, leftBarW = cx - 11 - leftBarX;
            int rightBarX = cx + 11, rightBarW = right - 12 - rightBarX;

            // Vie
            drawHealth(g, font, player, left, leftBarX, barY, leftBarW, barH, now);

            // Faim, ou vie de la monture
            LivingEntity mount = player.getVehicle() instanceof LivingEntity le && le.showVehicleHealth() ? le : null;
            if (mount != null) {
                float mhp = mount.getHealth(), mmax = Math.max(1f, mount.getMaxHealth());
                bar(g, rightBarX, barY, rightBarW, barH, mhp / mmax, -1, 0xFFD0743A, 0xFF6E2A0E, OR);
                badge(g, HEART_MOUNT, right - 11, barY - 1, 9, OR);
                numbers(g, font, (int) Math.ceil(mhp) + "/" + (int) mmax, rightBarX + rightBarW / 2, barY);
            } else if (!NUTRITION) {
                var food = player.getFoodData();
                boolean hunger = player.hasEffect(MobEffects.HUNGER);
                int top = hunger ? 0xFF9BB04A : 0xFFD99A45;
                int bottom = hunger ? 0xFF4A5A1A : 0xFF7A4512;
                bar(g, rightBarX, barY, rightBarW, barH, food.getFoodLevel() / 20f, -1, top, bottom, OR);
                // Saturation : filet doré en bas de la jauge
                int satW = Math.round((rightBarW - 2) * clamp(food.getSaturationLevel() / 20f));
                if (satW > 0) g.fill(rightBarX + 1, barY + barH - 2, rightBarX + 1 + satW, barY + barH - 1, OR_CLAIR);
                badge(g, hunger ? FOOD_HUNGER : FOOD, right - 11, barY - 1, 9, OR);
                numbers(g, font, food.getFoodLevel() + "/20", rightBarX + rightBarW / 2, barY);
            }
            stackTop = barY - 1;

            // Deuxième rangée : armure (gauche), air (droite)
            int rowY = barY - 9, rowH = 6;
            int armor = player.getArmorValue();
            boolean row = false;
            if (armor > 0) {
                bar(g, leftBarX, rowY, leftBarW, rowH, armor / 20f, -1, 0xFFD5DAE2, 0xFF5B6470, OR_SOMBRE);
                badge(g, ARMOR, left - 1, rowY - 1, 7, OR_SOMBRE);
                numbers(g, font, String.valueOf(armor), leftBarX + leftBarW / 2, rowY - 1);
                row = true;
            }
            int maxAir = player.getMaxAirSupply();
            int air = Math.min(player.getAirSupply(), maxAir);
            if (mount == null && (player.isEyeInFluid(FluidTags.WATER) || air < maxAir)) {
                bar(g, rightBarX, rowY, rightBarW, rowH, Math.max(0, air) / (float) maxAir, -1,
                        0xFF9FE0FF, 0xFF2A6FB0, OR_SOMBRE);
                badge(g, AIR, right - 9, rowY - 1, 7, OR_SOMBRE);
                row = true;
            }
            if (row) stackTop = rowY - 1;
        }

        // Les mods qui empilent leurs jauges au-dessus des nôtres utilisent ces hauteurs
        int used = h - stackTop + 2;
        mc.gui.leftHeight = Math.max(mc.gui.leftHeight, used);
        mc.gui.rightHeight = Math.max(mc.gui.rightHeight, used);

        // 4. Nom de l'objet tenu, sur un ruban
        drawItemName(g, font, player, cx, stackTop - 14);

        RenderSystem.disableBlend();
    }

    // ---------------------------------------------------------------- éléments

    private static void drawHotbar(GuiGraphics g, Minecraft mc, Player player, Font font, int cx, int h) {
        int x0 = cx - HOTBAR_W / 2, y0 = h - HOTBAR_H;

        // Planche de bois cerclée d'or
        g.fill(x0 - 1, y0 - 1, x0 + HOTBAR_W + 1, h, NOIR);
        g.fill(x0, y0, x0 + HOTBAR_W, h, OR_SOMBRE);
        g.fill(x0 + 1, y0 + 1, x0 + HOTBAR_W - 1, h, BOIS);
        g.fill(x0 + 1, y0 + 1, x0 + HOTBAR_W - 1, y0 + 2, OR);

        // Ornements en losange aux deux extrémités
        ornament(g, x0 - 5, y0 + HOTBAR_H / 2);
        ornament(g, x0 + HOTBAR_W + 4, y0 + HOTBAR_H / 2);

        int selected = player.getInventory().selected;
        for (int i = 0; i < 9; i++) {
            int sx = x0 + 2 + i * SLOT, sy = y0 + 2;
            slot(g, sx, sy);
            ItemStack st = player.getInventory().items.get(i);
            if (st.isEmpty() && InterfaceConfig.ROMAN_NUMERALS.get()) {
                String r = roman(i);
                smallCentered(g, font, r, sx + SLOT / 2, sy + 7, 0.6f, 0x907A5C22);
            }
        }

        // Case sélectionnée : double cadre d'or + gemme
        int ssx = x0 + 2 + selected * SLOT, ssy = y0 + 2;
        g.fill(ssx - 1, ssy - 1, ssx + SLOT + 1, ssy, OR_CLAIR);
        g.fill(ssx - 1, ssy + SLOT, ssx + SLOT + 1, ssy + SLOT + 1, OR_CLAIR);
        g.fill(ssx - 1, ssy, ssx, ssy + SLOT, OR_CLAIR);
        g.fill(ssx + SLOT, ssy, ssx + SLOT + 1, ssy + SLOT, OR_CLAIR);
        g.fill(ssx, ssy, ssx + SLOT, ssy + 1, OR);
        g.fill(ssx, ssy + SLOT - 1, ssx + SLOT, ssy + SLOT, OR);
        g.fill(ssx, ssy, ssx + 1, ssy + SLOT, OR);
        g.fill(ssx + SLOT - 1, ssy, ssx + SLOT, ssy + SLOT, OR);
        g.fill(ssx + 2, ssy + 2, ssx + SLOT - 2, ssy + SLOT - 2, 0x406E0F0F); // lueur rouge sombre
        // Gemme rouge sertie d'or au-dessus de la case
        int gemX = ssx + SLOT / 2;
        diamond(g, gemX, y0, 3, NOIR);
        diamond(g, gemX, y0, 2, OR_CLAIR);
        g.fill(gemX, y0, gemX + 1, y0 + 1, ROUGE);

        // Objets
        int seed = 1;
        for (int i = 0; i < 9; i++) {
            ItemStack st = player.getInventory().items.get(i);
            if (st.isEmpty()) continue;
            int ix = x0 + 2 + i * SLOT + 2, iy = y0 + 2 + 2;
            g.renderItem(player, st, ix, iy, seed++);
            g.renderItemDecorations(font, st, ix, iy);
        }

        // Main secondaire
        ItemStack off = player.getOffhandItem();
        if (!off.isEmpty()) {
            boolean offLeft = player.getMainArm() == HumanoidArm.RIGHT;
            int ox = offLeft ? x0 - 12 - (SLOT + 4) : x0 + HOTBAR_W + 12;
            int oy = y0;
            g.fill(ox - 1, oy - 1, ox + SLOT + 5, h, NOIR);
            g.fill(ox, oy, ox + SLOT + 4, h, OR_SOMBRE);
            g.fill(ox + 1, oy + 1, ox + SLOT + 3, h, BOIS);
            slot(g, ox + 2, oy + 2);
            g.renderItem(player, off, ox + 4, oy + 4, seed);
            g.renderItemDecorations(font, off, ox + 4, oy + 4);
        }
    }

    private static void slot(GuiGraphics g, int sx, int sy) {
        g.fill(sx + 1, sy + 1, sx + SLOT - 1, sy + SLOT - 1, BOIS_FONCE);
        g.fill(sx + 1, sy + 1, sx + SLOT - 1, sy + 2, NOIR);              // biseau haut
        g.fill(sx + 1, sy + 1, sx + 2, sy + SLOT - 1, NOIR);              // biseau gauche
        g.fill(sx + 1, sy + SLOT - 2, sx + SLOT - 1, sy + SLOT - 1, BOIS_CLAIR); // biseau bas
        g.fill(sx + SLOT - 2, sy + 1, sx + SLOT - 1, sy + SLOT - 1, BOIS_CLAIR); // biseau droit
    }

    private static void ornament(GuiGraphics g, int cx, int cy) {
        diamond(g, cx, cy, 5, NOIR);
        diamond(g, cx, cy, 4, OR);
        diamond(g, cx, cy, 2, ROUGE);
    }

    private static void drawXp(GuiGraphics g, Minecraft mc, LocalPlayer player, Font font,
                               int cx, int left, int right, int h, boolean jumping) {
        int y = h - 31, bh = 4;
        float frac = jumping ? player.getJumpRidingScale() : player.experienceProgress;
        int top = jumping ? 0xFFB8E07A : OR_CLAIR;
        int bottom = jumping ? 0xFF4E7A1E : OR_SOMBRE;

        g.fill(left - 1, y - 1, right + 1, y + bh + 1, NOIR);
        g.fill(left, y, right, y + bh, 0xFF2A2010);
        int fw = Math.round((right - left) * clamp(frac));
        if (fw > 0) {
            g.fillGradient(left, y, left + fw, y + bh, top, bottom);
            g.fill(left, y, left + fw, y + 1, 0x60FFFFFF);
        }

        // Médaillon du niveau
        int mx = cx, my = h - 30;
        disc(g, mx, my, 8, NOIR);
        disc(g, mx, my, 7, OR);
        disc(g, mx, my, 6, OR_SOMBRE);
        disc(g, mx, my, 5, BOIS_FONCE);
        int level = player.experienceLevel;
        if (level > 0 || !jumping) {
            String s = String.valueOf(level);
            float scale = s.length() >= 3 ? 0.6f : (s.length() == 2 ? 0.8f : 1f);
            float tw = font.width(s) * scale;
            outlined(g, font, s, mx - tw / 2f + 0.5f, my - 4f * scale + 0.5f, scale, 0xFFF0D27A);
        }
    }

    private static void drawHealth(GuiGraphics g, Font font, Player player, int left,
                                   int x, int y, int w, int hgt, long now) {
        float hp = player.getHealth();
        float max = Math.max(1f, player.getMaxHealth());
        float abs = player.getAbsorptionAmount();

        // Traînée de dégâts
        long dt = lastFrameMs == 0 ? 0 : Math.min(200, now - lastFrameMs);
        lastFrameMs = now;
        if (lastHp >= 0 && hp < lastHp) lastHitMs = now;
        if (ghostHp < hp || lastHp < 0) ghostHp = hp;
        if (now - lastHitMs > 450) ghostHp = Math.max(hp, ghostHp - dt * max / 900f);
        lastHp = hp;

        int top = 0xFFD23B2B, bottom = 0xFF7A1010;
        ResourceLocation icon = HEART;
        if (player.hasEffect(MobEffects.WITHER)) {
            top = 0xFF5A5A5A; bottom = 0xFF151515; icon = HEART_WITHER;
        } else if (player.hasEffect(MobEffects.POISON)) {
            top = 0xFF8FB43A; bottom = 0xFF3E5A12; icon = HEART_POISON;
        } else if (player.isFullyFrozen()) {
            top = 0xFFA5E0F5; bottom = 0xFF2F6F99; icon = HEART_FROZEN;
        }

        // Cadre qui bat en rouge quand la vie est basse
        int gold = OR;
        if (hp <= max * 0.2f) {
            float pulse = (float) (Math.sin(now / 110.0) + 1) / 2f;
            gold = lerpColor(OR, 0xFFFF3A2A, pulse);
        }

        float ghost = InterfaceConfig.DAMAGE_TRAIL.get() ? ghostHp / max : -1;
        bar(g, x, y, w, hgt, hp / max, ghost, top, bottom, gold);

        // Absorption : bande dorée sur la moitié haute
        if (abs > 0) {
            int aw = Math.round((w - 2) * clamp(abs / max));
            g.fillGradient(x + 1, y + 1, x + 1 + aw, y + 4, 0xFFFFE27A, 0xFFC8A24A);
        }

        badge(g, icon, left - 1, y - 1, 9, gold);
        String txt = (int) Math.ceil(hp) + "/" + (int) max + (abs > 0 ? " +" + (int) Math.ceil(abs) : "");
        numbers(g, font, txt, x + w / 2, y);
    }

    private static void numbers(GuiGraphics g, Font font, String s, int cx, int barY) {
        if (!InterfaceConfig.SHOW_NUMBERS.get()) return;
        smallCentered(g, font, s, cx, barY + 2, 0.65f, 0xFFFFF4DC);
    }

    private static void drawItemName(GuiGraphics g, Font font, Player player, int cx, int y) {
        if (highlightTicks <= 0) return;
        ItemStack st = player.getInventory().getSelected();
        if (st.isEmpty()) return;
        int a = Math.min(255, highlightTicks * 256 / 10);
        if (a <= 8) return;

        MutableComponent name = Component.empty().append(st.getHoverName()).withStyle(st.getRarity().color());
        if (st.has(DataComponents.CUSTOM_NAME)) name.withStyle(ChatFormatting.ITALIC);
        int tw = font.width(name);
        int x1 = cx - tw / 2 - 8, x2 = cx + tw / 2 + 8;
        int y1 = y - 3, y2 = y + 11;

        // Ruban de cuir aux bords dorés, extrémités en queue d'aronde
        g.fill(x1 - 4, y1 + 2, x1, y2 - 2, alpha(ROUGE, a));
        g.fill(x1 - 6, y1 + 4, x1 - 4, y2 - 4, alpha(ROUGE, a));
        g.fill(x2, y1 + 2, x2 + 4, y2 - 2, alpha(ROUGE, a));
        g.fill(x2 + 4, y1 + 4, x2 + 6, y2 - 4, alpha(ROUGE, a));
        g.fill(x1, y1, x2, y2, alpha(NOIR, a));
        g.fill(x1, y1 + 1, x2, y2 - 1, alpha(OR_SOMBRE, a));
        g.fill(x1, y1 + 2, x2, y2 - 2, alpha(BOIS, a));
        diamond(g, x1 + 3, (y1 + y2) / 2, 2, alpha(OR, a));
        diamond(g, x2 - 4, (y1 + y2) / 2, 2, alpha(OR, a));

        g.drawString(font, name, cx - tw / 2, y, (a << 24) | 0xFFFFFF, true);
    }
}
