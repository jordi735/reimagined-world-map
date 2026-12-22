import com.questhelper.util.worldmap.WorldMapPointMapping;
import com.questhelper.util.worldmap.WorldPointMapper;
import net.runelite.api.coords.WorldPoint;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Pattern;

/** Rebuild the table with Quest Helper's mapper and check the known projections. See README.md for the inputs. */
public final class QuestPointsTest {
    private static final Pattern POINT = Pattern.compile(
        "\\bnew\\s+WorldPoint\\(\\s*(\\d+)\\s*,\\s*(\\d+)\\s*,\\s*(\\d+)\\s*\\)");
    private static final Pattern STEP = Pattern.compile("\\bnew\\s+\\w+Step\\s*\\(");

    private static void collect(Path file, Set<WorldPoint> all, Set<WorldPoint> steps) throws IOException {
        var source = Files.readString(file);
        var match = POINT.matcher(source);
        while (match.find()) {
            var game = new WorldPoint(Integer.parseInt(match.group(1)),
                Integer.parseInt(match.group(2)), Integer.parseInt(match.group(3)));
            all.add(game);

            var prefix = source.substring(source.lastIndexOf('\n', match.start()) + 1, match.start());
            // These two local variables are passed to ObjectStep and NpcStep later in the quest.
            boolean indirect = file.getFileName().toString().equals("TheQueenOfThieves.java")
                && prefix.matches("\\s*WorldPoint\\s+(ladderPoint|devanPoint)\\s*=\\s*");
            if (indirect || STEP.matcher(prefix).find()) {
                steps.add(game);
            }
        }
    }

    private static String tile(WorldPoint p) {
        return p.getX() + " " + p.getY() + " " + p.getPlane();
    }

    public static void main(String[] args) throws IOException {
        var all = new HashSet<WorldPoint>();
        var steps = new HashSet<WorldPoint>();
        try (var files = Files.walk(Path.of(args[0]))) {
            for (var file : files.filter(p -> p.toString().endsWith(".java")).toList()) {
                collect(file, all, steps);
            }
        }

        var mirrors = new HashSet<Integer>();
        for (var mapping : WorldMapPointMapping.values()) {
            if (mapping.isMirror()) {
                mirrors.add(mapping.getWorldRegionID());
            }
        }

        // Even a non-step or an unchanged tile can share a displayed position with a step.
        var order = Comparator.comparingInt(WorldPoint::getX).thenComparingInt(WorldPoint::getY)
            .thenComparingInt(WorldPoint::getPlane);
        var originals = new TreeMap<WorldPoint, Set<WorldPoint>>(order);
        for (var game : all) {
            var pin = WorldPointMapper.getMapWorldPointFromRealWorldPoint(game).getWorldPoint();
            originals.computeIfAbsent(pin, k -> new HashSet<>()).add(game);
        }

        var rows = new ArrayList<String>();
        originals.forEach((pin, games) -> {
            if (games.size() == 1) {
                var game = games.iterator().next();
                if (steps.contains(game) && !game.equals(pin) && !mirrors.contains(game.getRegionID())) {
                    rows.add(tile(pin) + "\t" + tile(game));
                }
            }
        });
        if (all.size() != 11848 || rows.size() != 232) {
            throw new IllegalStateException("Check the source revision and step filter. Found "
                + all.size() + " distinct literals and " + rows.size() + " corrections.");
        }
        // A second move used to select the wrong dungeon, shift the map by 64 tiles or use the wrong floor.
        if (!rows.containsAll(List.of("2958 10150 2\t2830 10086 2", "1828 10158 0\t1764 10158 0",
            "2797 5430 1\t2733 5366 1", "1877 10145 0\t1813 10145 0", "1831 10146 0\t1767 10146 0"))) {
            throw new AssertionError("Missing quest step correction");
        }
        // Both Lassar steps share this pin. It cannot identify which realm the player needs.
        if (rows.stream().anyMatch(row -> row.startsWith("2637 6423 0\t"))) {
            throw new AssertionError("Ambiguous Lassar pin");
        }
        System.out.println("# Quest Helper " + args[1]);
        System.out.println("# Displayed x y plane\tOriginal game x y plane. Mirrored and conflicting destinations excluded.");
        rows.forEach(System.out::println);
    }
}
