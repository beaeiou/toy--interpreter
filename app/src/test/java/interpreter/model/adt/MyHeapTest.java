package interpreter.model.adt;

import interpreter.exceptions.ADTException;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class MyHeapTest {

    @Test
    void allocateAssignsSequentialAddressesStartingAtOne() throws ADTException {
        IHeap heap = new MyHeap();

        int a1 = heap.allocate(new IntValue(10));
        int a2 = heap.allocate(new IntValue(20));
        int a3 = heap.allocate(new IntValue(30));

        assertEquals(1, a1);
        assertEquals(2, a2);
        assertEquals(3, a3);
        assertEquals(new IntValue(10), heap.get(1));
        assertEquals(new IntValue(20), heap.get(2));
        assertEquals(new IntValue(30), heap.get(3));
    }

    @Test
    void getMissingAddressThrowsADTException() {
        IHeap heap = new MyHeap();
        assertThrows(ADTException.class, () -> heap.get(1));
        assertThrows(ADTException.class, () -> heap.get(0));
    }

    @Test
    void updateChangesExistingAddressAndThrowsOnMissingAddress() throws ADTException {
        IHeap heap = new MyHeap();
        int addr = heap.allocate(new IntValue(10));

        heap.update(addr, new IntValue(99));
        assertEquals(new IntValue(99), heap.get(addr));
        assertThrows(ADTException.class, () -> heap.update(42, new IntValue(5)));
    }

    @Test
    void isDefinedReflectsAllocatedAddresses() {
        IHeap heap = new MyHeap();
        assertFalse(heap.isDefined(1));

        int addr = heap.allocate(new IntValue(7));
        assertTrue(heap.isDefined(addr));
        assertFalse(heap.isDefined(0));
    }

    @Test
    void getContentReturnsUnmodifiableCopyAndSetContentReplacesHeap() throws ADTException {
        IHeap heap = new MyHeap();
        heap.allocate(new IntValue(10));
        heap.allocate(new IntValue(20));

        var snapshot = heap.getContent();
        assertThrows(UnsupportedOperationException.class, () -> snapshot.put(99, new IntValue(1)));

        heap.setContent(Map.of(2, new IntValue(20)));
        assertFalse(heap.isDefined(1));
        assertTrue(heap.isDefined(2));
        assertEquals(new IntValue(20), heap.get(2));
    }
}