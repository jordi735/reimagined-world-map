# Checking and regenerating Quest Helper coordinates

Run this in Bash from the project root with JDK 17, a local copy of the
[Quest Helper repository](https://github.com/Zoinkwiz/quest-helper) and the two
JARs from the plugin's Gradle dependencies. Set the paths in the first two lines.
This test runs offline, outside the plugin build. It checks the known quest
projections and a mirrored Lassar pin, then prints a candidate table. A clean
`diff` confirms it matches the bundled data.

```bash
quest=/path/to/quest-helper
cp=/path/to/runelite-api-1.13.10.jar:/path/to/lombok-1.18.30.jar
set -eo pipefail
rev=b7cd9948b4c8ecadaa6856e5b9df5c089f75bc33
tmp=$(mktemp -d)
src=src/main/java/com/questhelper
git -C "$quest" archive "$rev" "$src" | tar -x -C "$tmp"
javac -cp "$cp" -d "$tmp" src/test/quest-helper/QuestPointsTest.java \
    "$tmp/$src"/util/worldmap/{WorldMapArea,WorldMapPointMapping,WorldPointMapper,WorldPointWithWorldMapArea}.java
java -cp "$tmp:$cp" QuestPointsTest "$tmp/$src" "$rev" > "$tmp/quest_points.tsv"
diff -u src/main/resources/com/hdmapreforged/data/quest_points.tsv "$tmp/quest_points.tsv"
```

The mapper projects all 11,848 distinct literal `WorldPoint` values before
filtering out shared pins, unchanged tiles and mirrored regions. Of the 232
remaining step corrections, 230 use a literal on a `new …Step(` line. The
other two come from `ladderPoint` and `devanPoint` in `TheQueenOfThieves.java`.

This source scan cannot detect arbitrary computed positions. When updating
the revision, review indirect step arguments, the expected counts in the
generator, the table diff and the contributor notices before replacing the TSV.
