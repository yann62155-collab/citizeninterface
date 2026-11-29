"""
Génère les textures médiévales des écrans d'inventaire (remplacent celles de Minecraft 1.21.1).
Lancer :  python outils/generer_textures.py   (nécessite Pillow)
Les PNG sont écrits dans src/main/resources/assets/minecraft/textures/gui/...
Positions des cases = positions des Slots dans le code vanilla 1.21.1.
"""
import os, random
from PIL import Image

RACINE = os.path.join(os.path.dirname(__file__), "..", "src", "main", "resources", "assets", "minecraft", "textures", "gui")

def hexc(h, a=255):
    return ((h >> 16) & 255, (h >> 8) & 255, h & 255, a)

NOIR = hexc(0x120C08); BOIS = hexc(0x2B1D14); BOIS_CLAIR = hexc(0x4A3322); BOIS_FONCE = hexc(0x1A110B)
OR = hexc(0xC8A24A); OR_CLAIR = hexc(0xF0D27A); OR_SOMBRE = hexc(0x7A5C22); ROUGE = hexc(0x6E0F0F)
PARCH = 0xE8D5A6; PARCH_FONCE = 0xCDB98A
CASE = hexc(0x4A3423); CASE_OMBRE = hexc(0x1F150D); CASE_LUMIERE = hexc(0xF6EAD0)

class Toile:
    def __init__(self, w=256, h=256):
        self.im = Image.new("RGBA", (w, h), (0, 0, 0, 0))
        self.px = self.im.load()
    def rect(self, x1, y1, x2, y2, c):
        for y in range(max(0, y1), min(self.im.height, y2)):
            for x in range(max(0, x1), min(self.im.width, x2)):
                self.px[x, y] = c
    def put(self, x, y, c):
        if 0 <= x < self.im.width and 0 <= y < self.im.height:
            self.px[x, y] = c
    def parchemin(self, x1, y1, x2, y2, base=PARCH, graine=1):
        rnd = random.Random(graine)
        w, h = x2 - x1, y2 - y1
        r0, g0, b0 = (base >> 16) & 255, (base >> 8) & 255, base & 255
        taches = [(rnd.randrange(w), rnd.randrange(h), rnd.randrange(6, 16)) for _ in range(max(1, w * h // 2500))]
        for y in range(h):
            for x in range(w):
                n = rnd.randint(-5, 5)
                # bords vieillis
                d = min(x, y, w - 1 - x, h - 1 - y)
                n -= max(0, 6 - d) * 3
                for (tx, ty, tr) in taches:
                    dd = (x - tx) ** 2 + (y - ty) ** 2
                    if dd < tr * tr:
                        n -= int(8 * (1 - dd / (tr * tr)))
                self.px[x1 + x, y1 + y] = (min(255, max(0, r0 + n)), min(255, max(0, g0 + n)), min(255, max(0, b0 + n - 2)), 255)
    def cadre(self, x1, y1, x2, y2, haut=True, bas=True):
        """Bordure : noir / bois / bois / or, coins arrondis, rivets."""
        couleurs = [NOIR, BOIS_CLAIR, BOIS, OR]
        for i, c in enumerate(couleurs):
            if haut: self.rect(x1 + i, y1 + i, x2 - i, y1 + i + 1, c)
            if bas: self.rect(x1 + i, y2 - i - 1, x2 - i, y2 - i, c)
            self.rect(x1 + i, y1 + (i if haut else 0), x1 + i + 1, y2 - (i if bas else 0), c)
            self.rect(x2 - i - 1, y1 + (i if haut else 0), x2 - i, y2 - (i if bas else 0), c)
        # coins arrondis
        for (cx, cy, ok) in [(x1, y1, haut), (x2 - 1, y1, haut), (x1, y2 - 1, bas), (x2 - 1, y2 - 1, bas)]:
            if ok: self.put(cx, cy, (0, 0, 0, 0))
        # rivets dorés
        for (rx, ry, ok) in [(x1 + 1, y1 + 1, haut), (x2 - 3, y1 + 1, haut), (x1 + 1, y2 - 3, bas), (x2 - 3, y2 - 3, bas)]:
            if ok:
                self.rect(rx, ry, rx + 2, ry + 2, OR_CLAIR)
    def panneau(self, w, h, graine=1):
        self.parchemin(0, 0, w, h, graine=graine)
        self.cadre(0, 0, w, h)
    def case(self, sx, sy):
        """Case de 18x18 autour d'un Slot placé en (sx, sy)."""
        x, y = sx - 1, sy - 1
        self.rect(x, y, x + 18, y + 18, CASE_LUMIERE)
        self.rect(x, y, x + 17, y + 17, CASE_OMBRE)
        self.rect(x + 1, y + 1, x + 17, y + 17, CASE)
        self.rect(x + 1, y + 1, x + 17, y + 2, hexc(0x2E2015))
    def grande_case(self, sx, sy):
        """Case de résultat 26x26."""
        x, y = sx - 5, sy - 5
        self.rect(x - 1, y - 1, x + 27, y + 27, OR_SOMBRE)
        self.rect(x, y, x + 26, y + 26, OR)
        self.rect(x + 1, y + 1, x + 25, y + 25, CASE_OMBRE)
        self.rect(x + 2, y + 2, x + 24, y + 24, CASE)
        self.rect(x + 2, y + 2, x + 24, y + 3, hexc(0x2E2015))
    def grille(self, x0, y0, colonnes, lignes):
        for j in range(lignes):
            for i in range(colonnes):
                self.case(x0 + i * 18, y0 + j * 18)
    def inventaire_joueur(self, y_inv, y_barre, x0=8):
        self.grille(x0, y_inv, 9, 3)
        # filet doré entre l'inventaire et la barre d'objets
        self.rect(x0, y_barre - 3, x0 + 9 * 18 - 2, y_barre - 2, OR_SOMBRE)
        self.grille(x0, y_barre, 9, 1)
    def fenetre_sombre(self, x1, y1, x2, y2):
        self.rect(x1 - 1, y1 - 1, x2 + 1, y2 + 1, OR_SOMBRE)
        self.rect(x1, y1, x2, y2, OR)
        self.rect(x1 + 1, y1 + 1, x2 - 1, y2 - 1, BOIS_FONCE)
    def fleche(self, x, y, w=22, h=15):
        """Flèche vide (contour brun), pointe à droite, coin haut-gauche (x, y)."""
        cy = y + h // 2
        corps_h = 5
        tete = 8
        for yy in range(y, y + h):
            for xx in range(x, x + w):
                dans_corps = xx < x + w - tete and abs(yy - cy) <= corps_h // 2
                dt = xx - (x + w - tete)
                dans_tete = 0 <= dt and abs(yy - cy) <= (h // 2) - dt * (h // 2) / tete
                if dans_corps or dans_tete:
                    self.put(xx, yy, OR_SOMBRE)
        # intérieur plus clair
        for yy in range(y, y + h):
            for xx in range(x, x + w):
                c = self.px[xx, yy]
                if c == OR_SOMBRE:
                    voisins = [self.px[a, b] for a, b in ((xx-1,yy),(xx+1,yy),(xx,yy-1),(xx,yy+1))]
                    if all(v in (OR_SOMBRE, hexc(0xB89A62)) for v in voisins):
                        self.put(xx, yy, hexc(0xB89A62))
    def flamme(self, x, y):
        """Flamme vide 14x14 (zone du combustible du four)."""
        forme = ["......#.......", ".....##.......", ".....###......", "....####...#..", "...#####..##..",
                 "...######.###.", "..###########.", "..###########.", ".############.", ".#############",
                 ".#############", "..###########.", "...#########..", "....#######..."]
        for j, l in enumerate(forme):
            for i, ch in enumerate(l):
                if ch == "#": self.put(x + i, y + j, hexc(0xB89A62))
    def croix(self, sx, sy):
        for k in range(3, 13):
            for d in (0, 1):
                self.put(sx + k + d, sy + k, ROUGE)
                self.put(sx + 15 - k + d, sy + k, ROUGE)
    def ecrire(self, chemin):
        p = os.path.join(RACINE, chemin)
        os.makedirs(os.path.dirname(p), exist_ok=True)
        self.im.save(p)
        return p

def standard(w=176, h=166, graine=1):
    t = Toile(); t.panneau(w, h, graine); return t

def main():
    sortie = []
    # Inventaire du joueur (survie)
    t = standard(graine=3)
    for i in range(4): t.case(8, 8 + i * 18)
    t.case(77, 62)
    t.fenetre_sombre(26, 8, 75, 78)
    t.grille(98, 18, 2, 2)
    t.fleche(135, 29, 16, 13)
    t.case(154, 28)
    t.inventaire_joueur(84, 142)
    sortie.append(t.ecrire("container/inventory.png"))

    # Établi
    t = standard(graine=4)
    t.grille(30, 17, 3, 3)
    t.fleche(90, 36, 22, 15)
    t.grande_case(124, 35)
    t.inventaire_joueur(84, 142)
    sortie.append(t.ecrire("container/crafting_table.png"))

    # Fours (four, haut fourneau, fumoir)
    for nom, g in (("furnace", 5), ("blast_furnace", 6), ("smoker", 7)):
        t = standard(graine=g)
        t.case(56, 17); t.case(56, 53)
        t.flamme(56, 36)
        t.fleche(79, 34, 24, 16)
        t.grande_case(116, 35)
        t.inventaire_joueur(84, 142)
        sortie.append(t.ecrire(f"container/{nom}.png"))

    # Coffres (1 à 6 rangées) : un seul panneau 176x222
    t = Toile(); t.panneau(176, 222, 8)
    t.grille(8, 18, 9, 6)
    t.inventaire_joueur(140, 198)   # 139/197 pour 6 rangées ; +1 car la tranche du bas est décalée d'1 px
    sortie.append(t.ecrire("container/generic_54.png"))

    # Boîte de Shulker
    t = standard(graine=9); t.grille(8, 18, 9, 3); t.inventaire_joueur(84, 142)
    sortie.append(t.ecrire("container/shulker_box.png"))

    # Distributeur / dropper
    t = standard(graine=10); t.grille(62, 17, 3, 3); t.inventaire_joueur(84, 142)
    sortie.append(t.ecrire("container/dispenser.png"))

    # Entonnoir
    t = Toile(); t.panneau(176, 133, 11); t.grille(44, 20, 5, 1); t.inventaire_joueur(51, 109)
    sortie.append(t.ecrire("container/hopper.png"))

    # Créatif : objets, recherche, inventaire
    def creatif(graine):
        t = Toile(); t.panneau(195, 136, graine)
        t.fenetre_sombre(175, 18, 187, 130)   # rail de défilement
        return t
    t = creatif(12); t.grille(9, 18, 9, 5)
    t.rect(9, 109, 9 + 9 * 18 - 2, 110, OR_SOMBRE); t.grille(9, 112, 9, 1)
    sortie.append(t.ecrire("container/creative_inventory/tab_items.png"))
    t = creatif(13); t.grille(9, 18, 9, 5)
    t.rect(9, 109, 9 + 9 * 18 - 2, 110, OR_SOMBRE); t.grille(9, 112, 9, 1)
    t.fenetre_sombre(80, 4, 170, 16)    # champ de recherche (texte blanc)
    sortie.append(t.ecrire("container/creative_inventory/tab_item_search.png"))
    t = Toile(); t.panneau(195, 136, 14)
    t.case(35, 20)
    for k in range(4): t.case(54 + k // 2 * 54, 6 + k % 2 * 27)
    t.fenetre_sombre(73, 6, 105, 49)
    t.grille(9, 54, 9, 3)
    t.rect(9, 109, 9 + 9 * 18 - 2, 110, OR_SOMBRE); t.grille(9, 112, 9, 1)
    t.case(173, 112); t.croix(173, 112)
    sortie.append(t.ecrire("container/creative_inventory/tab_inventory.png"))

    # Onglets du mode créatif (sprites 26x32)
    for sel in (True, False):
        for pos in ("top", "bottom"):
            for n in range(1, 8):
                o = Toile(26, 32)
                base = PARCH if sel else PARCH_FONCE
                o.parchemin(0, 0, 26, 32, base=base, graine=20 + n)
                if pos == "top":
                    o.cadre(0, 0, 26, 32 if not sel else 36, haut=True, bas=not sel)
                    if sel: o.rect(4, 28, 22, 32, o.px[13, 20])
                else:
                    o.cadre(0, -4 if sel else 0, 26, 32, haut=not sel, bas=True)
                    if sel: o.rect(4, 0, 22, 4, o.px[13, 12])
                etat = "selected" if sel else "unselected"
                sortie.append(o.ecrire(f"sprites/container/creative_inventory/tab_{pos}_{etat}_{n}.png"))

    # Curseur de défilement 12x15
    for nom, (c1, c2) in (("scroller", (OR_CLAIR, OR)), ("scroller_disabled", (hexc(0x8A7A5A), hexc(0x5A4A32)))):
        s = Toile(12, 15)
        s.rect(0, 0, 12, 15, NOIR)
        s.rect(1, 1, 11, 14, c2)
        s.rect(1, 1, 11, 2, c1); s.rect(1, 1, 2, 14, c1)
        for y in (5, 7, 9): s.rect(3, y, 9, y + 1, NOIR if nom == "scroller" else hexc(0x3A2E20))
        sortie.append(s.ecrire(f"sprites/container/creative_inventory/{nom}.png"))

    print(len(sortie), "textures générées")

if __name__ == "__main__":
    main()
