package interpreter.model.type;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.stmt.NopStmt;
import interpreter.model.stmt.VarDeclStmt;
import interpreter.model.value.RefValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RefTypeTest {

    @Test
    void defaultValueIsNullReferenceWithInnerType() {
        IType refInt = new RefType(new IntType());
        assertEquals(new RefValue(0, new IntType()), refInt.defaultValue());
    }

    @Test
    void refValueGetTypeWrapsLocationType() {
        RefValue nestedRef = new RefValue(2, new RefType(new IntType()));
        assertEquals(new RefType(new RefType(new IntType())), nestedRef.getType());
    }

    @Test
    void nestedRefTypesCompareRecursively() {
        IType refInt = new RefType(new IntType());
        IType refRefInt1 = new RefType(new RefType(new IntType()));
        IType refRefInt2 = new RefType(new RefType(new IntType()));
        IType refRefBool = new RefType(new RefType(new BoolType()));

        assertEquals(refRefInt1, refRefInt2);
        assertNotEquals(refRefInt1, refInt);
        assertNotEquals(refRefInt1, refRefBool);
    }

    @Test
    void toStringFormatsTypeAndValue() {
        assertEquals("Ref(int)", new RefType(new IntType()).toString());
        assertEquals("Ref(Ref(int))", new RefType(new RefType(new IntType())).toString());
        assertEquals("(1,int)", new RefValue(1, new IntType()).toString());
        assertEquals("(2,Ref(int))", new RefValue(2, new RefType(new IntType())).toString());
    }

    @Test
    void varDeclInitializesRefVariableToNullAddress() throws MyException {
        PrgState state = PrgState.of(new NopStmt());
        new VarDeclStmt("v", new RefType(new IntType())).execute(state);

        assertEquals(new RefValue(0, new IntType()), state.getSymTable().lookup("v"));
    }
}