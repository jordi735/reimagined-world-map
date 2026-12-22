package com.hdmapreforged;

import java.awt.*;
import java.awt.event.*;
import lombok.*;
import net.runelite.client.config.*;

@ConfigGroup(MapConfig.GROUP)
public interface MapConfig extends Config {
    String GROUP = "hdmapreforged";
    int MIN_DROP_VALUE = 1000;

    @ConfigSection(name = "Map", description = "Map appearance and controls",
        position = 1)
    String map = "map";

    @ConfigSection(name = "Data and downloads", description = "Map downloads and cache", position = 4,
        closedByDefault = true)
    String data = "data";

    @ConfigSection(name = "Route", description = "Right-click the map for directions", position = 2)
    String route = "route";

    @ConfigSection(name = "Own route planner", description = "Applies to Reimagined World Map routes", position = 3, closedByDefault = true)
    String planner = "planner";

    @ConfigSection(name = "Party", description = "Party members on the map",
        position = 5, closedByDefault = true)
    String friends = "friends";

    /** The map's Icons panel: kinds of icons hidden ({@link Poi#toggle}, {@link MapData.Icon#toggle}), one a line. */
    @ConfigItem(keyName = "iconsOff", name = "", description = "", hidden = true)
    default String iconsOff() {
        return "";
    }

    @ConfigItem(keyName = "questStatus", name = "", description = "", hidden = true)
    default boolean questStatus() {
        return true;
    }

    @ConfigItem(keyName = "hideCompletedQuests", name = "", description = "", hidden = true)
    default boolean hideCompletedQuests() {
        return false;
    }

    @ConfigItem(keyName = "markLocked", name = "", description = "", hidden = true)
    default boolean markLocked() {
        return true;
    }

    @ConfigItem(keyName = "onlyUsable", name = "", description = "", hidden = true)
    default boolean onlyUsable() {
        return false;
    }

    @ConfigItem(keyName = "minimapZoom", name = "", description = "", hidden = true)
    default double minimapZoom() {
        return 0;
    }

    @ConfigItem(keyName = "iconSize", name = "", description = "", hidden = true)
    default int iconSize() {
        return 18;
    }

    @ConfigItem(keyName = "orbOpensMap", name = "World map orb opens this map", position = -3,
        description = "Right-click for the built-in World Map")
    default boolean orbOpensMap() {
        return false;
    }

    @ConfigItem(keyName = "hideGameMap", name = "Hide the game's map options", position = -2,
        description = "Only show this map on the orb")
    default boolean hideGameMap() {
        return false;
    }

    @ConfigItem(keyName = "openMapKey", name = "Open map hotkey",
        description = "Toggle the map. Escape also closes it")
    default Keybind openMapKey() {
        return new Keybind(KeyEvent.VK_M, 0);
    }

    @ConfigItem(keyName = "mapInWindow", name = "Open map in a window",
        description = "Applies to the hotkey and orb")
    default boolean mapInWindow() {
        return false;
    }

    /** Icon kinds whose destination lines are hidden. */
    @ConfigItem(keyName = "linesOff", name = "", description = "", hidden = true)
    default String linesOff() {
        return "FAIRY_RING";
    }

    @ConfigItem(keyName = "fullMapBounds", name = "", description = "", hidden = true)
    default String fullMapBounds() {
        return "";
    }

    @ConfigItem(keyName = "followPlayer", name = "Follow player", position = 0, section = map,
        description = "Drag to pause following")
    default boolean followPlayer() {
        return true;
    }

    @ConfigItem(keyName = "showLabels", name = "Place names", position = 1, section = map,
        description = "Show all enabled map labels")
    default boolean showLabels() {
        return true;
    }

    @ConfigItem(keyName = "showRegions", name = "Kingdom names", position = 2, section = map,
        description = "Show regions at low zoom")
    default boolean showRegions() {
        return true;
    }

    @ConfigItem(keyName = "showOceans", name = "Ocean names", position = 3, section = map,
        description = "Show oceans at low zoom")
    default boolean showOceans() {
        return true;
    }

    @ConfigItem(keyName = "showSeas", name = "Sea names", position = 4, section = map,
        description = "Show seas at medium zoom")
    default boolean showSeas() {
        return true;
    }

    @Range(min = 10, max = 250)
    @Units("%")
    @ConfigItem(keyName = "zoomSpeed", name = "Scroll zoom speed", position = 7, section = map,
        description = "Wheel and trackpad sensitivity (default 100%)")
    default int zoomSpeed() {
        return 100;
    }

    @Range(min = 50, max = 250)
    @Units("%")
    @ConfigItem(keyName = "objectiveSize", name = "Objective size", position = 8, section = map,
        description = "Route arrows and markers from Quest Helper and other plugins")
    default int objectiveSize() {
        return 125;
    }

    @Range(min = 0, max = 8)
    @Units(" pt")
    @ConfigItem(keyName = "linkSize", name = "Map link font size", position = 9, section = map,
        description = "Extra points for place and teleport links")
    default int linkSize() {
        return 1;
    }

    @ConfigItem(keyName = "linkColor", name = "Map link colour", position = 10, section = map,
        description = "Colour of place and teleport links")
    default Color linkColor() {
        return SearchResults.LINK;
    }

    @ConfigItem(keyName = "showWilderness", name = "Wilderness levels", position = 5, section = map,
        description = "Every five levels, highlighting 20 and 30")
    default boolean showWilderness() {
        return true;
    }

    @ConfigItem(keyName = "turnWithCamera", name = "Turn with the camera", position = 11, section = map,
        description = "Rotate the map while following you")
    default boolean turnWithCamera() {
        return false;
    }

    @ConfigItem(keyName = "hdMinimap", name = "HD minimap", position = 12, section = map,
        description = "Use HD tiles on the minimap")
    default boolean hdMinimap() {
        return false;
    }

    @ConfigItem(keyName = "hdMinimapPath", name = "HD minimap: walk path", position = 13, section = map,
        description = "Trace your walk on the HD minimap")
    default boolean hdMinimapPath() {
        return true;
    }

    @ConfigItem(keyName = "sidebar", name = "Panel in the sidebar", position = 14, section = map,
        description = "Show directions, custom routes and party")
    default boolean sidebar() {
        return true;
    }

    @Range(min = 1, max = 9)
    @ConfigItem(keyName = "defaultZoom", name = "Default zoom", position = 6, section = map,
        description = "1 far out, 9 close up")
    default int defaultZoom() {
        return 6;
    }

    @Range(min = 100, max = 10000)
    @Units(" MB")
    @ConfigItem(keyName = "diskCacheMb", name = "Disk cache size", position = 1, section = data,
        description = "Oldest tiles expire first")
    default int diskCacheMb() {
        return 1000;
    }

    @ConfigItem(keyName = "checkMapNow", name = "Check for a new map now", position = 2, section = data,
        description = "Also checked at login")
    default boolean checkMapNow() {
        return false;
    }

    @ConfigItem(keyName = "downloadMapAgain", name = "Download the map again", position = 3, section = data,
        description = "Replace all cached tiles")
    default boolean downloadMapAgain() {
        return false;
    }

    @ConfigItem(keyName = "partyShowMembers", name = "Show party members", position = 0, section = friends,
        description = "Join a party in RuneLite's Party panel")
    default boolean partyShowMembers() {
        return true;
    }

    @ConfigItem(keyName = "partyShareGear", name = "Share inventory, equipment and skills", position = 2,
        section = friends, description = "Include run energy. Party members only")
    default boolean partyShareGear() {
        return true;
    }

    @ConfigItem(keyName = "partyShareFight", name = "Share what I fight", position = 2, section = friends,
        description = "Show your opponent and its health to your party")
    default boolean partyShareFight() {
        return true;
    }

    @ConfigItem(keyName = "partyShareDrops", name = "Share valuable drops", position = 3, section = friends,
        description = "Drops worth at least the value below")
    default boolean partyShareDrops() {
        return true;
    }

    @ConfigItem(keyName = "partyShareUntradeables", name = "Share untradeable drops", position = 5, section = friends,
        description = "Also clues, keys, shards and such, by name")
    default boolean partyShareUntradeables() {
        return true;
    }

    @Range(min = MIN_DROP_VALUE)
    @ConfigItem(keyName = "partyDropValue", name = "Valuable drop from", position = 4, section = friends,
        description = "Minimum value per stack")
    default int partyDropValue() {
        return 10_000;
    }

    @ConfigItem(keyName = "partyShareLocation", name = "Share my location", position = 1, section = friends,
        description = "Only to your party")
    default boolean partyShareLocation() {
        return true;
    }

    @ConfigItem(keyName = "partyFriendsTab", name = "Party button on the map", position = 6, section = friends,
        description = "Lists your party and their worlds")
    default boolean partyFriendsTab() {
        return true;
    }

    @RequiredArgsConstructor
    enum RoutePlanner {
        OWN("Reimagined World Map"),
        SHORTEST_PATH("Shortest Path plugin");

        final String name;

        public String toString() {
            return name;
        }
    }

    @ConfigItem(keyName = "routePlanner", name = "Route planner", position = 0, section = route,
        description = "Shortest Path requires its plugin")
    default RoutePlanner routePlanner() {
        return RoutePlanner.OWN;
    }

    @ConfigItem(keyName = "routeFollowPlugins", name = "Follow other plugins' directions", position = 17,
        section = planner, description = "Show routes sent to Shortest Path by Quest Helper and others")
    default boolean routeFollowPlugins() {
        return true;
    }

    @RequiredArgsConstructor
    enum RouteStyle {
        TILES("Tiles"),
        LINES("Lines"),
        ARROWS("Lines with arrows");

        final String name;

        public String toString() {
            return name;
        }
    }

    @ConfigItem(keyName = "routeStyle", name = "Path style", position = 1, section = route,
        description = "Tiles or lines with optional arrows")
    default RouteStyle routeStyle() {
        return RouteStyle.TILES;
    }

    @Range(min = 1, max = 16)
    @ConfigItem(keyName = "routeLineWidth", name = "Line width", position = 2, section = route,
        description = "Width of the line")
    default int routeLineWidth() {
        return 3;
    }

    @ConfigItem(keyName = "routeColor", name = "Route colour", position = 3, section = route,
        description = "Colour of the walks")
    default Color routeColor() {
        return RouteFeature.WALK;
    }

    @ConfigItem(keyName = "routeJumpColor", name = "Teleport colour", position = 4, section = route,
        description = "Colour of teleports, transports and passages")
    default Color routeJumpColor() {
        return RouteFeature.JUMP;
    }

    @Range(max = 255)
    @ConfigItem(keyName = "routeTileFill", name = "Tile fill opacity", position = 5, section = route,
        description = "0 border only, 255 solid")
    default int routeTileFill() {
        return 75;
    }

    @Range(max = 255)
    @ConfigItem(keyName = "routeTileBorder", name = "Tile border opacity", position = 6, section = route,
        description = "0 no border")
    default int routeTileBorder() {
        return 0;
    }

    @ConfigItem(keyName = "routeTileWidth", name = "Tile border width", position = 7, section = route,
        description = "Width of the tiles' border")
    default double routeTileWidth() {
        return 1.5;
    }

    @ConfigItem(keyName = "routeMinimap", name = "Route on the minimap", position = 8, section = route,
        description = "Dots on the minimap")
    default boolean routeMinimap() {
        return false;
    }

    @ConfigItem(keyName = "routeItems", name = "Highlight route items", position = 9, section = route,
        description = "Mark items, spells, teleport choices, jewellery box buttons and bank withdrawals")
    default boolean routeItems() {
        return true;
    }

    @ConfigItem(keyName = "routeShiftClick", name = "Shift + click routes", position = 10, section = route,
        description = "Start a route with Shift + click")
    default boolean routeShiftClick() {
        return false;
    }

    @ConfigItem(keyName = "routeTeleports", name = "Use teleports", position = 0, section = planner,
        description = "Use available items and runes")
    default boolean routeTeleports() {
        return true;
    }

    @ConfigItem(keyName = "routeSailing", name = "Sail my boat", position = 1, section = planner,
        description = "Requires Pandemonium and sufficient Sailing")
    default boolean routeSailing() {
        return true;
    }

    @ConfigItem(keyName = "routeSailToLand", name = "Sail on land routes", position = 2, section = planner,
        description = "Disable to sail only when necessary")
    default boolean routeSailToLand() {
        return false;
    }

    @ConfigItem(keyName = "routeBoatTeleport", name = "Teleport from my boat", position = 2, section = planner,
        description = "Disable to stay aboard at sea")
    default boolean routeBoatTeleport() {
        return true;
    }

    @ConfigItem(keyName = "routeDockFirst", name = "Dock before teleporting", position = 2, section = planner,
        description = "Visit a nearby dock first")
    default boolean routeDockFirst() {
        return true;
    }

    @Range(max = 500)
    @Units(" tiles")
    @ConfigItem(keyName = "routeSaveBoatTeleport", name = "Teleport from boat if it saves", position = 15,
        section = planner, description = "Minimum saved sailing distance, higher if returning is difficult")
    default int routeSaveBoatTeleport() {
        return 150;
    }

    @ConfigItem(keyName = "routeClearOnArrival", name = "Done when arrived", position = 3, section = planner,
        description = "Clear routes near their destination")
    default boolean routeClearOnArrival() {
        return true;
    }

    @ConfigItem(keyName = "routeAvoidWilderness", name = "Avoid the Wilderness", position = 4, section = planner,
        description = "Avoid when possible. Ferox Enclave is allowed")
    default boolean routeAvoidWilderness() {
        return true;
    }

    @ConfigItem(keyName = "routeTips", name = "Tips to bring items", position = 5, section = planner,
        description = "Suggest coins or runes for faster routes")
    default boolean routeTips() {
        return true;
    }

    @ConfigItem(keyName = "routeBankTeleports", name = "Teleports from the bank", position = 6, section = planner,
        description = "Remember bank items and suggest faster routes via a bank")
    default boolean routeBankTeleports() {
        return true;
    }

    @ConfigItem(keyName = "routeIgnoreLevels", name = "Ignore levels", position = 7, section = planner,
        description = "Assume all levels, quests and unlocks")
    default boolean routeIgnoreLevels() {
        return false;
    }

    @ConfigItem(keyName = "routeIgnoreItems", name = "Ignore items", position = 8, section = planner,
        description = "Assume all items, runes and fares")
    default boolean routeIgnoreItems() {
        return false;
    }

    @ConfigItem(keyName = "routeNeverUse", name = "Never use", position = 9, section = planner,
        description = "One per line, e.g. type:Hot air balloon. Add via ⋯")
    default String routeNeverUse() {
        return "";
    }

    @Range(max = 500)
    @Units(" tiles")
    @ConfigItem(keyName = "routeSaveTeleport", name = "Teleport if it saves", position = 10, section = planner,
        description = "Minimum running distance saved")
    default int routeSaveTeleport() {
        return 10;
    }

    @Range(max = 500)
    @Units(" tiles")
    @ConfigItem(keyName = "routeSaveShortcut", name = "Shortcut if it saves", position = 11, section = planner,
        description = "Tiles it must save")
    default int routeSaveShortcut() {
        return 0;
    }

    @Range(max = 500)
    @Units(" tiles")
    @ConfigItem(keyName = "routeSaveTransport", name = "Transport if it saves", position = 12, section = planner,
        description = "Minimum savings for rings, trees and gliders")
    default int routeSaveTransport() {
        return 5;
    }

    @Range(max = 500)
    @Units(" tiles")
    @ConfigItem(keyName = "routeSaveCanoe", name = "Canoe if it saves", position = 13, section = planner,
        description = "Tiles it must save")
    default int routeSaveCanoe() {
        return 10;
    }

    @Range(max = 500)
    @Units(" tiles")
    @ConfigItem(keyName = "routeSaveCarpet", name = "Magic carpet if it saves", position = 14, section = planner,
        description = "Tiles it must save")
    default int routeSaveCarpet() {
        return 10;
    }

    @Range(max = 500)
    @Units(" tiles")
    @ConfigItem(keyName = "routeSaveShip", name = "Boat if it saves", position = 15, section = planner,
        description = "Includes charters")
    default int routeSaveShip() {
        return 10;
    }

    @Range(max = 500)
    @Units(" tiles")
    @ConfigItem(keyName = "routeSaveBank", name = "Bank if it saves", position = 16, section = planner,
        description = "Tiles the bank must save")
    default int routeSaveBank() {
        return 20;
    }
}
