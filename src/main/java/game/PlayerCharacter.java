package game;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayDeque;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class PlayerCharacter extends CharacterEntity {
    private static final String NAME = "Isaacaias";
    private static final int MAGAZINE_SIZE = 64;
    private static final double MAGAZINE_RECHARGE_RATE = 16;
    private static final double OVERHEAT_DURATION = 1;
    private static final int SHOT_SIZE = 10;
    private static final double SHOT_SPEED = 420;
    private static final double SLASH_DURATION = 0.18;
    private static final double DASH_DURATION = 0.14;
    private static final double DASH_COOLDOWN = 0.75;
    private static final double DASH_SPEED = 550;
    private static final double MELEE_COOLDOWN = 0.22;
    private static final double MELEE_RANGE = 80;
    private static final double MELEE_HALF_ANGLE = Math.PI / 3;
    private static final int MELEE_DAMAGE_MULTIPLIER = 10;

    private double aimX = 1;
    private double aimY;
    private double shotCooldown;
    private double magazineAmmo = MAGAZINE_SIZE;
    private double overheatCooldown;
    private boolean shooting;
    private final ArrayDeque<SchoolItem> pickupNotices = new ArrayDeque<>();
    private double noticeTime;
    private boolean katana;
    private boolean pocket;
    private boolean headphones;
    private boolean blade;
    private double pocketCooldown;
    private double headphonesCooldown;
    private double bladeCooldown;
    private PlayerCharacter twin;
    private boolean hasBackpack;
    private int projectileSize = SHOT_SIZE;
    private int sleepHitsPerEnemy;
    private int sleepBossHitsPerEnemy;
    private double sleepDuration;
    private double syringeChance;
    private DroneFamiliar droneFamiliar;
    private CompanionCat companionCat;
    private boolean hasRootShots;
    private int rootHitsPerEnemy;
    private int rootBossHitsPerEnemy;
    private boolean hasCapoeira;
    private boolean hasPoisonTrail;
    private static final double CAPOEIRA_CHARGE_SECONDS = 2.0;
    private static final double CAPOEIRA_PULSE_INTERVAL = 0.2;
    private static final int CAPOEIRA_RADIUS = 64;
    private static final int CAPOEIRA_HALF_WIDTH = 8;
    private double capoeiraCharge;
    private double capoeiraRingTime;
    private double capoeiraPulseDelay;
    private double rootDuration;
    private double dashTimer;
    private double dashCooldown;
    private double dashX;
    private double dashY;
    private double meleeCooldown;
    private double slashTimer;
    private double slashStartAngle;
    private boolean whiteMeleeSlash;
    private Facing facing = Facing.DOWN;
    private double walkTime;
    private int walkFrame;

    public PlayerCharacter(double x, double y) {
        super(x, y, 20, 29, 100, 220, 5, 3);
    }

    public void setAim(double horizontal, double vertical) {
        double length = Math.hypot(horizontal, vertical);
        if (length > 0) {
            aimX = horizontal / length;
            aimY = vertical / length;
        }
    }

    public void setShooting(boolean shooting) {
        if (this.shooting && !shooting) {
            if (capoeiraCharge >= CAPOEIRA_CHARGE_SECONDS) {
                capoeiraRingTime = 0.8;
                capoeiraPulseDelay = 0;
            }
            capoeiraCharge = 0;
        }
        this.shooting = shooting;
    }

    public int getMagazineAmmo() {
        return (int) Math.floor(magazineAmmo);
    }

    public int getMagazineSize() {
        return MAGAZINE_SIZE;
    }

    public double getOverheatCooldown() {
        return overheatCooldown;
    }

    public double getMagazineProgress() {
        return magazineAmmo / MAGAZINE_SIZE;
    }

    public void applyItem(SchoolItem item) {
        applyItemBonuses(item);
        hasBackpack |= item.hasBackpackCosmetic();
        item.applySpecialEffect(this);
    }

    private void applyItemBonuses(SchoolItem item) {
        increaseDamage(item.getDamageBonus());
        multiplyDamage(item.getDamageMultiplier());
        multiplyMoveSpeed(item.getMoveSpeedMultiplier());
        increaseMoveSpeed(item.getMoveSpeedBonus());
        multiplyAttackSpeed(item.getAttackSpeedMultiplier());
        increaseAttackSpeed(item.getAttackSpeedBonus());
        if (item.getMaxHealthChange() > 0) {
            increaseMaxHealth(item.getMaxHealthChange());
        } else if (item.getMaxHealthChange() < 0) {
            decreaseMaxHealth(-item.getMaxHealthChange());
        }
    }

    @Override
    public void update(double deltaSeconds) {
        if (hasCapoeira && shooting) {
            capoeiraCharge = Math.min(CAPOEIRA_CHARGE_SECONDS,
                    capoeiraCharge + deltaSeconds);
        }
        pocketCooldown = Math.max(0, pocketCooldown - deltaSeconds);
        headphonesCooldown = Math.max(0, headphonesCooldown - deltaSeconds);
        bladeCooldown = Math.max(0, bladeCooldown - deltaSeconds);
        if (!pickupNotices.isEmpty()) {
            noticeTime -= deltaSeconds;
            if (noticeTime <= 0) {
                pickupNotices.remove();
                noticeTime = 2;
            }
        }
        shotCooldown = Math.max(0, shotCooldown - deltaSeconds);
        if (overheatCooldown > 0) {
            overheatCooldown = Math.max(0, overheatCooldown - deltaSeconds);
            rechargeMagazine(deltaSeconds);
        } else if (!shooting) {
            rechargeMagazine(deltaSeconds);
        }
        dashCooldown = Math.max(0, dashCooldown - deltaSeconds);
        meleeCooldown = Math.max(0, meleeCooldown - deltaSeconds);
        slashTimer = Math.max(0, slashTimer - deltaSeconds);

        double facingX = shooting ? aimX : getMoveX();
        double facingY = shooting ? aimY : getMoveY();
        if (Math.abs(facingX) > 0.01 || Math.abs(facingY) > 0.01) {
            if (Math.abs(facingX) >= Math.abs(facingY)) {
                facing = facingX < 0 ? Facing.LEFT : Facing.RIGHT;
            } else {
                facing = facingY < 0 ? Facing.UP : Facing.DOWN;
            }
        }

        if (Math.abs(getMoveX()) > 0.01 || Math.abs(getMoveY()) > 0.01) {
            walkTime += deltaSeconds;
            walkFrame = (int) (walkTime * 8) % 2;
        } else {
            walkTime = 0;
            walkFrame = 0;
        }
    }

    public Room.Exit move(Room room, double deltaSeconds) {
        double halfWidth = width / 2.0;
        double halfHeight = height / 2.0;
        double dashSeconds = Math.min(deltaSeconds, dashTimer);
        double normalSeconds = deltaSeconds - dashSeconds;
        double nextX = x + dashX * DASH_SPEED * dashSeconds
                + getMoveX() * getMoveSpeed() * normalSeconds;
        double nextY = y + dashY * DASH_SPEED * dashSeconds
                + getMoveY() * getMoveSpeed() * normalSeconds;
        dashTimer = Math.max(0, dashTimer - deltaSeconds);
        double minX = Room.WALL_THICKNESS + halfWidth;
        double maxX = room.getWidth() - Room.WALL_THICKNESS - halfWidth;
        double minY = Room.WALL_THICKNESS + halfHeight;
        double maxY = room.getHeight() - Room.WALL_THICKNESS - halfHeight;

        nextY = Math.max(minY, Math.min(maxY, nextY));
        boolean inDoorway = Math.abs(nextY - room.getHeight() / 2.0)
                <= Room.DOOR_HALF_HEIGHT - halfHeight;

        if (nextX < minX && room.hasLeftDoor()
                && room.areEnemiesDefeated() && inDoorway) {
            x = nextX;
            y = nextY;
            return Room.Exit.LEFT;
        }
        if (nextX > maxX && room.hasRightDoor()
                && room.areEnemiesDefeated() && inDoorway) {
            x = nextX;
            y = nextY;
            return Room.Exit.RIGHT;
        }

        nextX = Math.max(minX, Math.min(maxX, nextX));
        room.moveEntityWithin(this, nextX, nextY);
        return Room.Exit.NONE;
    }

    public void dash() {
        if (dashCooldown > 0) {
            return;
        }

        double directionX = getMoveX();
        double directionY = getMoveY();
        if (Math.hypot(directionX, directionY) == 0) {
            switch (facing) {
                case DOWN:
                    directionY = 1;
                    break;
                case UP:
                    directionY = -1;
                    break;
                case LEFT:
                    directionX = -1;
                    break;
                case RIGHT:
                    directionX = 1;
                    break;
                default:
                    throw new IllegalStateException("Unknown facing direction");
            }
        }
        double length = Math.hypot(directionX, directionY);
        dashX = directionX / length;
        dashY = directionY / length;
        dashTimer = DASH_DURATION;
        dashCooldown = DASH_COOLDOWN;
    }

    public Shot tryShoot() {
        if (katana || !shooting || shotCooldown > 0) {
            return null;
        }

        if (overheatCooldown > 0 || magazineAmmo < 1) {
            return null;
        }
        shotCooldown = 0.00002 / getAttackSpeed();
        magazineAmmo--;
        if (magazineAmmo < 1) {
            overheatCooldown = OVERHEAT_DURATION;
        }
        double startX = x + aimX * (width / 2.0 + projectileSize);
        double startY = y + aimY * (height / 2.0 + projectileSize);
        boolean syringe = ThreadLocalRandom.current().nextDouble() < syringeChance;
        return new Shot(startX, startY, aimX * SHOT_SPEED, aimY * SHOT_SPEED,
                projectileSize, syringe, sleepHitsPerEnemy > 0, hasRootShots);
    }

    private void rechargeMagazine(double deltaSeconds) {
        magazineAmmo = Math.min(MAGAZINE_SIZE,
                magazineAmmo + MAGAZINE_RECHARGE_RATE * deltaSeconds);
    }

    public Shot tryShootWithDrone(List<Gilberto> enemies, double deltaSeconds) {
        if (droneFamiliar == null) {
            return null;
        }
        return droneFamiliar.tryShoot(this, enemies, deltaSeconds);
    }

    void increaseProjectileSize(double multiplier) {
        if (!Double.isFinite(multiplier) || multiplier <= 0) {
            throw new IllegalArgumentException("Projectile size multiplier must be positive");
        }
        projectileSize = Math.max(1, (int) Math.round(projectileSize * multiplier));
    }

    void enableSleepShots(int hitsPerEnemy, int bossHitsPerEnemy,
            double duration) {
        if (hitsPerEnemy <= 0 || bossHitsPerEnemy <= 0
                || !Double.isFinite(duration) || duration <= 0) {
            throw new IllegalArgumentException("Sleep shots require positive hits and duration");
        }
        sleepHitsPerEnemy = hitsPerEnemy;
        sleepBossHitsPerEnemy = bossHitsPerEnemy;
        sleepDuration = duration;
    }

    int getSleepHitsPerEnemy() {
        return sleepHitsPerEnemy;
    }

    int getSleepBossHitsPerEnemy() {
        return sleepBossHitsPerEnemy;
    }

    double getSleepDuration() {
        return sleepDuration;
    }

    double getRootDuration() {
        return rootDuration;
    }

    int getRootHitsPerEnemy() {
        return rootHitsPerEnemy;
    }

    int getRootBossHitsPerEnemy() {
        return rootBossHitsPerEnemy;
    }

    void enableSyringeShots(double chance) {
        if (!Double.isFinite(chance) || chance < 0 || chance > 1) {
            throw new IllegalArgumentException("Syringe chance must be between 0 and 1");
        }
        syringeChance = chance;
    }

    void enableDroneFamiliar() {
        if (droneFamiliar == null) {
            droneFamiliar = new DroneFamiliar();
        }
    }

    void enableRootShots(int hitsPerEnemy, int bossHitsPerEnemy,
            double duration) {
        if (hitsPerEnemy <= 0 || bossHitsPerEnemy <= 0
                || !Double.isFinite(duration) || duration <= 0) {
            throw new IllegalArgumentException(
                    "Root shots require positive hits and duration");
        }
        hasRootShots = true;
        rootHitsPerEnemy = hitsPerEnemy;
        rootBossHitsPerEnemy = bossHitsPerEnemy;
        rootDuration = duration;
    }

    void enableCapoeira() {
        hasCapoeira = true;
    }

    void enablePoisonTrail() {
        hasPoisonTrail = true;
    }

    void enableCatFamiliar() {
        if (companionCat == null) {
            companionCat = new CompanionCat(x, y);
        }
    }

    boolean hasPoisonTrail() {
        return hasPoisonTrail;
    }

    void updateCapoeiraRing(double deltaSeconds, List<Gilberto> gilbertos,
            List<Antonio> antonios) {
        double activeTime = Math.min(deltaSeconds, capoeiraRingTime);
        while (capoeiraPulseDelay + 1e-9 < activeTime) {
            damageOnRing(gilbertos);
            damageOnRing(antonios);
            capoeiraPulseDelay += CAPOEIRA_PULSE_INTERVAL;
        }
        capoeiraPulseDelay = Math.max(0, capoeiraPulseDelay - activeTime);
        capoeiraRingTime -= activeTime;
    }

    private void damageOnRing(List<? extends CharacterEntity> enemies) {
        for (CharacterEntity enemy : enemies) {
            double dx = Math.abs(enemy.getX() - x);
            double dy = Math.abs(enemy.getY() - y);
            double hw = enemy.getWidth() / 2.0;
            double hh = enemy.getHeight() / 2.0;
            double nearest = Math.hypot(Math.max(0, dx - hw), Math.max(0, dy - hh));
            double farthest = Math.hypot(dx + hw, dy + hh);
            if (nearest <= CAPOEIRA_RADIUS + CAPOEIRA_HALF_WIDTH
                    && farthest >= CAPOEIRA_RADIUS - CAPOEIRA_HALF_WIDTH) {
                enemy.takeDamage(getDamage());
            }
        }
    }

    public void updateCompanions(List<Gilberto> enemies, double deltaSeconds) {
        if (companionCat != null) {
            companionCat.update(this, enemies, deltaSeconds);
        }
    }

    public void collectItem(SchoolItem item) {
        applyItem(item);
        if (pickupNotices.isEmpty()) {
            noticeTime = 2;
        }
        pickupNotices.add(item);
    }

    SchoolItem currentPickup() {
        return pickupNotices.peek();
    }

    void enableKatana() {
        katana = true;
    }

    void swingKatana(List<Gilberto> gilbertos, List<Antonio> antonios) {
        if (katana && shooting && shotCooldown == 0) {
            shotCooldown = 1 / getAttackSpeed();
            attackForward(gilbertos, getDamage() * 2, MELEE_RANGE, MELEE_HALF_ANGLE);
            attackForward(antonios, getDamage() * 2, MELEE_RANGE, MELEE_HALF_ANGLE);
            showMeleeSlash(aimX, aimY);
        }
    }

    void enablePocket() {
        pocket = true;
    }

    void enableHeadphones() {
        headphones = true;
    }

    void enableBlade() {
        blade = true;
    }

    void activateItems(List<Gilberto> gilbertos, List<Antonio> antonios) {
        if (headphones && headphonesCooldown == 0) {
            headphonesCooldown = 5;
            attackForward(gilbertos, getDamage() * 3, 125, Math.PI);
            attackForward(antonios, getDamage() * 3, 125, Math.PI);
            showSpinningSlash();
        }
        if (blade && bladeCooldown == 0 && getHealth() > 5) {
            bladeCooldown = 3;
            takeDamage(5);
            attackForward(gilbertos, getDamage() * 5, MELEE_RANGE, MELEE_HALF_ANGLE);
            attackForward(antonios, getDamage() * 5, MELEE_RANGE, MELEE_HALF_ANGLE);
            showMeleeSlash(aimX, aimY);
        }
        if (pocket && pocketCooldown == 0) {
            pocketCooldown = 15;
            collectItem(SchoolItem.randomTreasureItem());
        }
    }

    void enableTwin() {
        if (twin == null) {
            twin = new PlayerCharacter(x, y);
        }
    }

    PlayerCharacter getTwin() {
        return twin;
    }

    Shot updateTwin(Room room, double deltaSeconds) {
        if (twin == null) {
            return null;
        }
        double targetX = Math.min(x + 28, room.getWidth() - Room.WALL_THICKNESS
                - twin.width / 2.0);
        if (Math.hypot(twin.x - x, twin.y - y) > 160) {
            twin.setPosition(x, y);
        }
        room.moveEntityWithin(twin, targetX, y);
        twin.setMovement(getMoveX(), getMoveY());
        twin.setAim(aimX, aimY);
        twin.setShooting(shooting);
        twin.update(deltaSeconds);
        return twin.tryShoot();
    }

    public boolean tryMeleeAttack(double horizontal, double vertical,
            List<Gilberto> gilbertos, List<Antonio> antonios) {
        if (Math.hypot(horizontal, vertical) == 0 || meleeCooldown > 0) {
            return false;
        }
        setAim(horizontal, vertical);
        meleeCooldown = MELEE_COOLDOWN;
        int meleeDamage = getDamage() * MELEE_DAMAGE_MULTIPLIER;
        boolean killedEnemy = attackForward(gilbertos, meleeDamage,
                MELEE_RANGE, MELEE_HALF_ANGLE);
        killedEnemy |= attackForward(antonios, meleeDamage,
                MELEE_RANGE, MELEE_HALF_ANGLE);
        showMeleeSlash(horizontal, vertical);
        if (killedEnemy) {
            magazineAmmo = MAGAZINE_SIZE;
            overheatCooldown = 0;
            shotCooldown = 0;
        }
        return killedEnemy;
    }

    public void drawCompanions(Graphics2D graphics) {
        if (companionCat != null) {
            companionCat.draw(graphics);
        }
    }

    void showSpinningSlash() {
        slashTimer = SLASH_DURATION;
        slashStartAngle = Math.atan2(aimY, aimX);
        whiteMeleeSlash = false;
    }

    private void showMeleeSlash(double horizontal, double vertical) {
        slashTimer = SLASH_DURATION;
        slashStartAngle = Math.atan2(vertical, horizontal);
        whiteMeleeSlash = true;
    }

    private void drawSlash(Graphics2D graphics) {
        if (slashTimer <= 0) {
            return;
        }
        Graphics2D slashGraphics = (Graphics2D) graphics.create();
        double progress = 1 - slashTimer / SLASH_DURATION;
        if (whiteMeleeSlash) {
            drawWhiteMeleeSlash(slashGraphics, progress);
            slashGraphics.dispose();
            return;
        }
        double easedProgress = 1 - Math.pow(1 - progress, 3);
        float opacity = (float) (1 - progress * 0.55);
        double scale = 0.8 + 0.2 * easedProgress;
        double rotation = slashStartAngle - Math.PI / 2;
        rotation += easedProgress * Math.PI * 2;
        slashGraphics.setComposite(AlphaComposite.SrcOver.derive(opacity));
        slashGraphics.translate(x, y);
        slashGraphics.rotate(rotation);
        slashGraphics.scale(scale, scale);
        slashGraphics.drawImage(Sprites.MELEE_SLASH, 0, -48, 96, 96, null);
        slashGraphics.dispose();
    }

    private void drawWhiteMeleeSlash(Graphics2D graphics, double progress) {
        int frameIndex = Math.min(Sprites.MELEE_SWING_FRAMES.length - 1,
                (int) (progress * Sprites.MELEE_SWING_FRAMES.length));
        BufferedImage frame = Sprites.MELEE_SWING_FRAMES[frameIndex];
        graphics.translate(x, y);
        graphics.rotate(slashStartAngle);
        double scale = 0.76 + progress * 0.08;
        graphics.scale(scale, scale);
        graphics.drawImage(frame, -40, -80, null);
    }

    private boolean attackForward(List<? extends CharacterEntity> enemies, int damage,
            double range, double halfAngle) {
        boolean killedEnemy = false;
        for (CharacterEntity enemy : enemies) {
            double offsetX = enemy.getX() - x;
            double offsetY = enemy.getY() - y;
            double distance = Math.hypot(offsetX, offsetY);
            if (distance <= range && distance > 0
                    && (aimX * offsetX + aimY * offsetY) / distance
                            >= Math.cos(halfAngle)) {
                boolean wasAlive = enemy.getHealth() > 0;
                enemy.takeDamage(damage);
                killedEnemy |= wasAlive && enemy.getHealth() == 0;
            }
        }
        return killedEnemy;
    }

    @Override
    public void draw(Graphics2D graphics) {
        drawArtwork(graphics);
        drawName(graphics);
    }

    void drawArtwork(Graphics2D graphics) {
        if (capoeiraRingTime > 0) {
            Graphics2D ring = (Graphics2D) graphics.create();
            ring.translate(x, y);
            ring.setColor(new Color(44, 13, 61, 215));
            ring.setStroke(new java.awt.BasicStroke(2 * CAPOEIRA_HALF_WIDTH));
            ring.drawOval(-CAPOEIRA_RADIUS, -CAPOEIRA_RADIUS,
                    2 * CAPOEIRA_RADIUS, 2 * CAPOEIRA_RADIUS);
            ring.setColor(new Color(218, 112, 238));
            ring.setStroke(new java.awt.BasicStroke(2));
            ring.drawOval(-CAPOEIRA_RADIUS, -CAPOEIRA_RADIUS,
                    2 * CAPOEIRA_RADIUS, 2 * CAPOEIRA_RADIUS);
            ring.dispose();
        }
        if (capoeiraCharge > 0) {
            graphics.setColor(Color.BLACK);
            graphics.fillRect((int) x - 12, (int) y + 18, 24, 4);
            graphics.setColor(capoeiraCharge >= CAPOEIRA_CHARGE_SECONDS
                    ? Color.WHITE : new Color(218, 112, 238));
            graphics.fillRect((int) x - 12, (int) y + 18,
                    (int) (24 * capoeiraCharge / CAPOEIRA_CHARGE_SECONDS), 4);
        }
        if (twin != null) {
            twin.drawArtwork(graphics);
            graphics.setColor(new Color(244, 191, 70));
            graphics.fillRect((int) twin.x - 6, (int) twin.y - 12, 12, 3);
        }
        BufferedImage sprite = Sprites.player(facing, walkFrame);
        int left = (int) Math.round(x - sprite.getWidth() / 2.0);
        int top = (int) Math.round(y - sprite.getHeight() / 2.0);
        graphics.drawImage(sprite, left, top, null);
        drawSlash(graphics);
        if (droneFamiliar != null) {
            droneFamiliar.draw(graphics);
        }
        drawCompanions(graphics);
        if (hasBackpack) {
            graphics.setColor(new Color(115, 72, 39));
            graphics.fillRoundRect((int) Math.round(x - 14),
                    (int) Math.round(y - 4), 10, 12, 3, 3);
            graphics.setColor(new Color(220, 180, 90));
            graphics.drawRect((int) Math.round(x - 11),
                    (int) Math.round(y - 1), 4, 3);
        }

    }

    void drawName(Graphics2D graphics) {
        int top = (int) Math.round(y - Sprites.player(facing, walkFrame).getHeight() / 2.0);
        graphics.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        graphics.setColor(Color.WHITE);
        int nameWidth = graphics.getFontMetrics().stringWidth(NAME);
        graphics.drawString(NAME, (int) Math.round(x) - nameWidth / 2, top - 5);
    }

}
