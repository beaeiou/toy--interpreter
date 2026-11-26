package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.*;
import interpreter.model.type.IntType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WhileStmtTest {

    private static void runToCompletion(PrgState state) throws MyException {
        while (!state.getExeStack().isEmpty()) {
            state.getExeStack().pop().execute(state);
        }
    }

    @Test
    void loopRunsZeroTimesWhenConditionIsInitiallyFalse() throws MyException {
        IStmt program = new WhileStmt(
                new ValueExp(new BoolValue(false)),
                new PrintStmt(new ValueExp(new IntValue(99)))
        );
        PrgState state = PrgState.of(program);

        runToCompletion(state);

        assertTrue(state.getOut().toList().isEmpty());
    }

    @Test
    void loopRunsOnceWhenConditionBecomesFalseAfterFirstIteration() throws MyException {
        // int v; v = 1; while (v > 0) (print(v); v = v - 1)
        IStmt program = new CompStmt(
                new VarDeclStmt("v", new IntType()),
                new CompStmt(
                        new AssignStmt("v", new ValueExp(new IntValue(1))),
                        new WhileStmt(
                                new RelationalExp(RelOp.GT, new VarExp("v"), new ValueExp(new IntValue(0))),
                                new CompStmt(
                                        new PrintStmt(new VarExp("v")),
                                        new AssignStmt("v", new ArithExp(ArithOp.SUB,
                                                new VarExp("v"), new ValueExp(new IntValue(1))))
                                )
                        )
                )
        );
        PrgState state = PrgState.of(program);

        runToCompletion(state);

        assertEquals(List.of(new IntValue(1)), state.getOut().toList());
        assertEquals(new IntValue(0), state.getSymTable().lookup("v"));
    }

    @Test
    void loopRunsMultipleTimesAndContinuesAfterLoop() throws MyException {
        // int v; v = 4; (while (v > 0) (print(v); v = v - 1)); print(v)
        IStmt program = new CompStmt(
                new VarDeclStmt("v", new IntType()),
                new CompStmt(
                        new AssignStmt("v", new ValueExp(new IntValue(4))),
                        new CompStmt(
                                new WhileStmt(
                                        new RelationalExp(RelOp.GT, new VarExp("v"), new ValueExp(new IntValue(0))),
                                        new CompStmt(
                                                new PrintStmt(new VarExp("v")),
                                                new AssignStmt("v", new ArithExp(ArithOp.SUB,
                                                        new VarExp("v"), new ValueExp(new IntValue(1))))
                                        )
                                ),
                                new PrintStmt(new VarExp("v"))
                        )
                )
        );
        PrgState state = PrgState.of(program);

        runToCompletion(state);

        assertEquals(
                List.of(new IntValue(4), new IntValue(3), new IntValue(2), new IntValue(1), new IntValue(0)),
                state.getOut().toList()
        );
    }

    @Test
    void nonBooleanConditionThrowsStatementException() {
        PrgState state = PrgState.of(new NopStmt());
        IStmt loop = new WhileStmt(new ValueExp(new IntValue(1)), new NopStmt());

        assertThrows(StatementException.class, () -> loop.execute(state));
    }

    @Test
    void toStringFormatsWhileLoop() {
        IStmt loop = new WhileStmt(
                new RelationalExp(RelOp.GT, new VarExp("v"), new ValueExp(new IntValue(0))),
                new NopStmt()
        );
        assertEquals("(while ((v > 0)) nop)", loop.toString());
    }
}