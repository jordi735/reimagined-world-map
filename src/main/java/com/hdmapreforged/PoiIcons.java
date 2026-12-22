package com.hdmapreforged;

import static com.hdmapreforged.IconLayer.*;
import static java.awt.BasicStroke.*;
import static java.awt.image.BufferedImage.*;
import static java.awt.geom.AffineTransform.*;
import static java.awt.RenderingHints.*;
import static java.lang.Math.*;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.util.*;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.*;
import net.runelite.client.util.ImageUtil;

/** Vector map icons, so they stay sharp at every zoom level and interface scale. */
class PoiIcons {
    static void antialias(Graphics2D g) {
        g.setRenderingHint(KEY_ANTIALIASING, VALUE_ANTIALIAS_ON);
    }

    static void smoothText(Graphics2D g) {
        g.setRenderingHint(KEY_TEXT_ANTIALIASING, VALUE_TEXT_ANTIALIAS_ON);
    }

    static void pixelArt(Graphics2D g) {
        interpolate(g, true);
    }

    static void interpolate(Graphics2D g, boolean nearest) {
        g.setRenderingHint(KEY_INTERPOLATION, nearest
            ? VALUE_INTERPOLATION_NEAREST_NEIGHBOR : VALUE_INTERPOLATION_BILINEAR);
    }

    /** Rendered badges by type, size and screen scale. */
    static final Map<Long, BufferedImage> SPRITES = new ConcurrentHashMap<>();
    /** The pixels they hold together: zooming makes a size per quarter pixel, and 4000 large ones were tens of MB. */
    static final AtomicLong SPRITE_PIXELS = new AtomicLong();

    /**
     * {@link #paint} from a cached image: painting hundreds of badges shape by shape was most of a frame's cost.
     * {@code picture}: the game's ({@link Poi#picture}), a spell's sprite or an item's (our own pixel art of it, or in a
     * frame), drawn instead once it is had.
     * {@code emphasis}: 0 none, 1 the selected's ring, 2 the hovered's or a group member's.
     */
    static void paintCached(Graphics2D g, PoiType type, int picture, double cx, double cy, double size, int emphasis,
        boolean locked) {
        var back = MapView.upright(g, cx, cy);
        var transform = g.getTransform();
        double device = device(transform);
        // Quarter pixels of badge size, so zooming changes the image in small steps.
        int quarter = (int) round(size * 4);
        var sprite = picture(picture);
        long key = (long) (sprite == null ? 0 : (picture < 0 ? ~picture | 0x20000 : picture) & 0x3ffff) << 46
            | (long) type.ordinal() << 40
            | (locked ? 1L << 39 : 0) | (long) quarter << 16 | round(device * 10) << 2 | emphasis;
        double drawnSize = quarter / 4.0;
        // Room around the badge for the emphasis ring.
        double extent = drawnSize + (ceil(drawnSize * 0.35) + 2) * 2;
        var cached = SPRITES.get(key);
        if (cached == null) {
            // At most 4000 sprites and 4 million pixels.
            if (SPRITES.size() > 4000 || SPRITE_PIXELS.get() > 4_000_000) {
                SPRITES.clear();
                SPRITE_PIXELS.set(0);
            }
            cached = sprite(extent, extent, device,
                sg -> paint(sg, type, sprite, picture < 0, extent / 2, extent / 2, drawnSize, RINGS[emphasis], locked));
            SPRITES.put(key, cached);
            SPRITE_PIXELS.addAndGet((long) cached.getWidth() * cached.getHeight());
        }
        blit(g, transform, cached, cx - extent / 2, cy - extent / 2);
        if (back != null) {
            g.setTransform(back);
        }
    }

    /** The game's pictures by {@link Poi#picture} for the Icons panel, as the game has them; {@link #NONE} while asked for. */
    static final Map<Integer, BufferedImage> PICTURES = new ConcurrentHashMap<>();
    static final BufferedImage NONE = new BufferedImage(1, 1, TYPE_INT_ARGB);
    /** Asks the game for a picture (an item's, or a sprite's as ~id), calling back with it on any thread. */
    static volatile BiConsumer<Integer, Consumer<BufferedImage>> load = (id, done) -> { };
    /** Each picture had, so the maps are drawn again. */
    static volatile Runnable loaded = () -> { };

    /** Null while not had (asked for once): our own pixel art of it from {@code pictures/} if we have one, else the game's. */
    static BufferedImage picture(int id) {
        if (id == 0) {
            return null;
        }
        if (PICTURES.putIfAbsent(id, NONE) == null) {
            var own = "pictures/" + id + ".png";
            try (var in = PoiIcons.class.getResourceAsStream(own)) {
                if (in != null) {
                    PICTURES.put(id, ImageUtil.loadImageResource(PoiIcons.class, own));
                    return PICTURES.get(id);
                }
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
            load.accept(id, image -> {
                if (image == null) {
                    return;
                }
                PICTURES.put(id, image);
                loaded.run();
            });
        }
        var had = PICTURES.get(id);
        return had == NONE ? null : had;
    }

    /** Draws a screen-resolution sprite on whole screen pixels: at fractions Java2D resamples it each draw (slow). */
    static void blit(Graphics2D g, BufferedImage sprite, double x, double y) {
        blit(g, g.getTransform(), sprite, x, y);
    }

    /** {@code transform}: the graphics' own. */
    static void blit(Graphics2D g, AffineTransform transform, BufferedImage sprite, double x, double y) {
        double tx = transform.getTranslateX(), ty = transform.getTranslateY();
        if (transform.getType() <= TYPE_TRANSLATION && tx == rint(tx) && ty == rint(ty)) {
            // Screen scale 1 on whole pixels: drawn in place, without swapping the transform (costly).
            g.drawImage(sprite, (int) round(x), (int) round(y), null);
            return;
        }
        if ((transform.getType() & (TYPE_GENERAL_ROTATION | TYPE_QUADRANT_ROTATION | TYPE_GENERAL_TRANSFORM | TYPE_FLIP)) != 0) {
            double device = device(transform);
            var place = new AffineTransform(transform);
            place.translate(x, y);
            place.scale(1 / device, 1 / device);
            g.drawImage(sprite, place, null);
            return;
        }
        long sx = round(transform.getScaleX() * x + tx), sy = round(transform.getScaleY() * y + ty);
        g.setTransform(getTranslateInstance(sx, sy));
        g.drawImage(sprite, 0, 0, null);
        g.setTransform(transform);
    }

    /** A white dot with a coloured rim, marking where a line ends; from a cached image. */
    static void paintDot(Graphics2D g, double cx, double cy, Color rim) {
        double device = device(g.getTransform());
        long key = (1L << 62) | ((rim.getRGB() & 0xffffffffL) << 8) | (int) round(device * 10);
        double extent = 13;
        blit(g, SPRITES.computeIfAbsent(key, k -> sprite(extent, extent, device, sg -> {
            var dot = new Ellipse2D.Double(extent / 2 - 4.5, extent / 2 - 4.5, 9, 9);
            sg.setColor(Color.WHITE);
            sg.fill(dot);
            sg.setColor(rim);
            sg.setStroke(new BasicStroke(2f));
            sg.draw(dot);
        })), cx - extent / 2, cy - extent / 2);
    }

    /**
     * A game sprite with the game's sign for what one cannot use yet, in its own pixels as the game draws it: red on the
     * pixels just inside its outline, all round, and a band three pixels wide from top right to bottom left. Once per
     * sprite.
     */
    static BufferedImage locked(BufferedImage icon) {
        return LOCKED_SPRITES.computeIfAbsent(icon, k -> {
            int w = icon.getWidth(), h = icon.getHeight();
            return raster(w, h, (x, y) -> {
                boolean red = drawn(icon, x, y) && !edge(icon, x, y) && (abs(x + y - (w + h - 2) / 2.0) <= 1
                    || edge(icon, x + 1, y) || edge(icon, x - 1, y) || edge(icon, x, y + 1) || edge(icon, x, y - 1));
                return red ? LOCKED.getRGB() : icon.getRGB(x, y);
            });
        });
    }

    /** ARGB pixels by row, avoiding a colour conversion per pixel and a second whole image in memory. */
    static BufferedImage raster(int width, int height, IntBinaryOperator pixel) {
        var image = new BufferedImage(width, height, TYPE_INT_ARGB);
        var row = new int[width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                row[x] = pixel.applyAsInt(x, y);
            }
            image.getRaster().setDataElements(0, y, width, 1, row);
        }
        return image;
    }

    /** Whether the pixel is on the sprite's outline: drawn, beside one that is not. */
    static boolean edge(BufferedImage icon, int x, int y) {
        return drawn(icon, x, y)
            && !(drawn(icon, x + 1, y) && drawn(icon, x - 1, y) && drawn(icon, x, y + 1) && drawn(icon, x, y - 1));
    }

    static boolean drawn(BufferedImage icon, int x, int y) {
        return x >= 0 && y >= 0 && x < icon.getWidth() && y < icon.getHeight() && icon.getRGB(x, y) >>> 24 != 0;
    }

    static final Map<BufferedImage, BufferedImage> LOCKED_SPRITES = Collections.synchronizedMap(new WeakHashMap<>());
    static final Color LOCKED = new Color(0xe61414);

    /** Screen pixels per unit, clamped to a sane range; shared with {@link TextSprites}. */
    static double device(AffineTransform transform) {
        return max(1, min(4, abs(transform.getScaleX())));
    }

    /** A picture of {@code width} by {@code height} units, {@code device} pixels a unit (rounded up), drawn antialiased. */
    static BufferedImage sprite(double width, double height, double device, Consumer<Graphics2D> draw) {
        var sprite = new BufferedImage((int) ceil(width * device), (int) ceil(height * device), TYPE_INT_ARGB);
        var sg = sprite.createGraphics();
        antialias(sg);
        sg.scale(device, device);
        draw.accept(sg);
        sg.dispose();
        return sprite;
    }

    static void clearCache() {
        SPRITES.clear();
        SPRITE_PIXELS.set(0);
        PICTURES.clear();
        // Keyed by the icons cleared here, which would stay reachable through their rings.
        OUTLINES.clear();
    }

    /**
     * {@code sprite} once had: a game sprite ({@code game}) or our own picture of an item as pixel art of a game icon's
     * size, else an item's picture in a frame; none, the type's icon.
     */
    static void paint(Graphics2D g, PoiType type, BufferedImage sprite, boolean game, double cx, double cy, double size,
        Color ring, boolean locked) {
        if (sprite == null) {
            paint(g, type, cx, cy, size, ring, locked);
        } else if (game || sprite.getWidth() == ICON_PIXELS) {
            paintGameIcon(g, sprite, cx, cy, size, ring);
        } else {
            paintPicture(g, sprite, cx, cy, size, ring);
        }
    }

    /** The game's own map icon for the type if it has one, else our badge for it, pixel art of the same size. */
    static void paint(Graphics2D g, PoiType type, double cx, double cy, double size, Color ring, boolean locked) {
        BufferedImage game = GameIcons.get(type), icon = game != null ? game : badge(type.name());
        paintGameIcon(g, locked ? locked(icon) : icon, cx, cy, size, ring);
    }

    static final Map<String, BufferedImage> BADGES = new ConcurrentHashMap<>();

    /** A type without a game icon, as pixel art of a game icon's size (badges/ holds one picture per type, and the frame). */
    static BufferedImage badge(String name) {
        return BADGES.computeIfAbsent(name, n -> ImageUtil.loadImageResource(PoiIcons.class, "badges/" + n + ".png"));
    }

    /** {@code ring}: the colour of a pixel ring round the icon, or null. */
    static void paintGameIcon(Graphics2D g, BufferedImage icon, double cx, double cy, double size, Color ring) {
        // Always the size of a game icon: a game icon's 15 pixels in whole steps, a spell's sprite (more pixels) also
        // smoothly in between.
        double scale = size / max(icon.getWidth(), icon.getHeight());
        if (ring != null) {
            pixels(g, outline(icon, ring, scale), cx, cy, scale);
        }
        pixels(g, icon, cx, cy, scale);
    }

    /**
     * An item's picture in a game icon's round frame: the frame and ring as pixel art of a game icon's size, the picture
     * in its own pixels enlarged by whole steps as far as the frame has room (smaller, smoothed).
     */
    static void paintPicture(Graphics2D g, BufferedImage image, double cx, double cy, double size, Color ring) {
        int base = (int) ICON_PIXELS;
        double fit = size / base, scale = fit >= 1 ? max(1, round(fit)) : fit;
        if (ring != null) {
            pixels(g, outline(frame(), ring, scale), cx, cy, scale);
        }
        pixels(g, frame(), cx, cy, scale);
        pixels(g, image, cx, cy, (base - 2) * scale / max(image.getWidth(), image.getHeight()));
    }

    static final Color FRAME = new Color(0xbfbfbf);
    static final Map<BufferedImage, BufferedImage> FRAMES = Collections.synchronizedMap(new WeakHashMap<>());

    /** The game's round frame as its own icons have it (a bank's, painted grey within); our disc while none is loaded. */
    static BufferedImage frame() {
        var model = GameIcons.get(PoiType.BANK);
        model = model != null ? model : GameIcons.get(PoiType.ANVIL);
        if (model == null) {
            return badge("FRAME");
        }
        return FRAMES.computeIfAbsent(model, m -> raster(m.getWidth(), m.getHeight(),
            (x, y) -> !drawn(m, x, y) ? 0 : edge(m, x, y) ? m.getRGB(x, y) : FRAME.getRGB()));
    }

    /** The rings of {@link #paintCached}'s emphasis: none, the selected's yellow, the hovered's white. */
    static final Color[] RINGS = {null, PlayerMarker.YELLOW, new Color(0xd2ffffff, true)};
    static final Color RING_EDGE = new Color(0x96000000, true);
    static final Map<List<Object>, BufferedImage> OUTLINES = Collections.synchronizedMap(new HashMap<>());

    /**
     * A ring in {@code color} following an icon's outline two pixels out (round for a round icon, a triangle for a
     * tablet's), a dark pixel on either side, in the icon's own pixels and centred as it: drawn at the icon's
     * {@code scale}, and two pixels wide below scale 2, where one would be hard to see.
     */
    static BufferedImage outline(BufferedImage icon, Color color, double scale) {
        int width = scale < 2 ? 2 : 1;
        return OUTLINES.computeIfAbsent(List.of(icon, color.getRGB(), width), k -> {
            int pad = 3 + width;
            return raster(icon.getWidth() + 2 * pad, icon.getHeight() + 2 * pad, (x, y) -> {
                double d = pad + 1;
                for (int iy = max(0, y - 2 * pad); iy <= min(icon.getHeight() - 1, y); iy++) {
                    for (int ix = max(0, x - 2 * pad); ix <= min(icon.getWidth() - 1, x); ix++) {
                        if (drawn(icon, ix, iy)) {
                            d = min(d, hypot(x - pad - ix, y - pad - iy));
                        }
                    }
                }
                return d > 2 && d <= pad - 1 ? color.getRGB() : d > 1 && d <= pad ? RING_EDGE.getRGB() : 0;
            });
        });
    }

    /** Pixel art centred on (cx, cy), {@code scale} times its size: enlarged crisp, in whole pixels; smaller, smoothed. */
    static void pixels(Graphics2D g, BufferedImage image, double cx, double cy, double scale) {
        double w = image.getWidth() * scale, h = image.getHeight() * scale;
        var copy = (Graphics2D) g.create();
        MapView.upright(copy, cx, cy);
        interpolate(copy, scale >= 1);
        copy.drawImage(image, new AffineTransform(scale, 0, 0, scale, round(cx - w / 2), round(cy - h / 2)), null);
        copy.dispose();
    }

    /** A small image of an icon, for buttons and lists: {@code sprite} as the map draws it, none the type's. */
    static BufferedImage image(PoiType type, BufferedImage sprite, boolean game, int size) {
        return sprite(size + 2, size + 2, 1, g -> {
            g.setRenderingHint(KEY_STROKE_CONTROL, VALUE_STROKE_PURE);
            paint(g, type, sprite, game, (size + 2) / 2.0 - 0.5, (size + 2) / 2.0 - 1, size - 1, null, false);
        });
    }

    /** Parse the resizable controls once. Only the translation changes between frames. */
    static final Map<String, List<Consumer<Graphics2D>>> GLYPHS = new HashMap<>();

    static {
        PoiType.rows("poi_glyphs.txt").forEach((name, row) -> {
            var commands = new ArrayList<Consumer<Graphics2D>>();
            for (var op : row[1].split("; ")) {
                commands.add(command(op));
            }
            GLYPHS.put(name, commands);
        });
    }

    static Consumer<Graphics2D> command(String op) {
        char kind = op.charAt(0);
        double[] a = Arrays.stream(op.substring(2).split(" ")).mapToDouble(Double::parseDouble).toArray();
        Shape shape;
        double x = a[0], y = a.length > 1 ? a[1] : 0;
        switch (kind) {
            case 's':
                var stroke = y == 1 ? new BasicStroke((float) x, CAP_ROUND, JOIN_ROUND, 1,
                    a.length > 2 ? new float[]{(float) a[2], (float) a[3]} : null, 0) : new BasicStroke((float) x);
                return g -> g.setStroke(stroke);
            case 'K':
                var color = new Color((int) x, (int) y, (int) a[2]);
                return g -> g.setColor(color);
            case 'T':
            case 't':
                var path = new Path2D.Double();
                path.moveTo(x, y);
                path.lineTo(a[2], a[3]);
                path.lineTo(a[4], a[5]);
                shape = path;
                break;
            case 'r':
                shape = new Rectangle2D.Double(x, y, a[2], a[3]);
                break;
            case 'L':
                shape = new Line2D.Double(x, y, a[2], a[3]);
                break;
            case 'O':
            case 'o':
                shape = new Ellipse2D.Double(x, y, a[2], a[3]);
                break;
            case 'W':
            case 'w':
                shape = MapView.roundRect(x, y, a[2], a[3], a[4]);
                break;
            case 'c':
                var dot = PlayerMarker.circle(x, y, a[2]);
                return g -> g.fill(dot);
            default:
                throw new IllegalArgumentException(op);
        }
        return Character.isUpperCase(kind) && kind != 'L' ? g -> g.fill(shape) : g -> g.draw(shape);
    }

    /** {@code sprite} with its middle at {@code at}, on whole pixels. */
    static void centred(Graphics2D g, BufferedImage sprite, Point2D at) {
        g.drawImage(sprite, (int) round(at.getX() - sprite.getWidth() / 2.0), (int) round(at.getY() - sprite.getHeight() / 2.0),
            null);
    }

    static void glyph(Graphics2D g, String name, double x, double y) {
        var before = g.getTransform();
        g.translate(x, y);
        GLYPHS.get(name).forEach(command -> command.accept(g));
        g.setTransform(before);
    }
}
