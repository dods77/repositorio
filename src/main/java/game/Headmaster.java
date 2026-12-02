package game;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.util.List;

final class Headmaster extends Gilberto {
    private static final Color GOLD = new Color(255, 207, 93);
    private static final Color INK = new Color(42, 24, 53);
    private static final int WALL_INSET = Room.WALL_THICKNESS + 8;
    private final int roomWidth;
    private final int roomHeight;
    private static final double[][] TELEPORT_SPOTS = {
        {0.32, 0.67}, {0.70, 0.35}, {0.68, 0.74}, {0.30, 0.38}
    };
    private int nextSpot;
    private int volley;
    private double countdown = 1.1;

    Headmaster(int roomWidth, int roomHeight) {
        super(roomWidth * 0.62, roomHeight / 2.0, 48, 62, 3500);
        this.roomWidth = roomWidth;
        this.roomHeight = roomHeight;
    }

    @Override
    protected boolean isBoss() {
        return true;
    }

    void attack(double deltaSeconds, List<EnemyShot> shots) {
        if (isAsleep() || getHealth() == 0) {
            return;
        }
        countdown -= deltaSeconds;
        if (countdown > 0) {
            return;
        }
        if (volley % 2 == 0) {
            int count = getHealth() > getMaxHealth() / 2 ? 18 : 24;
            for (int i = 0; i < count; i++) {
                double angle = (i + volley * 0.17) * 2 * Math.PI / count;
                shots.add(new EnemyShot(x, y, 150 * Math.cos(angle),
                        150 * Math.sin(angle), 10, 3));
            }
        } else {
            drawCurtain(null, shots);
            if (!isRooted()) {
                setPosition(landingX(), landingY());
                nextSpot = (nextSpot + 1) % TELEPORT_SPOTS.length;
            }
        }
        volley++;
        countdown += getHealth() > getMaxHealth() / 2 ? 1.4 : 1.1;
    }

    private int landingX() {
        return (int) Math.round(roomWidth * TELEPORT_SPOTS[nextSpot][0]);
    }

    private int landingY() {
        return (int) Math.round(roomHeight * TELEPORT_SPOTS[nextSpot][1]);
    }

    // Preview and launch use the same positions so each warning is exact.
    private void drawCurtain(Graphics2D graphics, List<EnemyShot> shots) {
        boolean fromTop = volley % 4 == 1;
        int span = fromTop ? roomWidth : roomHeight;
        int gap = span * (volley % 8 < 4 ? 2 : 3) / 5;
        for (int p = WALL_INSET; p <= span - WALL_INSET; p += 20) {
            if (Math.abs(p - gap) < 52) {
                continue;
            }
            int sx = fromTop ? p : roomWidth - WALL_INSET;
            int sy = fromTop ? WALL_INSET : p;
            if (graphics != null) {
                graphics.fillRect(sx - 3, sy - 3, 6, 6);
            } else {
                shots.add(new EnemyShot(sx, sy, fromTop ? 0 : -185,
                        fromTop ? 185 : 0, 12, 4));
            }
        }
    }

    @Override
    public void draw(Graphics2D g) {
        int cx = (int) x;
        int cy = (int) y;
        g.setColor(GOLD);
        if (countdown < 1.1) {
            if (volley % 2 == 1) {
                drawCurtain(g, null);
                if (!isRooted()) {
                    int radius = 24 + (int) (countdown * 12);
                    g.setColor(Color.CYAN);
                    g.drawOval(landingX() - radius, landingY() - radius,
                            radius * 2, radius * 2);
                    g.drawOval(landingX() - 24, landingY() - 24, 48, 48);
                }
            } else {
                int radius = 30 + (int) (countdown * 18);
                g.drawOval(cx - radius, cy - radius, radius * 2, radius * 2);
            }
        }
        g.drawImage(Sprites.rangedEnemy(Facing.DOWN, 0), cx - 36, cy - 36,
                72, 72, null);
        g.setColor(isAsleep() ? Color.CYAN : GOLD);
        g.fillPolygon(new int[]{cx-17, cx-8, cx, cx+8, cx+17, cx+14, cx-14},
                new int[]{cy-34, cy-28, cy-40, cy-28, cy-34, cy-20, cy-20}, 7);
    }

    void drawHealth(Graphics2D g) {
        int left = roomWidth / 2 - 110;
        int top = roomHeight - 23;
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        String title = getHealth() == 0 ? "Headmaster defeated" : "The Headmaster";
        int textX = (roomWidth - g.getFontMetrics().stringWidth(title)) / 2;
        g.setColor(INK);
        g.fillRect(left - 2, top - 18, 224, 29);
        g.setColor(GOLD);
        g.drawString(title, textX, top - 4);
        g.drawRect(left, top, 220, 8);
        g.fillRect(left + 1, top + 1, 218 * getHealth() / getMaxHealth(), 7);
    }
}
