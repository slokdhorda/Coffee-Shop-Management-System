package com.coffeeshop.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

/**
 * High-performance vector icon factory for Java Aroma POS.
 * Renders anti-aliased 2D vector icons without relying on OS emoji fonts,
 * preventing any missing glyph square boxes ("tofu") across all platforms.
 */
public class IconFactory {

    public interface IconPainter {
        void paint(Graphics2D g2, int width, int height, Color color);
    }

    private static Icon makeIcon(int size, Color defaultColor, IconPainter painter) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                g2.translate(x, y);

                Color col = defaultColor;
                if (col == null && c != null) {
                    col = c.getForeground();
                }
                if (col == null) {
                    col = Color.DARK_GRAY;
                }

                painter.paint(g2, size, size, col);
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return size;
            }

            @Override
            public int getIconHeight() {
                return size;
            }
        };
    }

    // 1. INVENTORY / PACKAGE BOX ICON
    public static Icon createBoxIcon(int size, Color color) {
        return makeIcon(size, color, (g2, w, h, col) -> {
            g2.setColor(col);
            g2.setStroke(new BasicStroke(Math.max(1.5f, size * 0.08f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            float s = size;
            // 3D Isometric / Flat Box
            float x1 = s * 0.15f, y1 = s * 0.35f;
            float xMid = s * 0.50f, yTop = s * 0.15f, yMid = s * 0.45f, yBot = s * 0.85f;
            float x2 = s * 0.85f;

            // Top Lid Left
            Path2D topLid = new Path2D.Float();
            topLid.moveTo(xMid, yTop);
            topLid.lineTo(x2, y1);
            topLid.lineTo(xMid, yMid);
            topLid.lineTo(x1, y1);
            topLid.closePath();
            g2.draw(topLid);

            // Left Side
            Path2D leftSide = new Path2D.Float();
            leftSide.moveTo(x1, y1);
            leftSide.lineTo(xMid, yMid);
            leftSide.lineTo(xMid, yBot);
            leftSide.lineTo(x1, s * 0.75f);
            leftSide.closePath();
            g2.draw(leftSide);

            // Right Side
            Path2D rightSide = new Path2D.Float();
            rightSide.moveTo(xMid, yMid);
            rightSide.lineTo(x2, y1);
            rightSide.lineTo(x2, s * 0.75f);
            rightSide.lineTo(xMid, yBot);
            rightSide.closePath();
            g2.draw(rightSide);

            // Center tape line
            g2.drawLine((int)(s * 0.5f), (int)(yTop), (int)(s * 0.5f), (int)(yMid));
        });
    }

    // 2. COFFEE CUP ICON
    public static Icon createCoffeeCupIcon(int size, Color color) {
        return makeIcon(size, color, (g2, w, h, col) -> {
            g2.setColor(col);
            float strokeW = Math.max(1.6f, size * 0.08f);
            g2.setStroke(new BasicStroke(strokeW, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            float s = size;
            // Saucer
            g2.draw(new Line2D.Float(s * 0.15f, s * 0.85f, s * 0.85f, s * 0.85f));

            // Cup Body
            Path2D cup = new Path2D.Float();
            cup.moveTo(s * 0.22f, s * 0.38f);
            cup.lineTo(s * 0.72f, s * 0.38f);
            cup.curveTo(s * 0.72f, s * 0.78f, s * 0.22f, s * 0.78f, s * 0.22f, s * 0.38f);
            g2.draw(cup);

            // Cup Handle
            Path2D handle = new Path2D.Float();
            handle.moveTo(s * 0.72f, s * 0.44f);
            handle.curveTo(s * 0.88f, s * 0.44f, s * 0.88f, s * 0.64f, s * 0.68f, s * 0.66f);
            g2.draw(handle);

            // Steam Curls
            Path2D steam1 = new Path2D.Float();
            steam1.moveTo(s * 0.36f, s * 0.30f);
            steam1.curveTo(s * 0.32f, s * 0.22f, s * 0.40f, s * 0.18f, s * 0.36f, s * 0.12f);
            g2.draw(steam1);

            Path2D steam2 = new Path2D.Float();
            steam2.moveTo(s * 0.54f, s * 0.30f);
            steam2.curveTo(s * 0.50f, s * 0.22f, s * 0.58f, s * 0.18f, s * 0.54f, s * 0.12f);
            g2.draw(steam2);
        });
    }

    // 3. MENU / CATALOG ICON
    public static Icon createMenuIcon(int size, Color color) {
        return makeIcon(size, color, (g2, w, h, col) -> {
            g2.setColor(col);
            float strokeW = Math.max(1.6f, size * 0.08f);
            g2.setStroke(new BasicStroke(strokeW, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            float s = size;
            // Book / Catalog Sheet
            g2.draw(new RoundRectangle2D.Float(s * 0.20f, s * 0.14f, s * 0.60f, s * 0.74f, s * 0.15f, s * 0.15f));

            // Content lines
            g2.draw(new Line2D.Float(s * 0.34f, s * 0.34f, s * 0.66f, s * 0.34f));
            g2.draw(new Line2D.Float(s * 0.34f, s * 0.50f, s * 0.66f, s * 0.50f));
            g2.draw(new Line2D.Float(s * 0.34f, s * 0.66f, s * 0.54f, s * 0.66f));
        });
    }

    // 4. FINANCIAL CHART ICON
    public static Icon createFinanceIcon(int size, Color color) {
        return makeIcon(size, color, (g2, w, h, col) -> {
            g2.setColor(col);
            float s = size;
            float strokeW = Math.max(1.6f, size * 0.08f);
            g2.setStroke(new BasicStroke(strokeW, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            // Axis
            g2.draw(new Line2D.Float(s * 0.15f, s * 0.85f, s * 0.85f, s * 0.85f));
            g2.draw(new Line2D.Float(s * 0.15f, s * 0.15f, s * 0.15f, s * 0.85f));

            // 3 Bars
            g2.fill(new RoundRectangle2D.Float(s * 0.26f, s * 0.55f, s * 0.14f, s * 0.30f, 2, 2));
            g2.fill(new RoundRectangle2D.Float(s * 0.46f, s * 0.38f, s * 0.14f, s * 0.47f, 2, 2));
            g2.fill(new RoundRectangle2D.Float(s * 0.66f, s * 0.22f, s * 0.14f, s * 0.63f, 2, 2));
        });
    }

    // 5. SHOPPING CART ICON
    public static Icon createCartIcon(int size, Color color) {
        return makeIcon(size, color, (g2, w, h, col) -> {
            g2.setColor(col);
            float strokeW = Math.max(1.6f, size * 0.08f);
            g2.setStroke(new BasicStroke(strokeW, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            float s = size;
            Path2D cart = new Path2D.Float();
            cart.moveTo(s * 0.15f, s * 0.22f);
            cart.lineTo(s * 0.28f, s * 0.22f);
            cart.lineTo(s * 0.38f, s * 0.62f);
            cart.lineTo(s * 0.78f, s * 0.62f);
            cart.lineTo(s * 0.86f, s * 0.32f);
            cart.lineTo(s * 0.31f, s * 0.32f);
            g2.draw(cart);

            // Wheels
            g2.fill(new Ellipse2D.Float(s * 0.38f, s * 0.72f, s * 0.14f, s * 0.14f));
            g2.fill(new Ellipse2D.Float(s * 0.68f, s * 0.72f, s * 0.14f, s * 0.14f));
        });
    }

    // 6. POS TERMINAL / REGISTER ICON
    public static Icon createPosTerminalIcon(int size, Color color) {
        return makeIcon(size, color, (g2, w, h, col) -> {
            g2.setColor(col);
            float strokeW = Math.max(1.6f, size * 0.08f);
            g2.setStroke(new BasicStroke(strokeW, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            float s = size;
            // Screen
            g2.draw(new RoundRectangle2D.Float(s * 0.18f, s * 0.16f, s * 0.64f, s * 0.44f, 4, 4));
            // Stand
            g2.draw(new Line2D.Float(s * 0.50f, s * 0.60f, s * 0.50f, s * 0.74f));
            // Base
            g2.draw(new RoundRectangle2D.Float(s * 0.28f, s * 0.74f, s * 0.44f, s * 0.10f, 3, 3));
        });
    }

    // 7. USER / PERSON / MANAGER ICON
    public static Icon createUserIcon(int size, Color color) {
        return makeIcon(size, color, (g2, w, h, col) -> {
            g2.setColor(col);
            float strokeW = Math.max(1.6f, size * 0.08f);
            g2.setStroke(new BasicStroke(strokeW, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            float s = size;
            // Head
            g2.draw(new Ellipse2D.Float(s * 0.35f, s * 0.15f, s * 0.30f, s * 0.30f));

            // Shoulders
            Path2D shoulders = new Path2D.Float();
            shoulders.moveTo(s * 0.20f, s * 0.82f);
            shoulders.curveTo(s * 0.20f, s * 0.58f, s * 0.80f, s * 0.58f, s * 0.80f, s * 0.82f);
            g2.draw(shoulders);
        });
    }

    // 8. SIGN OUT / LOGOUT ICON
    public static Icon createSignOutIcon(int size, Color color) {
        return makeIcon(size, color, (g2, w, h, col) -> {
            g2.setColor(col);
            float strokeW = Math.max(1.6f, size * 0.08f);
            g2.setStroke(new BasicStroke(strokeW, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            float s = size;
            // Door / Bracket
            Path2D door = new Path2D.Float();
            door.moveTo(s * 0.50f, s * 0.20f);
            door.lineTo(s * 0.25f, s * 0.20f);
            door.lineTo(s * 0.25f, s * 0.80f);
            door.lineTo(s * 0.50f, s * 0.80f);
            g2.draw(door);

            // Arrow pointing right
            g2.draw(new Line2D.Float(s * 0.42f, s * 0.50f, s * 0.82f, s * 0.50f));
            g2.draw(new Line2D.Float(s * 0.68f, s * 0.36f, s * 0.82f, s * 0.50f));
            g2.draw(new Line2D.Float(s * 0.68f, s * 0.64f, s * 0.82f, s * 0.50f));
        });
    }

    // 9. REFRESH / SYNC ICON
    public static Icon createRefreshIcon(int size, Color color) {
        return makeIcon(size, color, (g2, w, h, col) -> {
            g2.setColor(col);
            float strokeW = Math.max(1.6f, size * 0.08f);
            g2.setStroke(new BasicStroke(strokeW, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            float s = size;
            // Arc 1
            Arc2D.Float arc1 = new Arc2D.Float(s * 0.20f, s * 0.20f, s * 0.60f, s * 0.60f, 45, 140, Arc2D.OPEN);
            g2.draw(arc1);
            // Arrowhead 1
            g2.draw(new Line2D.Float(s * 0.68f, s * 0.22f, s * 0.76f, s * 0.34f));
            g2.draw(new Line2D.Float(s * 0.62f, s * 0.36f, s * 0.76f, s * 0.34f));

            // Arc 2
            Arc2D.Float arc2 = new Arc2D.Float(s * 0.20f, s * 0.20f, s * 0.60f, s * 0.60f, 225, 140, Arc2D.OPEN);
            g2.draw(arc2);
            // Arrowhead 2
            g2.draw(new Line2D.Float(s * 0.32f, s * 0.78f, s * 0.24f, s * 0.66f));
            g2.draw(new Line2D.Float(s * 0.38f, s * 0.64f, s * 0.24f, s * 0.66f));
        });
    }

    // 10. SEARCH / MAGNIFIER ICON
    public static Icon createSearchIcon(int size, Color color) {
        return makeIcon(size, color, (g2, w, h, col) -> {
            g2.setColor(col);
            float strokeW = Math.max(1.6f, size * 0.08f);
            g2.setStroke(new BasicStroke(strokeW, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            float s = size;
            g2.draw(new Ellipse2D.Float(s * 0.18f, s * 0.18f, s * 0.44f, s * 0.44f));
            g2.draw(new Line2D.Float(s * 0.50f, s * 0.50f, s * 0.82f, s * 0.82f));
        });
    }

    // 11. PLUS / ADD ICON
    public static Icon createPlusIcon(int size, Color color) {
        return makeIcon(size, color, (g2, w, h, col) -> {
            g2.setColor(col);
            float strokeW = Math.max(1.8f, size * 0.12f);
            g2.setStroke(new BasicStroke(strokeW, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            float s = size;
            g2.draw(new Line2D.Float(s * 0.22f, s * 0.50f, s * 0.78f, s * 0.50f));
            g2.draw(new Line2D.Float(s * 0.50f, s * 0.22f, s * 0.50f, s * 0.78f));
        });
    }

    // 12. TRASH / REMOVE ICON
    public static Icon createTrashIcon(int size, Color color) {
        return makeIcon(size, color, (g2, w, h, col) -> {
            g2.setColor(col);
            float strokeW = Math.max(1.6f, size * 0.08f);
            g2.setStroke(new BasicStroke(strokeW, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            float s = size;
            // Lid
            g2.draw(new Line2D.Float(s * 0.20f, s * 0.28f, s * 0.80f, s * 0.28f));
            g2.draw(new Line2D.Float(s * 0.40f, s * 0.20f, s * 0.60f, s * 0.20f));

            // Can body
            Path2D can = new Path2D.Float();
            can.moveTo(s * 0.26f, s * 0.28f);
            can.lineTo(s * 0.32f, s * 0.82f);
            can.lineTo(s * 0.68f, s * 0.82f);
            can.lineTo(s * 0.74f, s * 0.28f);
            g2.draw(can);

            // Flute lines
            g2.draw(new Line2D.Float(s * 0.44f, s * 0.38f, s * 0.44f, s * 0.72f));
            g2.draw(new Line2D.Float(s * 0.56f, s * 0.38f, s * 0.56f, s * 0.72f));
        });
    }

    // 13. ALERT / WARNING ICON
    public static Icon createAlertIcon(int size, Color color) {
        return makeIcon(size, color, (g2, w, h, col) -> {
            g2.setColor(col);
            float strokeW = Math.max(1.6f, size * 0.08f);
            g2.setStroke(new BasicStroke(strokeW, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            float s = size;
            Path2D tri = new Path2D.Float();
            tri.moveTo(s * 0.50f, s * 0.16f);
            tri.lineTo(s * 0.86f, s * 0.80f);
            tri.lineTo(s * 0.14f, s * 0.80f);
            tri.closePath();
            g2.draw(tri);

            // Exclamation line & dot
            g2.draw(new Line2D.Float(s * 0.50f, s * 0.38f, s * 0.50f, s * 0.58f));
            g2.fill(new Ellipse2D.Float(s * 0.46f, s * 0.68f, s * 0.08f, s * 0.08f));
        });
    }

    // 14. WALLET / MONEY ICON
    public static Icon createWalletIcon(int size, Color color) {
        return makeIcon(size, color, (g2, w, h, col) -> {
            g2.setColor(col);
            float strokeW = Math.max(1.6f, size * 0.08f);
            g2.setStroke(new BasicStroke(strokeW, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            float s = size;
            // Wallet body
            g2.draw(new RoundRectangle2D.Float(s * 0.15f, s * 0.25f, s * 0.70f, s * 0.52f, 6, 6));

            // Flap / Clasp
            g2.draw(new RoundRectangle2D.Float(s * 0.55f, s * 0.38f, s * 0.32f, s * 0.26f, 4, 4));
            g2.fill(new Ellipse2D.Float(s * 0.62f, s * 0.48f, s * 0.08f, s * 0.08f));
        });
    }

    // 15. COLD BREW / ICED DRINK ICON
    public static Icon createColdDrinkIcon(int size, Color color) {
        return makeIcon(size, color, (g2, w, h, col) -> {
            g2.setColor(col);
            float strokeW = Math.max(1.6f, size * 0.08f);
            g2.setStroke(new BasicStroke(strokeW, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            float s = size;
            // Glass
            Path2D glass = new Path2D.Float();
            glass.moveTo(s * 0.26f, s * 0.28f);
            glass.lineTo(s * 0.34f, s * 0.82f);
            glass.lineTo(s * 0.66f, s * 0.82f);
            glass.lineTo(s * 0.74f, s * 0.28f);
            glass.closePath();
            g2.draw(glass);

            // Straw
            g2.draw(new Line2D.Float(s * 0.58f, s * 0.30f, s * 0.70f, s * 0.12f));

            // Ice cubes inside
            g2.draw(new RoundRectangle2D.Float(s * 0.36f, s * 0.44f, s * 0.12f, s * 0.12f, 2, 2));
            g2.draw(new RoundRectangle2D.Float(s * 0.50f, s * 0.56f, s * 0.12f, s * 0.12f, 2, 2));
        });
    }

    // 16. BAKERY / CROISSANT ICON
    public static Icon createBakeryIcon(int size, Color color) {
        return makeIcon(size, color, (g2, w, h, col) -> {
            g2.setColor(col);
            float strokeW = Math.max(1.6f, size * 0.08f);
            g2.setStroke(new BasicStroke(strokeW, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            float s = size;
            // Crescent croissant shape
            Path2D croissant = new Path2D.Float();
            croissant.moveTo(s * 0.16f, s * 0.68f);
            croissant.curveTo(s * 0.22f, s * 0.30f, s * 0.78f, s * 0.30f, s * 0.84f, s * 0.68f);
            croissant.curveTo(s * 0.68f, s * 0.52f, s * 0.32f, s * 0.52f, s * 0.16f, s * 0.68f);
            g2.draw(croissant);

            // Pastry ribs
            g2.draw(new Line2D.Float(s * 0.38f, s * 0.44f, s * 0.36f, s * 0.56f));
            g2.draw(new Line2D.Float(s * 0.50f, s * 0.38f, s * 0.50f, s * 0.54f));
            g2.draw(new Line2D.Float(s * 0.62f, s * 0.44f, s * 0.64f, s * 0.56f));
        });
    }

    // 17. TEA / LEAF ICON
    public static Icon createTeaIcon(int size, Color color) {
        return makeIcon(size, color, (g2, w, h, col) -> {
            g2.setColor(col);
            float strokeW = Math.max(1.6f, size * 0.08f);
            g2.setStroke(new BasicStroke(strokeW, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            float s = size;
            // Teacup
            Path2D cup = new Path2D.Float();
            cup.moveTo(s * 0.24f, s * 0.45f);
            cup.lineTo(s * 0.70f, s * 0.45f);
            cup.curveTo(s * 0.68f, s * 0.80f, s * 0.26f, s * 0.80f, s * 0.24f, s * 0.45f);
            g2.draw(cup);

            // Saucer
            g2.draw(new Line2D.Float(s * 0.18f, s * 0.84f, s * 0.76f, s * 0.84f));

            // Tea leaf on top
            Path2D leaf = new Path2D.Float();
            leaf.moveTo(s * 0.46f, s * 0.38f);
            leaf.curveTo(s * 0.40f, s * 0.20f, s * 0.56f, s * 0.16f, s * 0.58f, s * 0.26f);
            leaf.curveTo(s * 0.58f, s * 0.34f, s * 0.50f, s * 0.36f, s * 0.46f, s * 0.38f);
            g2.draw(leaf);
        });
    }

    // 18. RESTOCK / BOX-UP ARROW ICON
    public static Icon createRestockIcon(int size, Color color) {
        return makeIcon(size, color, (g2, w, h, col) -> {
            g2.setColor(col);
            float strokeW = Math.max(1.6f, size * 0.08f);
            g2.setStroke(new BasicStroke(strokeW, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            float s = size;
            // Box base
            Path2D tray = new Path2D.Float();
            tray.moveTo(s * 0.18f, s * 0.55f);
            tray.lineTo(s * 0.18f, s * 0.82f);
            tray.lineTo(s * 0.82f, s * 0.82f);
            tray.lineTo(s * 0.82f, s * 0.55f);
            g2.draw(tray);

            // Upward arrow
            g2.draw(new Line2D.Float(s * 0.50f, s * 0.68f, s * 0.50f, s * 0.20f));
            g2.draw(new Line2D.Float(s * 0.32f, s * 0.36f, s * 0.50f, s * 0.20f));
            g2.draw(new Line2D.Float(s * 0.68f, s * 0.36f, s * 0.50f, s * 0.20f));
        });
    }

    // 19. CHECKMARK / SUCCESS ICON
    public static Icon createCheckIcon(int size, Color color) {
        return makeIcon(size, color, (g2, w, h, col) -> {
            g2.setColor(col);
            float strokeW = Math.max(1.8f, size * 0.10f);
            g2.setStroke(new BasicStroke(strokeW, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            float s = size;
            // Circle
            g2.draw(new Ellipse2D.Float(s * 0.14f, s * 0.14f, s * 0.72f, s * 0.72f));

            // Check
            Path2D check = new Path2D.Float();
            check.moveTo(s * 0.30f, s * 0.50f);
            check.lineTo(s * 0.44f, s * 0.64f);
            check.lineTo(s * 0.70f, s * 0.36f);
            g2.draw(check);
        });
    }

    // 20. GRID / ALL ITEMS ICON
    public static Icon createGridIcon(int size, Color color) {
        return makeIcon(size, color, (g2, w, h, col) -> {
            g2.setColor(col);
            float s = size;
            float b = s * 0.26f;
            float r = 2;
            g2.fill(new RoundRectangle2D.Float(s * 0.18f, s * 0.18f, b, b, r, r));
            g2.fill(new RoundRectangle2D.Float(s * 0.56f, s * 0.18f, b, b, r, r));
            g2.fill(new RoundRectangle2D.Float(s * 0.18f, s * 0.56f, b, b, r, r));
            g2.fill(new RoundRectangle2D.Float(s * 0.56f, s * 0.56f, b, b, r, r));
        });
    }
}
