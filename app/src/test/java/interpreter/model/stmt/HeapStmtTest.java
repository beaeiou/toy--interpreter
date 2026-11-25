package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HeapStmtTest {
    private PrgState state;

    @BeforeEach
    void setup() throws MyException {
        state = PrgState.of(new NopStmt());
        new VarDeclStmt("v", new RefType(new IntType())).execute(state); // Ref int v
    }

    // --- NewStmt (S11) ---

    @Test
    void newAllocatesAtAddressOneAndUpdatesVariable() throws MyException {
        new NewStmt("v", new ValueExp(new IntValue(20))).execute(state);

        assertEquals(new RefValue(1, new IntType()), state.getSymTable().lookup("v"));
        assertEquals(new IntValue(20), state.getHeap().get(1));
    }

    @Test
    void newOnUndeclaredVariableThrows() {
        var stmt = new NewStmt("missing", new ValueExp(new IntValue(20)));
        assertThrows(StatementException.class, () -> stmt.execute(state));
    }

    @Test
    void newOnNonReferenceVariableThrows() throws MyException {
        new VarDeclStmt("x", new IntType()).execute(state);
        var stmt = new NewStmt("x", new ValueExp(new IntValue(20)));
        assertThrows(StatementException.class, () -> stmt.execute(state));
    }

    @Test
    void newWithWrongValueTypeThrows() {
        var stmt = new NewStmt("v", new ValueExp(new BoolValue(true)));
        assertThrows(StatementException.class, () -> stmt.execute(state));
    }

    // --- WriteHeapStmt (S12) ---

    @Test
    void writeHeapUpdatesExistingHeapLocation() throws MyException {
        new NewStmt("v", new ValueExp(new IntValue(20))).execute(state);
        new WriteHeapStmt("v", new ValueExp(new IntValue(30))).execute(state);

        assertEquals(new IntValue(30), state.getHeap().get(1));
        assertEquals(new RefValue(1, new IntType()), state.getSymTable().lookup("v"));
    }

    @Test
    void writeHeapOnUndeclaredVariableThrows() {
        var stmt = new WriteHeapStmt("missing", new ValueExp(new IntValue(30)));
        assertThrows(StatementException.class, () -> stmt.execute(state));
    }

    @Test
    void writeHeapOnNonReferenceVariableThrows() throws MyException {
        new VarDeclStmt("x", new IntType()).execute(state);
        var stmt = new WriteHeapStmt("x", new ValueExp(new IntValue(30)));
        assertThrows(StatementException.class, () -> stmt.execute(state));
    }

    @Test
    void writeHeapOnUnallocatedAddressThrows() {
        // v is still (0, int), address 0 is not in the heap
        var stmt = new WriteHeapStmt("v", new ValueExp(new IntValue(30)));
        assertThrows(StatementException.class, () -> stmt.execute(state));
    }

    @Test
    void writeHeapWithWrongValueTypeThrows() throws MyException {
        new NewStmt("v", new ValueExp(new IntValue(20))).execute(state);
        var stmt = new WriteHeapStmt("v", new ValueExp(new BoolValue(true)));
        assertThrows(StatementException.class, () -> stmt.execute(state));
    }
}