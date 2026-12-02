package game;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.image.BufferedImage;
import java.util.HashSet;
import java.util.Set;
import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.Timer;

@SuppressWarnings("serial")
public final class GamePanel extends JPanel {
    private static final int ROOM_WIDTH = 800;
    private static final int ROOM_HEIGHT = 600;

    private enum Screen {
        MENU,
        CONTROLS,
        PLAYING,
        VICTORY,
        DEFEAT
    }

    private static final int WORLD_PIXEL_SIZE = 2;
    private final BufferedImage worldFrame = new BufferedImage(
            ROOM_WIDTH / WORLD_PIXEL_SIZE, ROOM_HEIGHT / WORLD_PIXEL_SIZE,
            BufferedImage.TYPE_INT_RGB);

    private static final int RETRY_BUTTON_Y = 320;
    private Dungeon dungeon = new Dungeon(ROOM_WIDTH, ROOM_HEIGHT);
    private final Set<String> pressedKeys = new HashSet<>();
    private final Timer timer;
    private Screen screen = Screen.MENU;
    private boolean mouseShooting;
    private int mouseX;
    private int mouseY;
    private long previousFrameNanos;

    public GamePanel() {
        setPreferredSize(new Dimension(ROOM_WIDTH, ROOM_HEIGHT));
        setFocusable(true);
        installControls();
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                if (event.getButton() != MouseEvent.BUTTON1
                        && event.getButton() != MouseEvent.BUTTON3) {
                    return;
                }
                updateMousePosition(event);
                requestFocusInWindow();
                if (screen == Screen.PLAYING && event.getButton() == MouseEvent.BUTTON3) {
                    dungeon.meleeAttack(mouseX, mouseY);
                    checkRunEnd();
                } else if (event.getButton() != MouseEvent.BUTTON1) {
                    return;
                } else if (screen == Screen.MENU) {
                    handleMenuClick(event.getX(), event.getY());
                } else if (isRunOver()) {
                    if (getMenuButtonBounds(RETRY_BUTTON_Y).contains(event.getPoint())) {
                        retry();
                    }
                } else if (screen == Screen.CONTROLS) {
                    if (getControlsBackBounds().contains(event.getPoint())) {
                        screen = Screen.MENU;
                    }
                } else {
                    mouseShooting = true;
                    updateMousePosition(event);
                    requestFocusInWindow();

                }
            }

            @Override
            public void mouseReleased(MouseEvent event) {
                if (event.getButton() == MouseEvent.BUTTON1) {
                    mouseShooting = false;
                }
            }
        });
        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent event) {
                updateMousePosition(event);
            }

            @Override
            public void mouseDragged(MouseEvent event) {
                updateMousePosition(event);
            }
        });

        previousFrameNanos = System.nanoTime();
        timer = new Timer(16, event -> tick());
        timer.start();
    }

    private void tick() {
        long now = System.nanoTime();
        double deltaSeconds = Math.min((now - previousFrameNanos) / 1_000_000_000.0, 0.05);
        previousFrameNanos = now;

        if (screen != Screen.PLAYING) {
            repaint();
            return;
        }

        PlayerCharacter player = dungeon.getPlayer();
        double horizontal = (isPressed("D") ? 1 : 0) - (isPressed("A") ? 1 : 0);
        double vertical = (isPressed("S") ? 1 : 0) - (isPressed("W") ? 1 : 0);
        player.setMovement(horizontal, vertical);

        double aimX;
        double aimY;
        if (mouseShooting) {
            aimX = mouseX - player.getX();
            aimY = mouseY - player.getY();
        } else {
            aimX = (isPressed("RIGHT") ? 1 : 0) - (isPressed("LEFT") ? 1 : 0);
            aimY = (isPressed("DOWN") ? 1 : 0) - (isPressed("UP") ? 1 : 0);
        }
        boolean shooting = mouseShooting || aimX != 0 || aimY != 0;
        if (shooting) {
            player.setAim(aimX, aimY);
        }
        player.setShooting(shooting);
        dungeon.update(deltaSeconds);
        checkRunEnd();
        repaint();
    }

    private boolean isRunOver() {
        return screen == Screen.VICTORY || screen == Screen.DEFEAT;
    }

    private void checkRunEnd() {
        Room room = dungeon.getCurrentRoom();
        if (dungeon.getPlayer().getHealth() == 0) {
            screen = Screen.DEFEAT;
        } else if (room.getType() == RoomType.BOSS && room.areEnemiesDefeated()) {
            screen = Screen.VICTORY;
        } else {
            return;
        }
        pressedKeys.clear();
        mouseShooting = false;
    }

    private void retry() {
        dungeon = new Dungeon(ROOM_WIDTH, ROOM_HEIGHT);
        startPlaying();
        previousFrameNanos = System.nanoTime();
    }

    private boolean isPressed(String key) {
        return pressedKeys.contains(key);
    }

    private void updateMousePosition(MouseEvent event) {
        mouseX = event.getX();
        mouseY = event.getY();
    }

    private void installControls() {
        bindKey("pressed W", "W", true);
        bindKey("released W", "W", false);
        bindKey("pressed A", "A", true);
        bindKey("released A", "A", false);
        bindKey("pressed S", "S", true);
        bindKey("released S", "S", false);
        bindKey("pressed D", "D", true);
        bindKey("released D", "D", false);
        bindKey("pressed UP", "UP", true);
        bindKey("released UP", "UP", false);
        bindKey("pressed LEFT", "LEFT", true);
        bindKey("released LEFT", "LEFT", false);
        bindKey("pressed DOWN", "DOWN", true);
        bindKey("released DOWN", "DOWN", false);
        bindKey("pressed RIGHT", "RIGHT", true);
        bindKey("released RIGHT", "RIGHT", false);
        bindKey("pressed SPACE", "SPACE", true);
        bindKey("pressed E", "E", true);
        bindKey("released E", "E", false);
        bindKey("released SPACE", "SPACE", false);
        Runnable clearRoom = () -> {
            if (screen == Screen.PLAYING) {
                dungeon.getCurrentRoom().defeatAllEnemies();
                checkRunEnd();
                repaint();
            }
        };
        bind("ctrl pressed 0", "clearRoom", clearRoom);
        bind("ctrl pressed NUMPAD0", "clearRoom", clearRoom);
        bind("pressed R", "resetRun", () -> {
            if ((screen == Screen.PLAYING || isRunOver())
                    && !pressedKeys.contains("R")) {
                retry();
                pressedKeys.add("R");
            }
        });
        bindKey("released R", "R", false);
        bind("pressed ENTER", "ENTER", () -> {
            if (screen == Screen.MENU) {
                startPlaying();
            } else if (isRunOver()) {
                retry();
            }
        });
        bind("pressed ESCAPE", "ESCAPE", () -> {
            if (screen == Screen.CONTROLS) {
                screen = Screen.MENU;
            } else if (screen == Screen.PLAYING) {
                screen = Screen.MENU;
                mouseShooting = false;
                pressedKeys.clear();
            }
        });
    }

    private void bindKey(String keyStroke, String key, boolean pressed) {
        bind(keyStroke, keyStroke, () -> {
            if (pressed && screen == Screen.PLAYING) {
                boolean newlyPressed = pressedKeys.add(key);
                if (newlyPressed && "SPACE".equals(key)) {
                    dungeon.dash();
                } else if (newlyPressed && "E".equals(key)) {
                    dungeon.getCurrentRoom().activateItems();
                }
            } else {
                pressedKeys.remove(key);
            }
        });
    }

    private void bind(String keyStroke, String actionName, Runnable action) {
        InputMap inputMap = getInputMap(WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = getActionMap();
        inputMap.put(KeyStroke.getKeyStroke(keyStroke), actionName);
        actionMap.put(actionName, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                action.run();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        if (screen == Screen.MENU) {
            drawMenu(g);
            g.dispose();
            return;
        }
        if (screen == Screen.CONTROLS) {
            drawControlsScreen(g);
            g.dispose();
            return;
        }

        drawWorld(g, false);
        if (isRunOver()) {
            g.setColor(new Color(14, 22, 34, 195));
            g.fillRect(0, 0, ROOM_WIDTH, ROOM_HEIGHT);
            g.setColor(new Color(244, 226, 178));
            g.setFont(new Font(Font.SERIF, Font.BOLD, 44));
            drawCentered(g, screen == Screen.DEFEAT ? "Game over" : "Congratulations!", 245);
            g.setColor(Color.WHITE);
            g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 18));
            String result = screen == Screen.DEFEAT
                    ? "You fell in room " + dungeon.getCurrentRoomNumber() + "."
                    : "You defeated the Headmaster.";
            drawCentered(g, result, 280);
            drawMenuButton(g, "Retry", RETRY_BUTTON_Y);
            g.dispose();
            return;
        }
        g.setColor(Color.WHITE);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        g.drawString("Little Room", 16, 26);

        Room currentRoom = dungeon.getCurrentRoom();
        String roomText = "Room " + dungeon.getCurrentRoomNumber()
                        + " / " + dungeon.getNumberedRoomCount();
        int roomTextWidth = g.getFontMetrics().stringWidth(roomText);
        g.drawString(roomText, ROOM_WIDTH - 16 - roomTextWidth, 26);

        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        g.drawString("Move: WASD    Shoot: arrows or left mouse    Dash: Space    Melee: right mouse    Reset: R",
            16, 48);
        if (currentRoom.getType() == RoomType.TREASURE || currentRoom.getType() == RoomType.BOSS) {
            g.setColor(new Color(235, 205, 125));
            String treasureText = dungeon.getCurrentRoomType().getDisplayName();
            int treasureTextWidth = g.getFontMetrics().stringWidth(treasureText);
            g.drawString(treasureText, ROOM_WIDTH - 16 - treasureTextWidth, 48);
            g.setColor(Color.WHITE);
        }
        g.drawString("Shots in room: " + dungeon.getShotCount(), 16, 68);
        PlayerCharacter player = dungeon.getPlayer();
        drawMagazineStatus(g, player);
        SchoolItem highlightedItem = currentRoom.getTreasureItem();
        boolean itemCollected = currentRoom.isTreasureItemCollected();
        if (highlightedItem == null) {
            Room.ItemDisplay nearest = currentRoom.getNearestItem(
                    player.getX(), player.getY(), 100);
            if (nearest != null) {
                highlightedItem = nearest.getItem();
            }
        }
        if (highlightedItem != null) {
            g.setColor(highlightedItem.getRarityColor());
            String itemText = (itemCollected ? "Obtido: " : "Pegue: ")
                    + highlightedItem.getDisplayName() + " ("
                    + highlightedItem.getRarityName() + "): "
                    + highlightedItem.getDescription()
                    + (itemCollected ? "" : " — encoste para pegar");
            g.drawString(itemText, 16, 142);
            g.setColor(Color.WHITE);
        }
        int barX = 16;
        int barY = 82;
        int barWidth = Sprites.HUD_BAR_BACKGROUND.getWidth();
        int barHeight = Sprites.HUD_BAR_BACKGROUND.getHeight();
        g.drawImage(Sprites.HUD_BAR_BACKGROUND, barX, barY, null);
        int healthWidth = barWidth * player.getHealth() / player.getMaxHealth();
        if (healthWidth > 0) {
            g.drawImage(Sprites.HUD_BAR_FILL,
                    barX, barY, barX + healthWidth, barY + barHeight,
                    0, 0, healthWidth, barHeight, null);
        }
        g.setColor(Color.WHITE);
        g.drawString("HP: " + player.getHealth() + "/" + player.getMaxHealth(),
                barX + barWidth + 8, barY + 12);
        g.drawString("Speed: " + player.getMoveSpeed()
                + "    Damage: " + player.getDamage()
                + "    Attack: " + player.getAttackSpeed() + " shots/s",
                16, 118);
        SchoolItem pickup = player.currentPickup();
        if (pickup != null) {
            g.setColor(new Color(26, 19, 32, 245));
            g.fillRoundRect(250, 4, 300, 56, 12, 12);
            g.setFont(new Font(Font.SERIF, Font.BOLD, 20));
            g.setColor(pickup.getRarityColor());
            drawCentered(g, pickup.getDisplayName(), 29);
            g.setFont(new Font(Font.SANS_SERIF, Font.ITALIC, 14));
            g.setColor(Color.WHITE);
            drawCentered(g, pickup.getFlavorText().isEmpty()
                    ? pickup.getRarityName() : pickup.getFlavorText(), 49);
        }
        g.dispose();
    }

    private void drawWorld(Graphics2D graphics, boolean backgroundOnly) {
        Graphics2D world = worldFrame.createGraphics();
        world.scale(1.0 / WORLD_PIXEL_SIZE, 1.0 / WORLD_PIXEL_SIZE);
        world.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        world.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        if (backgroundOnly) {
            dungeon.drawStartingRoomBackground(world);
        } else {
            dungeon.getCurrentRoom().drawArtwork(world);
        }
        world.dispose();
        graphics.drawImage(worldFrame, 0, 0, ROOM_WIDTH, ROOM_HEIGHT, null);
        if (!backgroundOnly) {
            dungeon.getCurrentRoom().drawLabels(graphics);
        }
    }

    private void drawMenu(Graphics2D graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        drawWorld(g, true);
        g.setColor(new Color(14, 22, 34, 145));
        g.fillRect(0, 0, ROOM_WIDTH, ROOM_HEIGHT);

        g.setFont(new Font("Serif", Font.BOLD, 48));
        g.setColor(new Color(244, 226, 178));
        String title = "Isaacaias";
        int titleWidth = g.getFontMetrics().stringWidth(title);
        g.drawString(title, ROOM_WIDTH / 2 - titleWidth / 2, 210);

        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        g.setColor(new Color(210, 220, 218));
        String subtitle = "O salao celestial aguarda";
        int subtitleWidth = g.getFontMetrics().stringWidth(subtitle);
        g.drawString(subtitle, ROOM_WIDTH / 2 - subtitleWidth / 2, 238);

        drawMenuButton(g, "Jogar", 300);
        drawMenuButton(g, "Controles", 350);
        drawMenuButton(g, "Sair", 400);
        g.dispose();
    }

    private void drawCentered(Graphics2D graphics, String text, int y) {
        int width = graphics.getFontMetrics().stringWidth(text);
        graphics.drawString(text, (ROOM_WIDTH - width) / 2, y);
    }

    private void drawMenuButton(Graphics2D graphics, String label, int y) {
        java.awt.Rectangle bounds = getMenuButtonBounds(y);
        boolean hovered = bounds.contains(mouseX, mouseY);
        graphics.setColor(hovered
                ? new Color(230, 205, 145)
                : new Color(53, 72, 88));
        graphics.fillRoundRect(bounds.x, bounds.y, bounds.width, bounds.height, 8, 8);
        graphics.setColor(hovered
                ? new Color(88, 96, 98)
                : new Color(228, 218, 190));
        graphics.drawRoundRect(bounds.x, bounds.y, bounds.width, bounds.height, 8, 8);
        graphics.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        int labelWidth = graphics.getFontMetrics().stringWidth(label);
        graphics.drawString(label, ROOM_WIDTH / 2 - labelWidth / 2, y + 27);
    }

    private java.awt.Rectangle getMenuButtonBounds(int y) {
        return new java.awt.Rectangle(300, y, 200, 38);
    }

    private java.awt.Rectangle getControlsBackBounds() {
        return new java.awt.Rectangle(300, 515, 200, 38);
    }

    private void handleMenuClick(int x, int y) {
        if (getMenuButtonBounds(300).contains(x, y)) {
            startPlaying();
        } else if (getMenuButtonBounds(350).contains(x, y)) {
            screen = Screen.CONTROLS;
        } else if (getMenuButtonBounds(400).contains(x, y)) {
            javax.swing.SwingUtilities.getWindowAncestor(this).dispose();
            System.exit(0);
        }
    }

    private void startPlaying() {
        screen = Screen.PLAYING;
        pressedKeys.clear();
        mouseShooting = false;
        requestFocusInWindow();
    }

    private void drawControlsScreen(Graphics2D graphics) {
        drawWorld(graphics, true);
        graphics.setColor(new Color(14, 22, 34, 175));
        graphics.fillRect(0, 0, ROOM_WIDTH, ROOM_HEIGHT);
        graphics.setColor(new Color(238, 219, 165));
        graphics.setFont(new Font("Serif", Font.BOLD, 42));
        String title = "Controles";
        int titleWidth = graphics.getFontMetrics().stringWidth(title);
        graphics.drawString(title, ROOM_WIDTH / 2 - titleWidth / 2, 100);

        graphics.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 18));
        graphics.setColor(new Color(220, 228, 225));
        int y = 180;
        drawControlRow(graphics, "W A S D", "Mover", y);
        drawControlRow(graphics, "Setas", "Atirar", y += 48);
        drawControlRow(graphics, "Botao esquerdo", "Mirar e atirar", y += 48);
        drawControlRow(graphics, "Espaco / E", "Dash / usar itens ativos", y += 48);
        drawControlRow(graphics, "R / Esc", "Reiniciar / voltar ao menu", y += 48);

        java.awt.Rectangle backBounds = getControlsBackBounds();
        boolean hovered = backBounds.contains(mouseX, mouseY);
        graphics.setColor(hovered
                ? new Color(230, 205, 145)
                : new Color(53, 72, 88));
        graphics.fillRoundRect(backBounds.x, backBounds.y,
                backBounds.width, backBounds.height, 8, 8);
        graphics.setColor(hovered
                ? new Color(88, 96, 98)
                : new Color(228, 218, 190));
        graphics.drawRoundRect(backBounds.x, backBounds.y,
                backBounds.width, backBounds.height, 8, 8);
        graphics.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        String label = "Voltar";
        int labelWidth = graphics.getFontMetrics().stringWidth(label);
        graphics.drawString(label,
                ROOM_WIDTH / 2 - labelWidth / 2, backBounds.y + 27);
    }

    private void drawControlRow(Graphics2D graphics, String key, String action,
            int y) {
        graphics.setFont(new Font(Font.MONOSPACED, Font.BOLD, 16));
        graphics.setColor(new Color(238, 219, 165));
        graphics.drawString(key, 205, y);
        graphics.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 18));
        graphics.setColor(new Color(220, 228, 225));
        graphics.drawString(action, 390, y);
    }

    private void drawMagazineStatus(Graphics2D graphics, PlayerCharacter player) {
        int x = 210;
        int y = 58;
        int barWidth = 100;
        int barHeight = 10;
        graphics.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        graphics.setColor(Color.WHITE);
        graphics.drawString("Staff " + player.getMagazineAmmo()
            + "/" + player.getMagazineSize(), x, y + barHeight);
        int barX = x + 72;
        graphics.setColor(new Color(55, 55, 55));
        graphics.fillRect(barX, y, barWidth, barHeight);
        graphics.setColor(player.getOverheatCooldown() > 0
            ? new Color(225, 75, 55)
            : new Color(245, 175, 65));
        graphics.fillRect(barX, y,
            (int) Math.round(barWidth * player.getMagazineProgress()), barHeight);
        graphics.setColor(Color.WHITE);
        graphics.drawRect(barX, y, barWidth, barHeight);
        if (player.getOverheatCooldown() > 0) {
            double remaining = Math.ceil(player.getOverheatCooldown() * 10) / 10.0;
            graphics.setColor(new Color(255, 125, 100));
            graphics.drawString("OVERHEAT " + remaining + "s", barX + barWidth + 8,
                y + barHeight);
        }
        }

}


