"""Le bucheron solitaire : la forme humaine du loup-garou.  Indices : memes habits, fer brise au poignet, griffures, yeux trop clairs."""
from geo import Model
from formes_fab import P, cote, lame, anneau, corne  # noqa: F401

AV = (0, 0, -1)


def build():
    m = Model('bucheron')
    m.bone('root', None, [0, 0, 0])
    c, t, h = 'corps', 'torse', 'tete'
    m.bone(c, 'root', [0, 12, 0])
    m.cube(c, [-4.4, 10.6, -2.4], [8.8, 3.2, 4.8], 'l_pantalon')
    m.cube(c, [-4.6, 12.6, -2.6], [9.2, 1.4, 5.2], 'l_cuir')
    m.cube(c, [-1.0, 12.4, -3.0], [2.0, 1.8, 0.8], 'l_boucle')
    m.cube(c, [3.0, 10.0, -3.0], [2.4, 2.8, 1.4], 'l_cuir')                     # bourse
    m.bone(t, c, [0, 13.4, 0])
    m.cube(t, [-4.4, 13.4, -2.4], [8.8, 5.2, 4.8], 'l_chemise')
    m.cube(t, [-4.9, 18.0, -2.8], [9.8, 6.2, 5.6], 'l_chemise')
    m.cube(t, [-1.4, 20.6, -3.0], [2.8, 3.8, 0.6], 'h_peau')                    # col ouvert
    m.cube(t, [-0.9, 20.4, -3.2], [1.8, 1.6, 0.4], 'h_poil')
    for s in (1, -1):
        m.mirror_group('br')
        m.cube(t, [2.4 if s > 0 else -3.8, 13.6, -3.1], [1.4, 10.8, 0.6], 'l_cuir')   # bretelles
        m.cube(t, [2.4 if s > 0 else -3.8, 13.6, 2.6], [1.4, 10.8, 0.6], 'l_cuir')
        m.cube(t, [1.4 if s > 0 else -3.0, 23.2, -3.1], [1.6, 1.8, 1.0], 'l_chemise', pivot=P(s, 2, 24, -3), rotation=[0, 0, s * 24])
        m.mirror_group(None)
    for k in range(3):                                                          # la chemise est griffee
        lame(m, t, [-3.6 + k * 1.1, 20.2 - k * 0.3, -2.95], [0.35, -1, 0], [0, 0, -1], 4.6 - k * 0.6, 0.7, 'h_cerne')
    m.bone(h, t, [0, 24.4, 0])
    m.cube(h, [-1.9, 23.6, -1.6], [3.8, 1.8, 3.4], 'h_peau')
    m.cube(h, [-3.7, 25.0, -3.7], [7.4, 7.4, 7.2], 'h_peau')
    m.cube(h, [-0.9, 27.2, -5.0], [1.8, 2.4, 1.6], 'h_nez')
    m.cube(h, [-4.0, 30.8, -4.0], [8.0, 2.6, 8.0], 'h_poil')                    # cheveux en bataille
    m.cube(h, [-4.1, 25.6, 0.6], [8.2, 6.4, 3.6], 'h_poil')
    for k in range(6):
        lame(m, h, [-3.4 + k * 1.36, 33.2, -3.4 + (k % 2)], [(k - 2.5) * 0.08, 0.35, 1], [0, 1, -0.3], 6.6, 2.2, 'h_meche')
        lame(m, h, [-3.4 + k * 1.36, 32.6 - (k % 2) * 0.4, -3.8], [(k - 2.5) * 0.16, -1, -0.2], [0, 0.2, -1], 2.8 + (k % 3) * 0.6, 2.0, 'h_meche')
        lame(m, h, [-3.4 + k * 1.36, 29.0, 4.2], [(k - 2.5) * 0.06, -1, 0.2], [0, 0.2, 1], 6.4 - (k % 2), 2.2, 'h_meche')
    m.cube(h, [-3.9, 24.2, -4.3], [7.8, 3.0, 3.6], 'h_poil')                    # barbe
    m.cube(h, [-2.4, 26.4, -4.6], [4.8, 1.1, 1.0], 'h_poil')
    m.cube(h, [-1.2, 26.0, -4.4], [2.4, 0.5, 0.3], 'h_cerne')
    for k in range(5):
        lame(m, h, [-3 + k * 1.5, 25.0, -4.4], [(k - 2) * -0.08, -1, 0.05], [0, 0.1, -1], 4.6 - abs(k - 2) * 0.7, 2.2, 'h_meche')
    for s in (1, -1):
        m.mirror_group('te')
        m.cube(h, [1.0 if s > 0 else -2.9, 28.3, -3.95], [1.9, 1.3, 0.5], 'h_blanc')
        m.cube(h, [1.2 if s > 0 else -2.4, 28.3, -4.05], [1.2, 1.3, 0.3], 'h_oeil')
        m.cube(h, [1.55 if s > 0 else -2.05, 28.5, -4.12], [0.5, 0.9, 0.2], 'h_pupille')
        m.cube(h, [1.0 if s > 0 else -2.9, 27.5, -3.85], [1.9, 0.8, 0.3], 'h_cerne')
        m.cube(h, [0.7 if s > 0 else -3.3, 29.7, -4.3], [2.6, 0.9, 0.8], 'h_poil', pivot=P(s, 2, 30, -4), rotation=[0, 0, s * 12])
        m.cube(h, [3.6 if s > 0 else -4.4, 27.4, -1.4], [0.8, 2.6, 1.8], 'h_peau')
        m.cube(h, [2.9 if s > 0 else -4.1, 25.2, -3.6], [1.2, 5.0, 3.6], 'h_poil')
        m.mirror_group(None)
        b, a, cu, ti = 'bras_' + cote(s), 'avbras_' + cote(s), 'cuisse_' + cote(s), 'tibia_' + cote(s)
        x = lambda x0, w: x0 if s > 0 else -x0 - w
        m.mirror_group('me')
        m.bone(b, t, P(s, 6.2, 22.8, 0))
        m.cube(b, [x(4.8, 4.0), 17.4, -2.2], [4.0, 6.9, 4.4], 'l_chemise')
        m.cube(b, [x(4.6, 4.4), 16.8, -2.4], [4.4, 1.6, 4.8], 'l_chemise')          # manche retroussee
        m.bone(a, b, P(s, 6.8, 17.4, 0))
        m.cube(a, [x(5.1, 3.4), 12.6, -1.8], [3.4, 5.2, 3.6], 'h_peau')
        for k in range(2):
            lame(m, a, P(s, 8.6, 17.0 - k * 1.8, -0.6 + k * 0.6), [0, -1, 0.1], [s, 0, 0], 3.2, 2.4, 'h_meche')
        m.cube(a, [x(5.2, 3.2), 9.8, -2.0], [3.2, 3.2, 3.6], 'h_peau')
        m.cube(a, [x(4.5, 1.2), 10.8, -2.2], [1.2, 2.2, 1.4], 'h_peau')
        m.bone(cu, c, P(s, 2.3, 12, 0))
        m.cube(cu, [x(0.15, 4.3), 5.8, -2.3], [4.3, 6.4, 4.6], 'l_pantalon')
        m.bone(ti, cu, P(s, 2.3, 6.2, 0))
        m.cube(ti, [x(0.3, 4.0), 3.6, -2.1], [4.0, 2.8, 4.2], 'l_pantalon')
        m.cube(ti, [x(0.1, 4.4), 0.8, -2.3], [4.4, 3.8, 4.6], 'h_botte')
        m.cube(ti, [x(0.0, 4.6), 3.9, -2.5], [4.6, 1.0, 5.0], 'l_cuir')
        m.cube(ti, [x(0.2, 4.2), 0.6, -3.9], [4.2, 2.2, 1.8], 'h_botte')
        m.cube(ti, [x(0.1, 4.4), 0.0, -4.0], [4.4, 0.8, 6.3], 'h_semelle')
        m.mirror_group(None)
    m.cube('cuisse_r', [-3.6, 6.4, -2.6], [2.4, 2.6, 0.5], 'l_cuir')              # genou rapiece
    m.cube('avbras_l', [4.9, 13.4, -2.0], [3.8, 2.4, 4.0], 'h_bandage')
    # le fer brise, au meme poignet que la bete
    anneau(m, 'avbras_r', [-6.8, 13.6, 0], [0, 1, 0], 2.3, 8, 1.6, 0.8, 'l_fer', AV)
    for k in range(3):
        l = k % 2
        m.cube('avbras_r', [-9.6 - 0.25 * l, 11.8 - k * 1.3, -0.5 - 0.2 * (1 - l)], [0.5 + 0.5 * l, 1.7, 1.0 - 0.5 * l], 'l_fer')
    return m
