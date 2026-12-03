package com.tomotoru.offline;

import java.util.HashMap;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONObject;

/** Resident slots and release gates preserved from rooms.conf.sq/room_conditions.conf.sq. */
final class RoomCatalog {
    static final int RESIDENT_CAPACITY = 10;
    private static final Map<Integer, int[]> ROOM_CHARACTERS = new HashMap<Integer, int[]>();
    private static final Map<Integer, int[]> ROOM_GATES = new HashMap<Integer, int[]>();
    private static final Map<Integer, Integer> DEFAULT_COSTUMES = new HashMap<Integer, Integer>();
    private static final Map<Integer, Integer> COSTUME_CHARACTERS = new HashMap<Integer, Integer>();

    static {
        ROOM_CHARACTERS.put(1, new int[] {1, 2});
        ROOM_GATES.put(1, new int[] {0, 102});
        ROOM_CHARACTERS.put(2, new int[] {2, 1, 102});
        ROOM_GATES.put(2, new int[] {0, 201, 202});
        ROOM_CHARACTERS.put(3, new int[] {102, 101, 105});
        ROOM_GATES.put(3, new int[] {0, 0, 301});
        ROOM_CHARACTERS.put(4, new int[] {1, 2, 101});
        ROOM_GATES.put(4, new int[] {0, 401, 401});
        ROOM_CHARACTERS.put(5, new int[] {2, 102, 105, 1, 101});
        ROOM_GATES.put(5, new int[] {0, 0, 501, 502, 503});

        DEFAULT_COSTUMES.put(1, 109001);
        DEFAULT_COSTUMES.put(2, 108002);
        DEFAULT_COSTUMES.put(101, 111101);
        DEFAULT_COSTUMES.put(102, 101102);
        DEFAULT_COSTUMES.put(3, 108003);
        DEFAULT_COSTUMES.put(103, 106103);
        DEFAULT_COSTUMES.put(4, 101004);
        DEFAULT_COSTUMES.put(104, 102104);
        DEFAULT_COSTUMES.put(105, 112105);
        DEFAULT_COSTUMES.put(107, 109107);
        DEFAULT_COSTUMES.put(7, 108007);
        for (Map.Entry<Integer, Integer> entry : DEFAULT_COSTUMES.entrySet()) {
            COSTUME_CHARACTERS.put(entry.getValue(), entry.getKey());
        }
    }

    private RoomCatalog() {}

    static int defaultCostume(int characterId) {
        Integer id = DEFAULT_COSTUMES.get(characterId);
        return id == null ? -1 : id;
    }

    static boolean hasCharacter(int roomId, int characterId) {
        int[] characters = ROOM_CHARACTERS.get(roomId);
        if (characters == null) return false;
        for (int id : characters) if (id == characterId) return true;
        return false;
    }

    static int firstPanelMissionId(int roomId) {
        switch (roomId) {
            case 1: return 101;
            case 2: return 201;
            case 3: return 301;
            case 4: return 401;
            case 5: return 501;
            default: return -1;
        }
    }

    /** Returns [furnitureId, x, y, angle] rows matching rooms.conf.sq init_furnitures. */
    static int[][] initFurnitures(int roomId) {
        switch (roomId) {
            case 1:
                return new int[][] {{8401, 0, 0, 0}, {1703, 0, 0, 0}};
            case 2:
                return new int[][] {{10201, 0, 0, 0}, {8009, 7, 5, 0}};
            case 3:
                return new int[][] {{907, 5, 5, 0}, {11201, 0, 0, 0}};
            case 4:
                return new int[][] {{9001, 0, 0, 0}};
            case 5:
                return new int[][] {
                    {100004, 0, -5, 270}, {1713, 0, -5, 0}, {5702, 5, -9, 0},
                    {5701, -10, 5, 270}, {5701, -10, 3, 270}
                };
            default:
                return new int[0][0];
        }
    }

    /** Maps IAP room IDs (100-103, 110-113) or catalog room IDs (1-5) to 1-5; -1 if unknown. */
    static int resolveRoomId(int itemOrRoomId) {
        if (itemOrRoomId >= 1 && itemOrRoomId <= 5) return itemOrRoomId;
        if (itemOrRoomId >= 100 && itemOrRoomId <= 103) return itemOrRoomId - 98;
        if (itemOrRoomId >= 110 && itemOrRoomId <= 113) return itemOrRoomId - 108;
        return -1;
    }

    static boolean isReleased(JSONObject userData, int roomId, int characterId) {
        int[] characters = ROOM_CHARACTERS.get(roomId);
        int[] gates = ROOM_GATES.get(roomId);
        if (characters == null || gates == null) return false;
        for (int i = 0; i < characters.length; i++) {
            if (characters[i] == characterId) {
                return gates[i] == 0 || panelIsComplete(userData, gates[i]);
            }
        }
        return false;
    }

    static int characterForCostume(int costumeId) {
        Integer id = COSTUME_CHARACTERS.get(costumeId);
        if (id != null) return id;
        Integer mapped = WorkCatalog.CHARACTERS.get(costumeId);
        return mapped == null ? -1 : mapped;
    }

    private static boolean panelIsComplete(JSONObject userData, int panelId) {
        JSONArray panels = userData.optJSONArray("panel_missions");
        if (panels == null) return false;
        for (int i = 0; i < panels.length(); i++) {
            JSONObject panel = panels.optJSONObject(i);
            if (panel != null && panel.optInt("id", -1) == panelId) {
                return panel.optLong("clear_date", -1L) >= 0;
            }
        }
        return false;
    }
}
