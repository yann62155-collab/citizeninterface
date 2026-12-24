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
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

import java.util.Set;

import static fr.citizen.ui.client.CitizenCouleurs.*;
import static fr.citizen.ui.client.HudDraw.*;

/**
 * HUD médiéval conforme au design system « Citizen HUD » (obligatoire, pas de retour au HUD classique).
 * Remplace la barre d'objets, la vie, la faim, l'armure, l'air, l'expérience, le saut à cheval,
 * la vie de la monture et le nom de l'objet tenu.
 *
 * Disposition, du bas vers le haut (centré, mesures en pixels GUI) :
 *   barre d'XP 182 x 5 (bas de l'écran)  →  hotbar 194 x 26 (cadre voile, cases 20, case active en or)
 *   →  deux blocs de 91 : Vie (+ Armure au-dessus) à gauche, Faim ou monture (+ Air au-dessus) à droite
 *   →  nom de l'objet tenu.
 */
public final class MedievalHud {
    public static final ResourceLocation LAYER_ID =
            ResourceLocation.fromNamespaceAndPath(CitizenInterface.MOD_ID, "hud_medieval");

    /** Calques vanilla remplacés. */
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

    private static final ResourceLocation HEART_MOUNT = ResourceLocation.withDefaultNamespace("hud/heart/vehicle_full");

    // Mesures du design system (pixels GUI)
    private static final int SLOT = 20, GAP = 1, PAD = 3;
    private static final int HOTBAR_W = 9 * SLOT + 8 * GAP + 2 * PAD; // 194
    private static final int HOTBAR_H = SLOT + 2 * PAD;               // 26
    private static final int XP_W = 182, XP_H = 5;
    private static final int BLOC_W = 91;
    private static final int RANG_H = 9, RANG_ECART = 2, BLOC_PAD = 3, VALEUR_W = 18;

    // Traînée de dégâts
    private static float lastHp = -1, ghostHp = -1;
    private static long lastHitMs, lastFrameMs;

    // Nom de l'objet sélectionné
    private static int highlightTicks;
    private static ItemStack lastSelected = ItemStack.EMPTY;

    private MedievalHud() {}

    static boolean active() {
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
        long now = Util.getMillis();

        RenderSystem.enableBlend();

        // 1. Barre d'XP tout en bas (ou charge du saut à cheval), hotbar au-dessus
        boolean jumping = player.jumpableVehicle() != null;
        boolean xp = mc.gameMode.hasExperience() || jumping;
        int hotbarBottom = xp ? h - XP_H - 1 - 4 : h - 4;
        int y0 = hotbarBottom - HOTBAR_H;
        drawHotbar(g, player, font, cx, y0);
        if (xp) drawXp(g, player, font, cx, h, jumping);

        // 2. Barres vitales
        int stackTop = y0;
        if (mc.gameMode.canHurtPlayer()) {
            stackTop = drawVitals(g, font, player, cx, y0 - 2, now);
        }

        // Les mods qui empilent leurs jauges au-dessus des nôtres utilisent ces hauteurs
        int used = h - stackTop + 2;
        mc.gui.leftHeight = Math.max(mc.gui.leftHeight, used);
        mc.gui.rightHeight = Math.max(mc.gui.rightHeight, used);

        // 3. Nom de l'objet tenu
        drawItemName(g, font, player, cx, stackTop - 12);

        RenderSystem.disableBlend();
    }

    // ---------------------------------------------------------------- hotbar

    private static void drawHotbar(GuiGraphics g, Player player, Font font, int cx, int y0) {
        int x0 = cx - HOTBAR_W / 2;
        g.blitSprite(HudSprites.CADRE_VOILE, x0, y0, HOTBAR_W, HOTBAR_H);

        for (int i = 0; i < 9; i++) {
            int sx = slotX(x0, i), sy = y0 + PAD;
            g.blitSprite(HudSprites.CASE, sx, sy, SLOT, SLOT);
            if (player.getInventory().items.get(i).isEmpty() && InterfaceConfig.ROMAN_NUMERALS.get()) {
                smallCentered(g, font, roman(i), sx + SLOT / 2, sy + 7, 0.6f, alpha(TEXTE_MUTE, 0x90));
            }
        }

        // Case active : cadre or 24 x 24 posé 2 px autour
        int sel = player.getInventory().selected;
        g.blitSprite(HudSprites.CASE_ON, slotX(x0, sel) - 2, y0 + PAD - 2, SLOT + 4, SLOT + 4);

        int seed = 1;
        for (int i = 0; i < 9; i++) {
            ItemStack st = player.getInventory().items.get(i);
            if (st.isEmpty()) continue;
            int ix = slotX(x0, i) + 2, iy = y0 + PAD + 2;
            g.renderItem(player, st, ix, iy, seed++);
            g.renderItemDecorations(font, st, ix, iy);
        }

        // Main secondaire : une case seule, 6 px à côté de la hotbar
        ItemStack off = player.getOffhandItem();
        if (!off.isEmpty()) {
            boolean offLeft = player.getMainArm() == HumanoidArm.RIGHT;
            int size = SLOT + 2 * PAD;
            int ox = offLeft ? x0 - 6 - size : x0 + HOTBAR_W + 6;
            g.blitSprite(HudSprites.CADRE_VOILE, ox, y0, size, size);
            g.blitSprite(HudSprites.CASE, ox + PAD, y0 + PAD, SLOT, SLOT);
            g.renderItem(player, off, ox + PAD + 2, y0 + PAD + 2, seed);
            g.renderItemDecorations(font, off, ox + PAD + 2, y0 + PAD + 2);
        }
    }

    private static int slotX(int x0, int i) {
        return x0 + PAD + i * (SLOT + GAP);
    }

    // ---------------------------------------------------------------- expérience

    private static void drawXp(GuiGraphics g, LocalPlayer player, Font font, int cx, int h, boolean jumping) {
        int x = cx - XP_W / 2, y = h - XP_H - 1;
        float frac = jumping ? player.getJumpRidingScale() : player.experienceProgress;
        int c1 = jumping ? VERT_400 : OR_500;
        int c2 = jumping ? TEXTE_CLAIR : OR_300;
        int c3 = jumping ? VERT_600 : OR_700;

        g.blitSprite(HudSprites.JAUGE_FOND, x, y, XP_W, XP_H);
        int fw = Math.round((XP_W - 2) * clamp(frac));
        if (fw > 0) {
            g.fill(x + 1, y + 1, x + 1 + fw, y + XP_H - 1, c1);
            g.fill(x + 1, y + 1, x + 1 + fw, y + 2, c2);
            g.fill(x + 1, y + XP_H - 2, x + 1 + fw, y + XP_H - 1, c3);
        }

        int level = player.experienceLevel;
        if (!jumping && level > 0) {
            String s = String.valueOf(level);
            outlined(g, font, s, cx - font.width(s) / 2f, y - 2, 1f, VERT_400);
        }
    }

    // ---------------------------------------------------------------- barres vitales

    /** Dessine les deux blocs posés sur {@code bottom}, renvoie le haut du plus grand. */
    private static int drawVitals(GuiGraphics g, Font font, Player player, int cx, int bottom, long now) {
        boolean nums = InterfaceConfig.SHOW_NUMBERS.get();
        // Les PV de Citizen Factions (ex. 5000) élargissent la colonne des chiffres ; la jauge rétrécit d'autant
        String vieTxt = texteVie(player);
        int valW = Math.max(VALEUR_W, font.width(vieTxt));
        int jw = BLOC_W - 2 * BLOC_PAD - 9 - 2 - (nums ? 2 + valW : 0);

        int armor = player.getArmorValue();
        LivingEntity mount = player.getVehicle() instanceof LivingEntity le && le.showVehicleHealth() ? le : null;
        int maxAir = player.getMaxAirSupply();
        int air = Math.min(player.getAirSupply(), maxAir);
        boolean showAir = mount == null && (player.isEyeInFluid(FluidTags.WATER) || air < maxAir);

        int leftRows = armor > 0 ? 2 : 1;
        boolean foodRow = mount != null || !NUTRITION; // Citizen Nutrition remplace la faim : pas de jauge de faim
        int rightRows = (foodRow ? 1 : 0) + (showAir ? 1 : 0);

        // --- bloc gauche : Vie (bas), Armure (au-dessus)
        int lx = cx - 1 - BLOC_W;
        int lTop = bottom - blocH(leftRows);
        g.blitSprite(HudSprites.CADRE_VOILE_SIMPLE, lx, lTop, BLOC_W, blocH(leftRows));
        drawHealth(g, font, player, lx, rangY(bottom, 0), jw, nums, now, vieTxt);
        if (armor > 0) {
            int ry = rangY(bottom, 1);
            g.blitSprite(HudSprites.BOUCLIER, lx + BLOC_PAD, ry, 9, 8);
            jauge(g, jaugeX(lx), ry + 1, jw, armor / 20f, -1, FER_400, FER_200, NUIT_600, NUIT_950);
            valeur(g, font, nums, String.valueOf(armor), lx, ry, TEXTE_CLAIR);
        }

        // --- bloc droit : Faim ou monture (bas), Air (au-dessus)
        int rx = cx + 1;
        int rTop = rightRows == 0 ? bottom : bottom - blocH(rightRows);
        if (rightRows > 0) g.blitSprite(HudSprites.CADRE_VOILE_SIMPLE, rx, rTop, BLOC_W, blocH(rightRows));
        int ry0 = rangY(bottom, 0);
        if (!foodRow) {
            // rien : la faim est affichee par Citizen Nutrition
        } else if (mount != null) {
            float mhp = mount.getHealth(), mmax = Math.max(1f, mount.getMaxHealth());
            g.blitSprite(HEART_MOUNT, rx + BLOC_PAD, ry0, 9, 9);
            jauge(g, jaugeX(rx), ry0 + 1, jw, mhp / mmax, -1, ROUGE_400, OR_300, ROUGE_800, NUIT_950);
            valeur(g, font, nums, String.valueOf((int) Math.ceil(mhp)), rx, ry0, TEXTE_CLAIR);
        } else {
            var food = player.getFoodData();
            boolean hunger = player.hasEffect(MobEffects.HUNGER);
            g.blitSprite(HudSprites.VIANDE, rx + BLOC_PAD, ry0, 9, 8);
            int jx = jaugeX(rx);
            if (hunger) {
                jauge(g, jx, ry0 + 1, jw, food.getFoodLevel() / 20f, -1, VERT_600, VERT_400, NUIT_600, NUIT_950);
            } else {
                jauge(g, jx, ry0 + 1, jw, food.getFoodLevel() / 20f, -1, FAIM_400, OR_300, FAIM_600, NUIT_950);
            }
            // Saturation : filet or-300 sur la dernière ligne de la jauge
            int satW = Math.round((jw - 2) * clamp(food.getSaturationLevel() / 20f));
            if (satW > 0) g.fill(jx + 1, ry0 + JAUGE_H - 1, jx + 1 + satW, ry0 + JAUGE_H, OR_300);
            valeur(g, font, nums, String.valueOf(food.getFoodLevel()), rx, ry0, TEXTE_CLAIR);
        }
        if (showAir) {
            int ry = rangY(bottom, foodRow ? 1 : 0);
            g.blitSprite(HudSprites.GOUTTE, rx + BLOC_PAD, ry, 9, 8);
            jauge(g, jaugeX(rx), ry + 1, jw, Math.max(0, air) / (float) maxAir, -1,
                    MANA_300, TEXTE_CLAIR, MANA_500, NUIT_950);
        }

        return Math.min(lTop, rTop);
    }

    /** Citizen Nutrition remplace la faim de Minecraft : sa jauge n'est plus affichee. */
    private static final boolean NUTRITION = net.neoforged.fml.ModList.get().isLoaded("citizennutrition");

    private static int blocH(int rangs) {
        return 2 * BLOC_PAD + rangs * RANG_H + (rangs - 1) * RANG_ECART;
    }

    /** Haut du rang n°{@code index} en partant du bas du bloc. */
    private static int rangY(int bottom, int index) {
        return bottom - BLOC_PAD - RANG_H - index * (RANG_H + RANG_ECART);
    }

    private static int jaugeX(int blocX) {
        return blocX + BLOC_PAD + 9 + 2;
    }

    private static void valeur(GuiGraphics g, Font font, boolean nums, String s, int blocX, int rangY, int couleur) {
        if (!nums) return;
        int droite = blocX + BLOC_W - BLOC_PAD;
        g.drawString(font, s, droite - font.width(s), rangY + 1, couleur, true);
    }

    /** Valeur de vie affichée : PV de grade Citizen Factions s'il y en a, sinon la vie Minecraft. */
    private static String texteVie(Player player) {
        float max = Math.max(1f, player.getMaxHealth());
        float mult = PvFactions.maxAffiche() > 0 ? PvFactions.maxAffiche() / max : 1f;
        return String.valueOf((int) Math.ceil((player.getHealth() + player.getAbsorptionAmount()) * mult));
    }

    private static void drawHealth(GuiGraphics g, Font font, Player player, int blocX, int ry, int jw,
                                   boolean nums, long now, String txt) {
        float hp = player.getHealth();
        float max = Math.max(1f, player.getMaxHealth());
        float abs = player.getAbsorptionAmount();

        // Traînée de dégâts : la partie perdue reste claire puis se vide
        long dt = lastFrameMs == 0 ? 0 : Math.min(200, now - lastFrameMs);
        lastFrameMs = now;
        if (lastHp >= 0 && hp < lastHp) lastHitMs = now;
        if (ghostHp < hp || lastHp < 0) ghostHp = hp;
        if (now - lastHitMs > 450) ghostHp = Math.max(hp, ghostHp - dt * max / 900f);
        lastHp = hp;

        int c1 = ROUGE_600, c2 = ROUGE_400, c3 = ROUGE_800;
        if (player.hasEffect(MobEffects.WITHER)) {
            c1 = NUIT_600; c2 = FER_400; c3 = NUIT_900;
        } else if (player.hasEffect(MobEffects.POISON)) {
            c1 = VERT_600; c2 = VERT_400; c3 = NUIT_600;
        } else if (player.isFullyFrozen()) {
            c1 = MANA_300; c2 = TEXTE_CLAIR; c3 = MANA_500;
        }

        // Vie critique (≤ 20 % : 4 PV sur 20, 1000 sur 5000) : contour rouge qui clignote 2 fois par seconde
        boolean critique = hp / max <= 0.2f;
        int contour = critique && (now / 250) % 2 == 0 ? ROUGE_400 : NUIT_950;

        float ghost = InterfaceConfig.DAMAGE_TRAIL.get() ? ghostHp / max : -1;
        int jx = jaugeX(blocX);
        g.blitSprite(HudSprites.COEUR, blocX + BLOC_PAD, ry, 9, 8);
        jauge(g, jx, ry + 1, jw, hp / max, ghost, c1, c2, c3, contour);
        if (abs > 0) segment(g, jx, ry + 1, jw, hp / max, abs / max, OR_500);

        valeur(g, font, nums, txt, blocX, ry, critique ? ROUGE_400 : (abs > 0 ? OR_300 : TEXTE_CLAIR));
    }

    // ---------------------------------------------------------------- nom de l'objet

    private static void drawItemName(GuiGraphics g, Font font, Player player, int cx, int y) {
        if (highlightTicks <= 0) return;
        ItemStack st = player.getInventory().getSelected();
        if (st.isEmpty()) return;
        int a = Math.min(255, highlightTicks * 256 / 10);
        if (a <= 8) return;

        MutableComponent name = Component.empty().append(st.getHoverName());
        if (st.getRarity() != Rarity.COMMON) name.withStyle(st.getRarity().color());
        if (st.has(DataComponents.CUSTOM_NAME)) name.withStyle(ChatFormatting.ITALIC);
        int tw = font.width(name);
        g.drawString(font, name, cx - tw / 2, y, (a << 24) | (OR_300 & 0xFFFFFF), true);
    }
}
