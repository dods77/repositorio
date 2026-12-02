package game;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public abstract class SchoolItem {
    private final String displayName;
    private final Rarity rarity;
    private final String description;
    private final int damageBonus;
    private final double moveSpeedBonus;
    private final double attackSpeedBonus;
    private final double damageMultiplier;
    private final double moveSpeedMultiplier;
    private final double attackSpeedMultiplier;
    private final int maxHealthChange;
    private final boolean backpackCosmetic;

    protected SchoolItem(String displayName, Rarity rarity, String description,
            int damageBonus, double moveSpeedBonus, double attackSpeedBonus) {
        this(displayName, rarity, description, damageBonus, moveSpeedBonus,
                attackSpeedBonus, 1, 1, 1, 0, false);
    }

    protected SchoolItem(String displayName, Rarity rarity, String description,
            int damageBonus, double moveSpeedBonus, double attackSpeedBonus,
            double damageMultiplier, double moveSpeedMultiplier,
            double attackSpeedMultiplier, int maxHealthChange,
            boolean backpackCosmetic) {
        this.displayName = displayName;
        this.rarity = rarity;
        this.description = description;
        this.damageBonus = damageBonus;
        this.moveSpeedBonus = moveSpeedBonus;
        this.attackSpeedBonus = attackSpeedBonus;
        this.damageMultiplier = damageMultiplier;
        this.moveSpeedMultiplier = moveSpeedMultiplier;
        this.attackSpeedMultiplier = attackSpeedMultiplier;
        this.maxHealthChange = maxHealthChange;
        this.backpackCosmetic = backpackCosmetic;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getFlavorText() {
        return switch (displayName) {
            case "Lasagna pingodoçe" -> "Afonso";
            case "Katana" -> "Alexandre M";
            case "Pistola do Dred" -> "Alexandre F";
            case "Óculos" -> "André";
            case "Pantufas" -> "Benicio";
            case "Golden Girl" -> "Dannyver";
            case "Cabelo" -> "Duarte";
            case "Bolso" -> "Marques";
            case "SQL Injection" -> "Guts";
            case "Fones" -> "Vilas";
            case "Halteres" -> "Guima";
            case "Mala" -> "Sintra";
            case "Melanina" -> "JP";
            case "Familiar de IA" -> "Lucas";
            case "Razorblade" -> "Leonardo";
            case "Gordura" -> "Marco";
            case "Carta de condução" -> "Martim";
            case "Capoeira" -> "Thiago";
            case "Malagetas" -> "Tiago";
            case "Joelho fudido" -> "Tomas C";
            case "Egosintrismo" -> "Tomas L";
            case "Familiar drone" -> "Xavier";
            default -> "";
        };
    }

    public String getRarityName() {
        return rarity.displayName;
    }

    public String getDescription() {
        return description;
    }

    public int getDamageBonus() {
        return damageBonus;
    }

    public double getMoveSpeedBonus() {
        return moveSpeedBonus;
    }

    public double getAttackSpeedBonus() {
        return attackSpeedBonus;
    }

    public double getDamageMultiplier() {
        return damageMultiplier;
    }

    public double getMoveSpeedMultiplier() {
        return moveSpeedMultiplier;
    }

    public double getAttackSpeedMultiplier() {
        return attackSpeedMultiplier;
    }

    public int getMaxHealthChange() {
        return maxHealthChange;
    }

    public boolean hasBackpackCosmetic() {
        return backpackCosmetic;
    }

    public Color getRarityColor() {
        return rarity.color;
    }

    public static List<SchoolItem> allItems() {
        return List.of(
                new CanetaItem(), new LapisItem(), new BorrachaItem(),
                new MalaItem(), new GorduraItem(), new JoelhoFudidoItem(),
                new OculosItem(), new PantufasItem(),
                new ReguaItem(), new CadernoItem(),
                new LasagnaPingodoceItem(), new HalteresItem(),
                new CabeloItem(), new CapoeiraItem(),
                new MalagetasItem(), new FamiliarIaItem(),
                new EstojoItem(), new CalculadoraItem(),
                new PistolaDoDredItem(), new TokenPirataItem(),
                new SqlInjectionItem(), new FamiliarDroneItem(),
                new MochilaItem(), new MarmitaItem(),
                new CebolaDaLancheiraItem(), new CintoDaEdFisicaItem(),
                new KatanaItem(), new GoldenGirlItem(), new BolsoItem(),
                new FonesItem(), new MelaninaItem(), new RazorbladeItem(),
                new CartaItem(), new EgosintrismoItem(), new BolaDeCriqueteItem(),
                new CogumeloDoLabItem());
    }

    static SchoolItem randomCommonItem() {
        return randomOf(new MelaninaItem(), new CanetaItem(), new LapisItem(), new BorrachaItem(),
                new MalaItem(), new GorduraItem(), new JoelhoFudidoItem(),
                new OculosItem(), new PantufasItem(),
                new CebolaDaLancheiraItem(), new CintoDaEdFisicaItem());
    }

    public static SchoolItem randomTreasureItem() {
        int roll = ThreadLocalRandom.current().nextInt(100);
        if (roll < 50) {
            return randomCommonItem();
        }
        if (roll < 80) {
            return randomOf(new ReguaItem(), new CadernoItem(),
                    new LasagnaPingodoceItem(), new HalteresItem(),
                    new CabeloItem(), new CapoeiraItem(),
                    new MalagetasItem(), new FamiliarIaItem(),
                    new KatanaItem(), new CartaItem(), new MarmitaItem());
        }
        if (roll < 95) {
            return randomOf(new EstojoItem(), new CalculadoraItem(),
                    new PistolaDoDredItem(), new TokenPirataItem(),
                    new SqlInjectionItem(), new FamiliarDroneItem(),
                    new BolsoItem(), new FonesItem(), new RazorbladeItem(),
                    new EgosintrismoItem(), new BolaDeCriqueteItem());
        }
        return randomOf(new GoldenGirlItem(), new MochilaItem(), new CogumeloDoLabItem());
    }

    public void draw(Graphics2D graphics, int centerX, int centerY) {
        draw(graphics, centerX, centerY, 31, 12);
    }

    public void draw(Graphics2D graphics, int centerX, int centerY,
            int labelBaselineOffset) {
        draw(graphics, centerX, centerY, labelBaselineOffset, 12);
    }

    public void draw(Graphics2D graphics, int centerX, int centerY,
            int labelBaselineOffset, int labelFontSize) {
        drawIcon(graphics, centerX, centerY);
        drawText(graphics, centerX, centerY, labelBaselineOffset, labelFontSize);
    }

    void drawIcon(Graphics2D graphics, int centerX, int centerY) {
        graphics.setColor(rarity.color);
        graphics.fillOval(centerX - 16, centerY - 16, 32, 32);
        graphics.setColor(Color.WHITE);
        graphics.drawOval(centerX - 16, centerY - 16, 32, 32);
    }

    void drawText(Graphics2D graphics, int centerX, int centerY,
            int labelBaselineOffset, int labelFontSize) {
        graphics.setColor(Color.WHITE);
        graphics.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
        String initial = displayName.substring(0, 1);
        int initialWidth = graphics.getFontMetrics().stringWidth(initial);
        graphics.drawString(initial, centerX - initialWidth / 2, centerY + 5);
        graphics.setFont(new Font(Font.SANS_SERIF, Font.BOLD, labelFontSize));
        int nameWidth = graphics.getFontMetrics().stringWidth(displayName);
        graphics.drawString(displayName, centerX - nameWidth / 2,
                centerY + labelBaselineOffset);
    }

    public void applySpecialEffect(PlayerCharacter player) {
    }

    private static SchoolItem randomOf(SchoolItem... items) {
        return items[ThreadLocalRandom.current().nextInt(items.length)];
    }

    public static final class CanetaItem extends SchoolItem {
        public CanetaItem() {
            super("Cravo votivo", Rarity.COMUM, "+2 dano", 2, 0, 0);
        }
    }

    public static final class LapisItem extends SchoolItem {
        public LapisItem() {
            super("Sandálias de romeiro", Rarity.COMUM, "+10 velocidade", 0, 10, 0);
        }
    }

    public static final class BorrachaItem extends SchoolItem {
        public BorrachaItem() {
            super("Sino de mão", Rarity.COMUM, "+0,5 velocidade de ataque", 0, 0, 0.5);
        }
    }

    public static final class ReguaItem extends SchoolItem {
        public ReguaItem() {
            super("Cruz de ferro", Rarity.INCOMUM, "+3 dano", 3, 0, 0);
        }
    }

    public static final class CadernoItem extends SchoolItem {
        public CadernoItem() {
            super("Capa de peregrino", Rarity.INCOMUM, "+20 velocidade", 0, 20, 0);
        }
    }

    public static final class EstojoItem extends SchoolItem {
        public EstojoItem() {
            super("Turíbulo", Rarity.RARO, "+4 dano e +0,5 velocidade de ataque", 4, 0, 0.5);
        }
    }

    public static final class CalculadoraItem extends SchoolItem {
        public CalculadoraItem() {
            super("Rosário", Rarity.RARO, "+1 dano e +1 velocidade de ataque", 1, 0, 1);
        }
    }

    public static final class MochilaItem extends SchoolItem {
        public MochilaItem() {
            super("Relicário", Rarity.LENDARIO, "+5 dano, +20 velocidade e +1 ataque",
                    5, 20, 1);
        }
    }

    public static final class MalaItem extends SchoolItem {
        public MalaItem() {
            super("Mala", Rarity.COMUM, "Cosmético: mochila decorativa",
                    0, 0, 0, 1, 1, 1, 0, true);
        }
    }

    public static final class GorduraItem extends SchoolItem {
        public GorduraItem() {
            super("Gordura", Rarity.COMUM, "+20 HP máximo, -10% velocidade",
                    0, 0, 0, 1, 0.9, 1, 20, false);
        }
    }

    public static final class JoelhoFudidoItem extends SchoolItem {
        public JoelhoFudidoItem() {
            super("Joelho fudido", Rarity.COMUM, "+25% dano, -10% velocidade",
                    0, 0, 0, 1.25, 0.9, 1, 0, false);
        }
    }

    public static final class LasagnaPingodoceItem extends SchoolItem {
        public LasagnaPingodoceItem() {
            super("Lasagna pingodoçe", Rarity.INCOMUM, "+50% dano, -20 HP máximo",
                    0, 0, 0, 1.5, 1, 1, -20, false);
        }
    }

    public static final class HalteresItem extends SchoolItem {
        public HalteresItem() {
            super("Halteres", Rarity.INCOMUM, "+50% dano",
                    0, 0, 0, 1.5, 1, 1, 0, false);
        }
    }

    public static final class PistolaDoDredItem extends SchoolItem {
        public PistolaDoDredItem() {
            super("Pistola do Dred", Rarity.RARO,
                    "2x dano, 0,6x velocidade de ataque",
                    0, 0, 0, 2, 1, 0.6, 0, false);
        }
    }

    public static final class TokenPirataItem extends SchoolItem {
        public TokenPirataItem() {
            super("Selo do culto", Rarity.RARO, "Raro; sem efeito",
                    0, 0, 0, 1, 1, 1, 0, false);
        }
    }

    public static final class OculosItem extends SchoolItem {
        public OculosItem() {
            super("Óculos", Rarity.COMUM, "+50% tamanho da bala, -10% velocidade, -20 HP",
                    0, 0, 0, 1, 0.9, 1, -20, false);
        }

        @Override
        public void applySpecialEffect(PlayerCharacter player) {
            player.increaseProjectileSize(1.5);
        }
    }

    public static final class PantufasItem extends SchoolItem {
        public PantufasItem() {
            super("Pantufas", Rarity.COMUM,
                    "5 tiros adormecem inimigos; 15 no chefe (2 s)",
                    0, 0, 0);
        }

        @Override
        public void applySpecialEffect(PlayerCharacter player) {
            player.enableSleepShots(5, 15, 2);
        }
    }

    public static final class SqlInjectionItem extends SchoolItem {
        public SqlInjectionItem() {
            super("SQL Injection", Rarity.RARO,
                    "2% de chance: seringa derrota inimigos comuns; causa 3x dano no chefe",
                    0, 0, 0);
        }

        @Override
        public void applySpecialEffect(PlayerCharacter player) {
            player.enableSyringeShots(0.02);
        }
    }

    public static final class FamiliarDroneItem extends SchoolItem {
        public FamiliarDroneItem() {
            super("Familiar drone", Rarity.RARO,
                    "Drone orbital que dispara contra inimigos", 0, 0, 0);
        }

        @Override
        public void applySpecialEffect(PlayerCharacter player) {
            player.enableDroneFamiliar();
        }
    }

    public static final class CabeloItem extends SchoolItem {
        public CabeloItem() {
            super("Cabelo", Rarity.INCOMUM,
                    "4 tiros prendem inimigos; 12 no chefe (2 s)", 0, 0, 0);
        }

        @Override
        public void applySpecialEffect(PlayerCharacter player) {
            player.enableRootShots(15, 30, 2);
        }
    }

    public static final class CapoeiraItem extends SchoolItem {
        public CapoeiraItem() {
            super("Capoeira", Rarity.INCOMUM,
                    "Segura o ataque por 2 s e larga para criar um anel de dano",
                    0, 0, 0);
        }

        @Override
        public void applySpecialEffect(PlayerCharacter player) {
            player.enableCapoeira();
        }
    }

    public static final class MalagetasItem extends SchoolItem {
        public MalagetasItem() {
            super("Malagetas", Rarity.INCOMUM,
                    "Deixa nuvens de veneno ao andar", 0, 0, 0);
        }

        @Override
        public void applySpecialEffect(PlayerCharacter player) {
            player.enablePoisonTrail();
        }
    }

    public static final class FamiliarIaItem extends SchoolItem {
        public FamiliarIaItem() {
            super("Familiar de IA", Rarity.INCOMUM,
                    "Gato familiar que segue e ataca inimigos próximos",
                    0, 0, 0);
        }

        @Override
        public void applySpecialEffect(PlayerCharacter player) {
            player.enableCatFamiliar();
        }
    }

    public static final class CebolaDaLancheiraItem extends SchoolItem {
        public CebolaDaLancheiraItem() {
            super("Vela de vigília", Rarity.COMUM,
                    "+1 velocidade de ataque", 0, 0, 1);
        }
    }

    public static final class CintoDaEdFisicaItem extends SchoolItem {
        public CintoDaEdFisicaItem() {
            super("Cordão de hábito", Rarity.COMUM, "+15 velocidade",
                    0, 15, 0);
        }
    }

    public static final class MarmitaItem extends SchoolItem {
        public MarmitaItem() {
            super("Pão da comunhão", Rarity.INCOMUM, "+25 HP máximo",
                    0, 0, 0, 1, 1, 1, 25, false);
        }
    }

    public static final class BolaDeCriqueteItem extends SchoolItem {
        public BolaDeCriqueteItem() {
            super("Martelo ritual", Rarity.RARO, "+75% dano",
                    0, 0, 0, 1.75, 1, 1, 0, false);
        }
    }

    public static final class CogumeloDoLabItem extends SchoolItem {
        public CogumeloDoLabItem() {
            super("Cálice do altar", Rarity.LENDARIO,
                    "+2 dano, +10 velocidade, +0,5 ataque e +20 HP máximo",
                    2, 10, 0.5, 1, 1, 1, 20, false);
        }
    }

    public static final class KatanaItem extends SchoolItem {
        public KatanaItem() {
            super("Katana", Rarity.INCOMUM, "Ataque físico na direção da mira", 0, 0, 0);
        }

        @Override
        public void applySpecialEffect(PlayerCharacter player) {
            player.enableKatana();
        }
    }

    public static final class GoldenGirlItem extends SchoolItem {
        public GoldenGirlItem() {
            super("Golden Girl", Rarity.LENDARIO, "Uma gémea acompanha os teus movimentos e dispara contigo", 0, 0, 0);
        }

        @Override
        public void applySpecialEffect(PlayerCharacter player) {
            player.enableTwin();
        }
    }

    public static final class BolsoItem extends SchoolItem {
        public BolsoItem() {
            super("Bolso", Rarity.RARO, "E: concede um item aleatório a cada 15 s", 0, 0, 0);
        }

        @Override
        public void applySpecialEffect(PlayerCharacter player) {
            player.enablePocket();
        }
    }

    public static final class FonesItem extends SchoolItem {
        public FonesItem() {
            super("Fones", Rarity.RARO, "E: onda de choque", 0, 0, 0);
        }

        @Override
        public void applySpecialEffect(PlayerCharacter player) {
            player.enableHeadphones();
        }
    }

    public static final class RazorbladeItem extends SchoolItem {
        public RazorbladeItem() {
            super("Razorblade", Rarity.RARO, "+1 ataque; E: golpe frontal por 5 HP", 0, 0, 1);
        }

        @Override
        public void applySpecialEffect(PlayerCharacter player) {
            player.enableBlade();
        }
    }

    public static final class CartaItem extends SchoolItem {
        public CartaItem() {
            super("Carta de condução", Rarity.INCOMUM, "+20 velocidade", 0, 20, 0);
        }
    }

    public static final class EgosintrismoItem extends SchoolItem {
        public EgosintrismoItem() {
            super("Egosintrismo", Rarity.RARO, "+3 dano", 3, 0, 0);
        }
    }

    public static final class MelaninaItem extends SchoolItem {
        public MelaninaItem() {
            super("Melanina", Rarity.COMUM, "+10 HP máximo", 0, 0, 0, 1, 1, 1, 10, false);
        }
    }

    protected enum Rarity {
        COMUM("Comum", new Color(165, 165, 165)),
        INCOMUM("Incomum", new Color(90, 190, 110)),
        RARO("Raro", new Color(85, 145, 235)),
        LENDARIO("Lendário", new Color(225, 175, 65));

        private final String displayName;
        private final Color color;

        Rarity(String displayName, Color color) {
            this.displayName = displayName;
            this.color = color;
        }
    }
}
