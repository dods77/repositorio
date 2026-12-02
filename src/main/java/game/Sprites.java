package game;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;
import javax.imageio.ImageIO;

final class Sprites {
    private static final Path SOURCE_SPRITES =
            Path.of("src", "main", "resources", "sprites");

    private static final BufferedImage[][] CHURCH_FLOOR_TILES =
            loadSpriteSheet(load("environment/church_floor.png"), 40, 40);
    static final BufferedImage WALL_HORIZONTAL =
            load("environment/wall_horizontal.png");
    static final BufferedImage WALL_VERTICAL =
            load("environment/wall_vertical.png");
    static final BufferedImage DOOR = load("environment/door.png");
    static final BufferedImage LOCKED_DOOR =
            load("environment/door_locked.png");
    static final BufferedImage PEDESTAL = load("props/pedestal.png");
    static final BufferedImage TREASURE_RUG = load("props/treasure_rug.png");
    private static final BufferedImage[][] CHURCH_PROPS =
            loadSpriteSheet(load("props/church_props.png"), 64, 64);
    static final BufferedImage SHOT = load("projectiles/shot.png");
    static final BufferedImage MELEE_SLASH = load("effects/melee_slash.png");
    static final BufferedImage[] MELEE_SWING_FRAMES = {
        load("effects/melee_swing_0.png"),
        load("effects/melee_swing_1.png"),
        load("effects/melee_swing_2.png")
    };
    static final BufferedImage HUD_BAR_BACKGROUND =
            load("ui/hud_bar_background.png");
    static final BufferedImage HUD_BAR_FILL = load("ui/hud_bar_fill.png");

    private static final Map<Facing, BufferedImage[]> PLAYER_SPRITES =
            new EnumMap<>(Facing.class);
    private static final Map<Facing, BufferedImage[]> ENEMY_SPRITES =
            new EnumMap<>(Facing.class);

    private static final Map<Facing, BufferedImage[]> RANGED_SPRITES =
            new EnumMap<>(Facing.class);

    static {
        PLAYER_SPRITES.put(Facing.DOWN, new BufferedImage[] {
                load("characters/player/player_down_0.png"),
                load("characters/player/player_down_1.png")
        });
        PLAYER_SPRITES.put(Facing.UP, new BufferedImage[] {
                load("characters/player/player_up_0.png"),
                load("characters/player/player_up_1.png")
        });
        PLAYER_SPRITES.put(Facing.LEFT, new BufferedImage[] {
                load("characters/player/player_left_0.png"),
                load("characters/player/player_left_1.png")
        });
        PLAYER_SPRITES.put(Facing.RIGHT, new BufferedImage[] {
                load("characters/player/player_right_0.png"),
                load("characters/player/player_right_1.png")
        });

        for (Facing facing : Facing.values()) {
            ENEMY_SPRITES.put(facing, new BufferedImage[] {
                cultist(facing, 0, false), cultist(facing, 1, false)
            });
            RANGED_SPRITES.put(facing, new BufferedImage[] {
                cultist(facing, 0, true), cultist(facing, 1, true)
            });
        }
    }
    private Sprites() {
    }

    static BufferedImage player(Facing facing, int frame) {
        BufferedImage[] frames = PLAYER_SPRITES.get(facing);
        return frames[Math.floorMod(frame, frames.length)];
    }

    static BufferedImage enemy(Facing facing, int frame) {
        return ENEMY_SPRITES.get(facing)[Math.floorMod(frame, 2)];
    }

    static BufferedImage rangedEnemy(Facing facing, int frame) {
        return RANGED_SPRITES.get(facing)[Math.floorMod(frame, 2)];
    }

    private static BufferedImage cultist(Facing facing, int frame, boolean ranged) {
        BufferedImage master = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = master.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        Color ink = new Color(32, 21, 36);
        Color cloth = ranged ? new Color(88, 52, 110) : new Color(129, 47, 57);
        Color light = ranged ? new Color(153, 99, 169) : new Color(194, 85, 79);
        int turn = facing == Facing.LEFT ? -4 : facing == Facing.RIGHT ? 4 : 0;
        int step = frame == 0 ? 2 : -2;
        g.setColor(ink);
        g.fillRoundRect(17, 51 + step, 11, 9, 4, 4);
        g.fillRoundRect(36, 51 - step, 11, 9, 4, 4);
        g.fillPolygon(new int[] {12, 21, 43, 52, 45, 37, 26, 19},
                new int[] {53, 32, 32, 53, 56, 54, 57, 55}, 8);
        g.setColor(cloth);
        g.fillPolygon(new int[] {16, 23, 41, 48, 37, 26},
                new int[] {52, 34, 34, 52, 51, 54}, 6);
        g.setColor(light);
        g.drawLine(23, 40, 20, 50);
        g.drawLine(40, 38, 44, 49);
        g.translate(turn, 0);
        int[] hoodX = {13, 17, 28, 37, 47, 50, 39, 28, 15};
        int[] hoodY = {29, 17, 7, 9, 18, 30, 39, 41, 35};
        g.setColor(cloth);
        g.fillPolygon(hoodX, hoodY, hoodX.length);
        g.setColor(ink);
        g.drawPolygon(hoodX, hoodY, hoodX.length);
        g.setColor(light);
        g.drawLine(18, 21, 28, 11);
        if (facing != Facing.UP) {
            g.setColor(ink);
            g.fillOval(20 + turn, 21, 23, 13);
            g.setColor(ranged ? new Color(135, 243, 227) : new Color(255, 196, 99));
            if (facing != Facing.RIGHT) {
                g.fillOval(24 + turn, 25, 4, 3);
            }
            if (facing != Facing.LEFT) {
                g.fillOval(35 + turn, 25, 4, 3);
            }
            g.translate(-turn, 0);
            g.setColor(new Color(225, 180, 99));
            g.drawLine(27, 38, 32, 44);
            g.drawLine(37, 38, 32, 44);
            g.fillOval(30, 43, 5, 6);
        } else {
            g.drawLine(28, 15, 33, 33);
        }
        g.dispose();
        return resize(master, 32, 32, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
    }

    private static BufferedImage resize(BufferedImage source, int width,
            int height, Object interpolation) {
        BufferedImage result = new BufferedImage(width, height,
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = result.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, interpolation);
        g.drawImage(source, 0, 0, width, height, null);
        g.dispose();
        return result;
    }
    static BufferedImage churchFloor(int frame) {
        int tileCount = CHURCH_FLOOR_TILES.length
                * CHURCH_FLOOR_TILES[0].length;
        int index = Math.floorMod(frame, tileCount);
        return CHURCH_FLOOR_TILES[index / CHURCH_FLOOR_TILES[0].length]
                [index % CHURCH_FLOOR_TILES[0].length];
    }

    static BufferedImage churchProp(int frame) {
        int tileCount = CHURCH_PROPS.length * CHURCH_PROPS[0].length;
        int index = Math.floorMod(frame, tileCount);
        return CHURCH_PROPS[index / CHURCH_PROPS[0].length]
                [index % CHURCH_PROPS[0].length];
    }

    private static BufferedImage[][] loadSpriteSheet(BufferedImage sheet,
            int tileWidth, int tileHeight) {
        if (sheet.getWidth() % tileWidth != 0
                || sheet.getHeight() % tileHeight != 0) {
            throw new IllegalStateException("Sprite sheet dimensions must be "
                    + "multiples of the tile size");
        }
        int columns = sheet.getWidth() / tileWidth;
        int rows = sheet.getHeight() / tileHeight;
        BufferedImage[][] tiles = new BufferedImage[rows][columns];
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                tiles[row][column] = sheet.getSubimage(column * tileWidth,
                        row * tileHeight, tileWidth, tileHeight);
            }
        }
        return tiles;
    }

    private static BufferedImage load(String name) {
        String path = "/sprites/" + name;
        try (InputStream stream = open(name)) {
            if (stream == null) {
                throw new IllegalStateException("Missing sprite " + path
                        + ". Add it to src/main/resources/sprites.");
            }
            BufferedImage image = ImageIO.read(stream);
            if (image == null) {
                throw new IllegalStateException("Unsupported sprite format: " + path);
            }
            return image;
        } catch (IOException exception) {
            throw new IllegalStateException("Could not load sprite " + path, exception);
        }
    }

    private static InputStream open(String name) throws IOException {
        InputStream stream = Sprites.class.getResourceAsStream("/sprites/" + name);
        if (stream != null) {
            return stream;
        }

        Path sourceFile = SOURCE_SPRITES.resolve(name);
        if (Files.isRegularFile(sourceFile)) {
            return Files.newInputStream(sourceFile);
        }
        return null;
    }
}




