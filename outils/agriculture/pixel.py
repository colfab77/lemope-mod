"""Petite boite a outils de pixel art 16x16 pour les plantes et objets de l'agriculture."""
import colorsys
from PIL import Image


def hx(h):
    h = h.lstrip('#')
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))


def ramp(h, n=5, ecart=0.2):
    """Degrade de 5 teintes (sombre -> clair) avec decalage de teinte : ombres vers le bleu, lumieres vers le jaune."""
    r, g, b = [c / 255 for c in hx(h)]
    hh, s, v = colorsys.rgb_to_hsv(r, g, b)
    out = []
    for k in range(-(n // 2), n // 2 + 1):
        h2 = hh
        if k < 0:
            cible = 0.70
        else:
            cible = 0.15
        d = cible - h2
        if d > 0.5:
            d -= 1
        if d < -0.5:
            d += 1
        h2 = (h2 + d * 0.06 * abs(k)) % 1
        v2 = max(0, min(1, v * (1 + ecart * k) + (0.04 * k if k > 0 else 0)))
        s2 = max(0, min(1, s * (1 - 0.07 * k)))
        rr, gg, bb = colorsys.hsv_to_rgb(h2, s2, v2)
        out.append((int(rr * 255), int(gg * 255), int(bb * 255)))
    return out


class Toile:
    def __init__(self, w=16, h=16):
        self.w, self.h = w, h
        self.px = {}

    def put(self, x, y, c):
        x, y = int(round(x)), int(round(y))
        if 0 <= x < self.w and 0 <= y < self.h and c is not None:
            if isinstance(c, str):
                c = hx(c)
            self.px[(x, y)] = c

    def get(self, x, y):
        return self.px.get((x, y))

    def efface(self, x, y):
        self.px.pop((x, y), None)

    def ligne(self, pts, c):
        """Polyligne (Bresenham) ; c peut etre une couleur ou une fonction(i, n) -> couleur."""
        tous = []
        for (x0, y0), (x1, y1) in zip(pts, pts[1:]):
            x0, y0, x1, y1 = int(round(x0)), int(round(y0)), int(round(x1)), int(round(y1))
            dx, dy = abs(x1 - x0), -abs(y1 - y0)
            sx, sy = (1 if x0 < x1 else -1), (1 if y0 < y1 else -1)
            err = dx + dy
            while True:
                if not tous or tous[-1] != (x0, y0):
                    tous.append((x0, y0))
                if x0 == x1 and y0 == y1:
                    break
                e2 = 2 * err
                if e2 >= dy:
                    err += dy
                    x0 += sx
                if e2 <= dx:
                    err += dx
                    y0 += sy
        for i, (x, y) in enumerate(tous):
            self.put(x, y, c(i, len(tous)) if callable(c) else c)
        return tous

    def forme(self, pts, rp, contour=False, lum=(-1, -1), reflet=None):
        """Remplit un ensemble de pixels avec un ombrage automatique (lumiere en haut a gauche)."""
        s = set((int(round(x)), int(round(y))) for x, y in pts)
        lx, ly = lum
        for (x, y) in s:
            haut = (x + lx, y) not in s or (x, y + ly) not in s
            bas = (x - lx, y) not in s or (x, y - ly) not in s
            if haut and not bas:
                c = rp[3]
            elif bas and not haut:
                c = rp[1]
            else:
                c = rp[2]
            self.put(x, y, c)
        if contour:
            for (x, y) in s:
                for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    q = (x + dx, y + dy)
                    if q not in s and q not in self.px:
                        self.put(q[0], q[1], rp[0])
        if reflet:
            for p in reflet:
                self.put(p[0], p[1], rp[4])
        return s

    def contour(self, couleur_de=None, fonce=0.45):
        """Contour exterieur sombre (style objet Minecraft) : chaque pixel vide voisin prend la teinte sombre du voisin."""
        ajout = {}
        for (x, y), c in list(self.px.items()):
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                q = (x + dx, y + dy)
                if q not in self.px and 0 <= q[0] < self.w and 0 <= q[1] < self.h:
                    d = tuple(int(v * fonce) for v in c)
                    if q not in ajout or sum(d) < sum(ajout[q]):
                        ajout[q] = d
        for q, c in ajout.items():
            self.px[q] = c

    def image(self):
        im = Image.new('RGBA', (self.w, self.h), (0, 0, 0, 0))
        for (x, y), c in self.px.items():
            im.putpixel((x, y), tuple(c[:3]) + (255,))
        return im


def ellipse(cx, cy, rx, ry):
    pts = []
    for y in range(int(cy - ry - 1), int(cy + ry + 2)):
        for x in range(int(cx - rx - 1), int(cx + rx + 2)):
            if ((x - cx) / (rx + 0.01)) ** 2 + ((y - cy) / (ry + 0.01)) ** 2 <= 1.0:
                pts.append((x, y))
    return pts


def mix(a, b, t):
    a, b = (hx(a) if isinstance(a, str) else a), (hx(b) if isinstance(b, str) else b)
    return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))
