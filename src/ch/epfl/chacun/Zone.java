package ch.epfl.chacun;

public interface Zone {
    enum SpecialPower {
        SHAMAN, LOGBOAT, HUNTING_TRAP, PIT_TRAP, WILD_FIRE, RAFT
    }
    static int tileId(int zoneId) {
        return zoneId / 100;
    }

    static int localId(int zoneId) {
        return zoneId % 100;
    }

    int id();

    default int tileId() {
        return tileId(id());
    }
    default int localId(){
        return localId(id());
    }
    default SpecialPower specialPower(){
        return switch (localId()) {
            default -> null;
        };
    }
}
