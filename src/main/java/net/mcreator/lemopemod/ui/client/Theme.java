package net.mcreator.lemopemod.ui.client;

/**
 * Les couleurs de chaque univers. Toutes les fenetres et le HUD les prennent ici :
 * pour retoucher un univers, il suffit de changer ses valeurs.
 * Couleurs au format 0xAARRGGBB.
 */
public enum Theme {
	/** Noir, or et rouge sang : couleurs exactes de l'amulette de mana (or #CCAA00, sang #490000 / #270000), des livres et du sang de terre. */
	NECROMANCIE(0xFF1A0808, 0xFF0A0303, 0xFFCCAA00, 0xFF7F6A00, 0xFF130808, 0xFFD6D6D6, 0xFF999999, 0xFFCCAA00,
			0xFF0A0303, 0xFF490000, 0xFF490000, 0xFF270000, 0xFFCCAA00, 0xFFCCAA00),
	/** Pierre de sable, cadre de jade, corail et or. */
	TORTUES(0xFFE8DCB6, 0xFFD6C594, 0xFF2E6B58, 0xFF1B4538, 0xFFF5ECD2, 0xFF2B2418, 0xFF6B5A38, 0xFFC4553A,
			0xFFB9A77A, 0xFF8A7A50, 0xFF2E6B58, 0xFF1B4538, 0xFFF5ECD2, 0xFF000000),
	/** Cuivre et bois sombre, braise ambree. */
	ALCHIMIE(0xFF3A2C20, 0xFF2D2219, 0xFFC0813F, 0xFF6E4220, 0xFF2A1A0C, 0xFFF3E2C4, 0xFFB89F7E, 0xFFFFB84D,
			0xFF1C140E, 0xFF6E4220, 0xFFC0813F, 0xFF6E4220, 0xFF2A1A0C, 0xFF000000),
	/** Sable, cuir et laiton, braise orangee (le clan des fennecs). */
	DESERT(0xFF3B2A1C, 0xFF24180F, 0xFFC9964A, 0xFF6B4A22, 0xFF2A1A0C, 0xFFF0DFC0, 0xFFB89F7E, 0xFFE0782E,
			0xFF1C130B, 0xFF7A5530, 0xFFB0602A, 0xFF6E3A18, 0xFFFFF0DC, 0xFF2A1A0C),
	/** Nuit etoilee violette, bord magenta. */
	VIDE(0xFF1E1440, 0xFF0C0A1A, 0xFF6B4FD8, 0xFF2B1F63, 0xFFF1ECFF, 0xFFE5DCFF, 0xFFB7A6E8, 0xFFD35CFF,
			0xFF05040C, 0xFFD35CFF, 0xFF2B1F63, 0xFF160F35, 0xFFE5DCFF, 0xFFD35CFF),
	/** Fer noir de Forge-Noire, cadre de bronze, runes orange (enclume runique des nains). */
	FORGE(0xFF2C2729, 0xFF151213, 0xFFB0703A, 0xFF5A3418, 0xFF1A1010, 0xFFEDE3D6, 0xFFA89A8C, 0xFFFFA032,
			0xFF100D0C, 0xFF5A4A40, 0xFF8A4A1E, 0xFF4A2810, 0xFFFFF0DC, 0xFF1A1010),
	/** Bois de ruche, feuillage et miel (herbier, ruche). */
	HERBIER(0xFF3B3220, 0xFF2A2416, 0xFF6F9A3A, 0xFF35501C, 0xFFF6F0D0, 0xFFF3E7C0, 0xFFB9A979, 0xFFF2B22A,
			0xFF1E1A10, 0xFF6F5A2A, 0xFF6F9A3A, 0xFF35501C, 0xFFF6F0D0, 0xFF000000),
	/** Bleu nuit et or de la Grande Guilde (carte d'aventurier, tableau des quetes, cite). */
	GUILDE(0xFF1E2A44, 0xFF0F1626, 0xFFD9A93A, 0xFF7A5A1A, 0xFF1A1206, 0xFFEDE6D2, 0xFF9AA4BC, 0xFFFFC94A,
			0xFF0B111E, 0xFF3A4A70, 0xFF2C4A86, 0xFF1A2C54, 0xFFFFF4D6, 0xFFD9A93A),
	/** Sang sombre, bronze et braise (baton du Dompteur : dragons et betes de guerre). */
	DRAGON(0xFF2E1412, 0xFF100706, 0xFFC4824A, 0xFF5A2C14, 0xFFFFE3BC, 0xFFF2DFCB, 0xFFB4988A, 0xFFFF8A3C,
			0xFF140807, 0xFF5E3324, 0xFF8A2C16, 0xFF4A140A, 0xFFFFE8D0, 0xFFC4824A),
	/** Nuit indigo, argent lilas et lueur turquoise (baton du Papillonnier). */
	PAPILLON(0xFF1F1B42, 0xFF0B0A1C, 0xFFB9ABE0, 0xFF4B3F7E, 0xFFF4EEFF, 0xFFE9E4FA, 0xFFA8A1CC, 0xFF5FE6D6,
			0xFF0C0A1E, 0xFF4B4480, 0xFF4A3C92, 0xFF281F58, 0xFFF4EEFF, 0xFFB9ABE0),
	/** Cuivre poli et vert-de-gris (collier Ligavox : les compagnons). */
	COMPAGNON(0xFF1B2C2A, 0xFF0A1312, 0xFFC27848, 0xFF5A2C18, 0xFFFFE6CE, 0xFFEDE6DA, 0xFF9DB0A8, 0xFF58DDB0,
			0xFF081110, 0xFF3F5E56, 0xFF9A5430, 0xFF552A16, 0xFFFFEEDC, 0xFFC27848),
	/** Encre brune sur parchemin (l'affiche ouverte au tableau des quetes). */
	PARCHEMIN(0xFFE2CCA0, 0xFFCDB484, 0xFF7A5A2E, 0xFF4E3618, 0xFF2E1E0E, 0xFF35230F, 0xFF75582F, 0xFF9A2A1C,
			0xFFB79C6A, 0xFF7A5A2E, 0xFF7A5A2E, 0xFF4E3618, 0xFFFFF4D6, 0xFF4E3618);

	public final int bgTop, bgBottom, frame, frameDark, plateText, text, muted, accent, slotBg, slotEdge, buttonBg, buttonShade,
			buttonText, buttonEdge;

	Theme(int bgTop, int bgBottom, int frame, int frameDark, int plateText, int text, int muted, int accent, int slotBg, int slotEdge,
			int buttonBg, int buttonShade, int buttonText, int buttonEdge) {
		this.bgTop = bgTop;
		this.bgBottom = bgBottom;
		this.frame = frame;
		this.frameDark = frameDark;
		this.plateText = plateText;
		this.text = text;
		this.muted = muted;
		this.accent = accent;
		this.slotBg = slotBg;
		this.slotEdge = slotEdge;
		this.buttonBg = buttonBg;
		this.buttonShade = buttonShade;
		this.buttonText = buttonText;
		this.buttonEdge = buttonEdge;
	}

	// couleurs communes
	public static final int OR = 0xFFD9A93A;
	public static final int OR_CLAIR = 0xFFFFE08A;
	public static final int OR_SOMBRE = 0xFF9A7420;
	public static final int DANGER = 0xFFFF5A5A;
	public static final int DANGER_FOND = 0xFF3A0F18;
	public static final int INV_FOND = 0xFF2A2A2E;
	public static final int INV_BORD = 0xFF5B5B63;
	public static final int INV_CASE = 0xFF161618;
	public static final int INV_TEXTE = 0xFFA9A9B3;
}
