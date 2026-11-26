package interpreter.controller;

import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class GarbageCollectorTest {

    private final List<IValue> symTableValues = List.of(
            new RefValue(3, new IntType()),
            new RefValue(2, new RefType(new IntType())),
            new IntValue(42)
    );

    private final Map<Integer, IValue> heap = Map.of(
            1, new IntValue(20),
            2, new RefValue(1, new IntType()),
            3, new IntValue(30),
            4, new IntValue(7)
    );

    @Test
    void extractsOnlyRefAddressesFromSymTable() {
        Set<Integer> roots = GarbageCollector.getAddrFromSymTable(symTableValues);
        assertEquals(Set.of(2, 3), roots);
    }

    @Test
    void unsafeCollectorDropsIndirectlyReachableAddress() {
        Set<Integer> roots = GarbageCollector.getAddrFromSymTable(symTableValues);
        Map<Integer, IValue> kept = GarbageCollector.unsafeGarbageCollector(roots, heap);

        assertEquals(Set.of(2, 3), kept.keySet()); // erroneously drops 1
    }

    @Test
    void safeCollectorKeepsLocationsReachableThroughHeapAndRemovesGarbage() {
        Set<Integer> roots = GarbageCollector.getAddrFromSymTable(symTableValues);
        Map<Integer, IValue> kept = GarbageCollector.safeGarbageCollector(roots, heap);

        assertEquals(Set.of(1, 2, 3), kept.keySet()); // 4 is garbage, 1 is kept
    }

    @Test
    void reachableAddressesFollowsMultiHopChainsAndIgnoresNullAddress() {
        Map<Integer, IValue> chainHeap = Map.of(
                1, new IntValue(99),
                2, new RefValue(1, new IntType()),
                3, new RefValue(2, new RefType(new IntType())),
                5, new IntValue(100)
        );

        Set<Integer> reachable = GarbageCollector.reachableAddresses(Set.of(3, 0), chainHeap);

        assertTrue(reachable.containsAll(Set.of(1, 2, 3)));
        assertFalse(reachable.contains(5));
    }
}