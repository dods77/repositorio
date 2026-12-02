package game;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;

public class Gilberto extends CharacterEntity {
    private static final double CONTACT_COOLDOWN = 1.0;

    private double contactCooldown;
    private double sleepTimer;
    private double rootTimer;
    private int sleepHitCount;
    private int rootHitCount;
    private Facing facing = Facing.LEFT;
    private double walkTime;
    private int walkFrame;

    public Gilberto(double x, double y) {
        this(x, y, 20, 31, 100);
    }

    protected Gilberto(double x, double y, int width, int height, int health) {
        super(x, y, width, height, health, 165, 10, 3);
    }

    @Override
    public void update(double deltaSeconds) {
        contactCooldown = Math.max(0, contactCooldown - deltaSeconds);
        sleepTimer = Math.max(0, sleepTimer - deltaSeconds);
        rootTimer = Math.max(0, rootTimer - deltaSeconds);
    }

    public void moveToward(PlayerCharacter player, Room room, double deltaSeconds) {
        if (sleepTimer > 0 || rootTimer > 0) {
            setMovement(0, 0);
            walkFrame = 0;
            return;
        }
        Point2D.Double waypoint = room.getNextWaypoint(this);
        if (waypoint == null) {
            setMovement(0, 0);
            walkFrame = 0;
            return;
        }

        double horizontal = waypoint.x - x;
        double vertical = waypoint.y - y;
        double distance = Math.hypot(horizontal, vertical);
        if (distance > 0) {
            setMovement(horizontal / distance, vertical / distance);
            updateFacing(horizontal, vertical, deltaSeconds);
        } else {
            setMovement(0, 0);
            walkFrame = 0;
            return;
        }

        double movementTime = Math.min(deltaSeconds, distance / getMoveSpeed());
        moveWithin(room, movementTime);
    }

    protected boolean isBoss() {
        return false;
    }

    protected boolean isRooted() {
        return rootTimer > 0;
    }

    protected boolean isAsleep() {
        return sleepTimer > 0;
    }

    public void tryDamageOnContact(PlayerCharacter player) {
        if (sleepTimer > 0) {
            return;
        }
        boolean touching = Math.abs(x - player.getX()) <= (width + player.getWidth()) / 2.0
                && Math.abs(y - player.getY()) <= (height + player.getHeight()) / 2.0;
        PlayerCharacter twin = player.getTwin();
        if (twin != null) {
            touching |= Math.abs(x - twin.getX()) <= (width + twin.getWidth()) / 2.0
                    && Math.abs(y - twin.getY()) <= (height + twin.getHeight()) / 2.0;
        }
        if (touching && contactCooldown <= 0) {
            player.takeDamage(1);
            contactCooldown = CONTACT_COOLDOWN;
        }
    }

    public void receiveShot(Shot shot, int damage, int sleepHitsRequired,
            int sleepBossHitsRequired, double sleepDuration,
            int rootHitsRequired, int rootBossHitsRequired,
            double rootDuration) {
        if (shot.isSyringe()) {
            takeDamage(isBoss() ? damage * 3 : getHealth());
        } else {
            takeDamage(damage);
        }
        if (shot.isSleepShot()) {
            int requiredHits = isBoss()
                    ? sleepBossHitsRequired : sleepHitsRequired;
            sleepHitCount++;
            if (sleepHitCount >= requiredHits) {
                sleepTimer = sleepDuration;
                sleepHitCount = 0;
            }
        }
        if (shot.isRootShot()) {
            int requiredHits = isBoss()
                    ? rootBossHitsRequired : rootHitsRequired;
            rootHitCount++;
            if (rootHitCount >= requiredHits) {
                rootTimer = Math.max(rootTimer, rootDuration);
                rootHitCount = 0;
            }
        }
    }

    @Override
    public void draw(Graphics2D graphics) {
        BufferedImage sprite = Sprites.enemy(facing, walkFrame);
        int left = (int) Math.round(x - sprite.getWidth() / 2.0);
        int top = (int) Math.round(y - sprite.getHeight() / 2.0);
        graphics.drawImage(sprite, left, top, null);
        if (sleepTimer > 0) {
            graphics.setColor(new Color(100, 210, 255));
            graphics.drawOval(left - 4, top - 4,
                    sprite.getWidth() + 8, sprite.getHeight() + 8);
        } else if (rootTimer > 0) {
            graphics.setColor(new Color(110, 220, 100));
            graphics.drawOval(left - 4, top - 4,
                    sprite.getWidth() + 8, sprite.getHeight() + 8);
        }
    }

    private void updateFacing(double horizontal, double vertical,
            double deltaSeconds) {
        if (Math.abs(horizontal) >= Math.abs(vertical)) {
            facing = horizontal < 0 ? Facing.LEFT : Facing.RIGHT;
        } else {
            facing = vertical < 0 ? Facing.UP : Facing.DOWN;
        }
        walkTime += deltaSeconds;
        walkFrame = (int) (walkTime * 7) % 2;
    }
}
