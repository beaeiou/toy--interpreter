package interpreter.model.exp;

import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyHeap;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReadHeapExpTest {

    @Test
    void readsDirectAndNestedHeapValues() throws MyException {
        IDictionary<String, IValue> symTable = new MyDictionary<>();
        IHeap heap = new MyHeap();

        int a1 = heap.allocate(new IntValue(20));
        int a2 = heap.allocate(new RefValue(a1, new IntType()));
        symTable.put("v", new RefValue(a1, new IntType()));
        symTable.put("a", new RefValue(a2, new RefType(new IntType())));

        IExp readV = new ReadHeapExp(new VarExp("v"));
        IExp readNested = new ReadHeapExp(new ReadHeapExp(new VarExp("a")));

        assertEquals(new IntValue(20), readV.eval(symTable, heap));
        assertEquals(new IntValue(20), readNested.eval(symTable, heap));
        assertEquals("rH(v)", readV.toString());
    }

    @Test
    void nonReferenceExpressionThrowsExpressionException() {
        IDictionary<String, IValue> symTable = new MyDictionary<>();
        IHeap heap = new MyHeap();
        IExp exp = new ReadHeapExp(new ValueExp(new IntValue(5)));

        assertThrows(ExpressionException.class, () -> exp.eval(symTable, heap));
    }

    @Test
    void missingHeapAddressThrowsExpressionException() {
        IDictionary<String, IValue> symTable = new MyDictionary<>();
        IHeap heap = new MyHeap();
        symTable.put("v", new RefValue(0, new IntType())); // null address

        IExp exp = new ReadHeapExp(new VarExp("v"));
        assertThrows(ExpressionException.class, () -> exp.eval(symTable, heap));
    }
}