"""
Génère les textures du design system « Citizen HUD » (cadres, cases, boutons, jauges, icônes).
Lancer :  python outils/generer_hud.py   (nécessite Pillow)
Les PNG sont écrits dans src/main/resources/assets/citizeninterface/textures/gui/sprites/hud/
et s'utilisent en jeu avec  g.blitSprite(ResourceLocation.fromNamespaceAndPath("citizeninterface", "hud/<nom>"), x, y, w, h).
Les autres mods Citizen peuvent les réutiliser tels quels (citizeninterface est obligatoire).

Couleurs = tokens du design system Citizen HUD (mêmes noms que CitizenCouleurs.java).
Icônes = mêmes grilles que components/bundle.js du design system : 1 caractère = 1 pixel, '.' = transparent.
"""
import json, os, random
from PIL import Image

RACINE = os.path.join(os.path.dirname(__file__), "..", "src", "main", "resources", "assets",
                      "citizeninterface", "textures", "gui", "sprites", "hud")

TOKENS = {
    "nuit-950": 0x0B0806, "nuit-900": 0x14100D, "nuit-800": 0x1F1915, "nuit-700": 0x2E251E, "nuit-600": 0x42362B,
    "bois-500": 0x6E4A2C, "bois-300": 0x9C7048, "fer-400": 0x7D8287, "fer-200": 0xB6BBBF,
    "or-700": 0x8A6A24, "or-500": 0xC9A24A, "or-300": 0xECD38E,
    "rouge-800": 0x5E1414, "rouge-600": 0x9B2323, "rouge-400": 0xD2463A,
    "faim-600": 0x8F5A24, "faim-400": 0xD08C3F, "mana-700": 0x23427A, "mana-500": 0x3F6FB5, "mana-300": 0x8DB3EA,
    "vert-600": 0x3F6B2E, "vert-400": 0x79B04F,
    "parchemin-100": 0xF1E4C3, "parchemin-200": 0xE3D0A2, "parchemin-400": 0xC4A46C,
    "encre-900": 0x2B1D12, "encre-600": 0x5C4530, "texte-clair": 0xF3EAD3, "texte-mute": 0xB3A384,
    "bronze-500": 0xB06D3C, "argent-400": 0xC3C8CC, "platine-300": 0xD9ECF2,
}
VOILE_ALPHA = 0xD1  # token « voile » : nuit-900 à 82 %


def c(nom, a=255):
    h = TOKENS[nom]
    return ((h >> 16) & 255, (h >> 8) & 255, h & 255, a)


class Toile:
    def __init__(self, w, h):
        self.im = Image.new("RGBA", (w, h), (0, 0, 0, 0))
        self.w, self.h = w, h

    def rect(self, x1, y1, x2, y2, col):
        for y in range(max(0, y1), min(self.h, y2)):
            for x in range(max(0, x1), min(self.w, x2)):
                self.im.putpixel((x, y), col)

    def anneau(self, i, col):
        """Contour d'1 pixel à i pixels du bord."""
        self.rect(i, i, self.w - i, i + 1, col)
        self.rect(i, self.h - i - 1, self.w - i, self.h - i, col)
        self.rect(i, i, i + 1, self.h - i, col)
        self.rect(self.w - i - 1, i, self.w - i, self.h - i, col)

    def coins(self, taille, col):
        for (x, y) in [(0, 0), (self.w - taille, 0), (0, self.h - taille), (self.w - taille, self.h - taille)]:
            self.rect(x, y, x + taille, y + taille, col)

    def ecrire(self, nom, neuf=None):
        os.makedirs(RACINE, exist_ok=True)
        self.im.save(os.path.join(RACINE, nom + ".png"))
        meta = os.path.join(RACINE, nom + ".png.mcmeta")
        if neuf:
            bordure, = neuf
            with open(meta, "w", encoding="utf-8") as f:
                json.dump({"gui": {"scaling": {"type": "nine_slice", "width": self.w, "height": self.h,
                                               "border": bordure}}}, f)
        elif os.path.exists(meta):
            os.remove(meta)


# ------------------------------------------------------------------ surfaces (9-slice)

def cadre(nom, fond, coins_or=True):
    """Cadre : contour nuit-950, liseré or-700, nuit-950, biseau nuit-600, coins 3x3 or-500."""
    t = Toile(32, 32)
    t.rect(0, 0, 32, 32, fond)
    t.anneau(0, c("nuit-950"))
    t.anneau(1, c("or-700"))
    t.anneau(2, c("nuit-950"))
    t.anneau(3, c("nuit-600"))
    if coins_or:
        t.coins(3, c("or-500"))
    t.ecrire(nom, (4,))


def cadre_simple(nom, fond):
    """Cadre sans or : contour nuit-950 + biseau nuit-600 (HUD discrets : jauges, boussole)."""
    t = Toile(16, 16)
    t.rect(0, 0, 16, 16, fond)
    t.anneau(0, c("nuit-950"))
    t.anneau(1, c("nuit-600"))
    t.ecrire(nom, (2,))


def parchemin():
    t = Toile(32, 32)
    t.rect(0, 0, 32, 32, c("parchemin-100"))
    rnd = random.Random(7)
    for y in range(4, 28, 3):  # grain : 1 point parchemin-200 tous les 3 pixels, légèrement décalé
        for x in range(4 + (y // 3) % 2, 28, 3):
            if rnd.random() < 0.55:
                t.im.putpixel((x, y), c("parchemin-200"))
    t.anneau(0, c("encre-900"))
    t.anneau(1, c("parchemin-400"))
    t.anneau(2, c("parchemin-200"))
    t.anneau(3, c("parchemin-200"))
    t.ecrire("parchemin", (4,))


def rouleau():
    t = Toile(32, 6)
    t.rect(0, 0, 32, 6, c("bois-500"))
    t.rect(0, 1, 32, 2, c("bois-300"))
    t.rect(0, 4, 32, 5, c("nuit-600"))
    t.anneau(0, c("nuit-950"))
    t.ecrire("rouleau", (2,))


# ------------------------------------------------------------------ cases

def case(nom, taille, fond="nuit-700", ombre="nuit-950", lumiere="nuit-600"):
    t = Toile(taille, taille)
    t.rect(0, 0, taille, taille, c(fond))
    t.rect(0, 0, taille, 1, c(ombre)); t.rect(0, 0, 1, taille, c(ombre))
    t.rect(0, taille - 1, taille, taille, c(lumiere)); t.rect(taille - 1, 0, taille, taille, c(lumiere))
    t.im.putpixel((taille - 1, 0), c(fond)); t.im.putpixel((0, taille - 1), c(fond))
    t.ecrire(nom)


def case_on():
    """Case sélectionnée 24x24 (posée 2 px autour d'une case de 20)."""
    t = Toile(24, 24)
    t.rect(0, 0, 24, 24, c("nuit-600"))
    t.anneau(0, c("nuit-950"))
    t.anneau(1, c("or-500"))
    t.anneau(2, c("or-700"))
    t.coins(2, c("or-300"))
    t.ecrire("case_on")


def case_verrou():
    """Voile posé sur une case dont l'objet est réservé à un métier (16x16, à poser au-dessus de l'objet)."""
    t = Toile(16, 16)
    t.rect(0, 0, 16, 16, c("rouge-800", 140))
    t.anneau(0, c("rouge-600"))
    t.ecrire("case_verrou")


# ------------------------------------------------------------------ jauges

def jauge_fond():
    t = Toile(8, 7)
    t.rect(0, 0, 8, 7, c("nuit-900"))
    t.anneau(0, c("nuit-950"))
    t.ecrire("jauge_fond", (1,))


# ------------------------------------------------------------------ boutons (200x20, bordure 3)

def bouton(nom, fond, clair, sombre, contour):
    t = Toile(200, 20)
    t.rect(0, 0, 200, 20, c(fond))
    t.rect(1, 1, 199, 2, c(clair)); t.rect(1, 1, 2, 19, c(clair))          # biseau haut / gauche
    t.rect(1, 17, 199, 19, c(sombre)); t.rect(198, 1, 199, 19, c(sombre))  # biseau bas (2) / droite
    t.anneau(0, c(contour))
    t.ecrire(nom, (3,))


# ------------------------------------------------------------------ icônes

PALETTE = {
    "k": "nuit-950", "n": "nuit-600", "b": "bois-500", "B": "bois-300", "i": "fer-400", "I": "fer-200",
    "o": "or-500", "y": "or-300", "O": "or-700", "r": "rouge-600", "R": "rouge-400", "F": "faim-400", "f": "faim-600",
    "M": "mana-500", "m": "mana-700", "W": "mana-300", "G": "vert-400", "g": "vert-600",
    "P": "parchemin-100", "p": "parchemin-400", "e": "encre-600", "w": "texte-clair",
    "c": "or-500", "C": "or-300", "d": "or-700",
}
PIECES = {
    "bronze": {"c": "bronze-500", "C": "faim-400", "d": "bois-500"},
    "argent": {"c": "argent-400", "C": "texte-clair", "d": "fer-400"},
    "or": {"c": "or-500", "C": "or-300", "d": "or-700"},
    "platine": {"c": "platine-300", "C": "texte-clair", "d": "fer-200"},
}
SPRITES = {
    "coeur": [".kk...kk.", "kRwk.kRRk", "kRRRkRRrk", "kRRRRRRrk", ".kRRRRrk.", "..kRRrk..", "...krk...", "....k...."],
    "viande": ["....kkk..", "...kFFFk.", "..kFfFFk.", "..kFFFfk.", ".kwkFfk..", "kwk.kk...", ".k.......", "........."],
    "bouclier": ["kkkkkkkkk", "kIIIoiiik", "kIIIoiiik", "koooooook", ".kIIoiik.", ".kIIoiik.", "..kIoik..", "...kkk..."],
    "goutte": ["....k....", "...kMk...", "..kMMmk..", ".kMWMMmk.", ".kMWMMmk.", ".kMMMmmk.", "..kmmmk..", "...kkk..."],
    "piece": ["..kkkk..", ".kCCCck.", "kCcCCcdk", "kCCddcdk", "kCcddcdk", "kccCCddk", ".kcdddk.", "..kkkk.."],
    "epee": ["......kk", ".....kIk", "....kIk.", "o..kIk..", ".okIk...", "..ok....", ".bkoo...", "bb......"],
    "pain": ["........", "..kkkk..", ".kFFFFk.", "kFwFwFFk", "kFFFFFfk", "kfFFFffk", ".kkkkkk.", "........"],
    "pomme": ["....b...", "...bG...", ".kkkbkk.", "kRwRRRrk", "kRRRRRrk", "kRRRRrrk", ".kRrrrk.", "..kkkk.."],
    "pioche": [".kIIIk..", "kI.b.Ik.", "k..b..k.", "...b....", "...b....", "...b....", "...b....", "...k...."],
    "parchemin_icone": ["........", ".kkkkkk.", "kbPPPPbk", ".kPeePk.", ".kPPPPk.", ".kPeePk.", "kbPPPPbk", ".kkkkkk."],
    "cle": ["........", "........", ".oo.....", "o..o....", "o..ooooo", ".oo..o.o", "........", "........"],
    "potion": ["...kk...", "...bb...", "..kIIk..", ".kMMMMk.", "kMWMMMmk", "kMMMMMmk", ".kmmmmk.", "..kkkk.."],
    "lettre": ["kkkkkkkk", "kkPPPPkk", "kPkPPkPk", "kPPkkPPk", "kPPrrPPk", "kPPPPPPk", "kkkkkkkk", "........"],
    "torche": ["...yy...", "..yFFy..", "...FF...", "...bb...", "...bb...", "...bb...", "...bb...", "...kk..."],
    "flamme": ["...R....", "..RR....", "..RFR...", ".RFFR.R.", ".RFyFRR.", "RFyyyFR.", "RFyyyFR.", ".RRRRR.."],
    "soleil": ["...y....", ".y.o.y..", "..oyo...", "yoyyyoy.", "..oyo...", ".y.o.y..", "...y....", "........"],
    "sang": ["...k....", "..krk...", "..krk...", ".krRrk..", "krRwRrk.", "krRRRrk.", ".krrrk..", "..kkk..."],
}


def icone(nom, grille, extra=None):
    pal = dict(PALETTE)
    if extra:
        pal.update(extra)
    w, h = len(grille[0]), len(grille)
    assert all(len(l) == w for l in grille), nom
    t = Toile(w, h)
    for y, ligne in enumerate(grille):
        for x, ch in enumerate(ligne):
            if ch != "." and ch in pal:
                t.im.putpixel((x, y), c(pal[ch]))
    t.ecrire(nom)


def main():
    cadre("cadre", c("nuit-800"))
    cadre("cadre_voile", c("nuit-900", VOILE_ALPHA))
    cadre_simple("cadre_simple", c("nuit-800"))
    cadre_simple("cadre_voile_simple", c("nuit-900", VOILE_ALPHA))
    parchemin()
    rouleau()
    case("case", 20)
    case("case_inv", 18)
    case("case_parchemin", 18, fond="parchemin-200", ombre="parchemin-400", lumiere="parchemin-100")
    case_on()
    case_verrou()
    jauge_fond()
    bouton("bouton", "bois-500", "bois-300", "nuit-600", "nuit-950")
    bouton("bouton_survol", "bois-500", "bois-300", "nuit-600", "or-500")
    bouton("bouton_principal", "or-700", "or-500", "nuit-600", "nuit-950")
    bouton("bouton_danger", "rouge-800", "rouge-600", "nuit-950", "nuit-950")
    bouton("bouton_off", "nuit-700", "nuit-600", "nuit-600", "nuit-950")
    for nom, grille in SPRITES.items():
        if nom == "piece":
            for v, extra in PIECES.items():
                icone("piece_" + v, grille, extra)
        else:
            icone(nom, grille)
    print("Textures Citizen HUD écrites dans", os.path.normpath(RACINE))


if __name__ == "__main__":
    main()
