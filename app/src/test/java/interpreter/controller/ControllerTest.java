package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.stmt.IStmt;
import interpreter.model.stmt.NopStmt;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import interpreter.repository.IRepository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ControllerTest {
    @TempDir
    Path tempDir;

    private PrgState run(IStmt program) throws MyException {
        PrgState state = PrgState.of(program);
        var repo = new Repository(state, tempDir.resolve("log.txt").toString());
        new Controller(repo, false).allStep();
        return state;
    }

    @Test
    void example1PrintsTwo() throws MyException {
        PrgState state = run(Examples.EX1);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(new IntValue(2), state.getOut().get(0));
    }

    @Test
    void example2PrintsEighteen() throws MyException {
        PrgState state = run(Examples.EX2);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(new IntValue(18), state.getOut().get(0));
    }

    @Test
    void oneStepOnEmptyStackThrows() {
        PrgState emptyState = PrgState.of(new NopStmt());
        try { emptyState.getExeStack().pop(); } catch (Exception ignored) {}

        Controller ctrl = new Controller(new Repository(emptyState, tempDir.resolve("log.txt").toString()), false);
        var ex = assertThrows(StatementException.class, () -> ctrl.oneStep(emptyState));
        assertEquals("program stack is empty", ex.getMessage());
    }

    @Test
    void logFileContainsTheFourSectionsInOrder() throws Exception {
        run(Examples.EX1);
        String log = Files.readString(tempDir.resolve("log.txt"));
        int a = log.indexOf("ExeStack:");
        int b = log.indexOf("SymTable:");
        int c = log.indexOf("Out:");
        int d = log.indexOf("FileTable:");
        int e = log.indexOf("Heap:");

        assertTrue(0 <= a && a < b && b < c && c < d);
    }

    @Test
    void ex6AllocatesDirectAndNestedReferences() throws MyException {
        PrgState state = PrgState.of(Examples.EX6);
        IRepository repo = new Repository(state, tempDir.resolve("log6.txt").toString());
        new Controller(repo, false).allStep();

        assertEquals(
                List.of(new RefValue(1, new IntType()), new RefValue(2, new RefType(new IntType()))),
                state.getOut().toList()
        );
        assertEquals(new IntValue(20), state.getHeap().get(1));
        assertEquals(new RefValue(1, new IntType()), state.getHeap().get(2));
    }

    @Test
    void ex7ReadsDirectAndNestedHeapValues() throws MyException {
        PrgState state = PrgState.of(Examples.EX7);
        IRepository repo = new Repository(state, tempDir.resolve("log7.txt").toString());
        new Controller(repo, false).allStep();

        assertEquals(
                List.of(new IntValue(20), new IntValue(25)),
                state.getOut().toList()
        );
    }

    @Test
    void ex8UpdatesHeapInPlaceWithWriteHeap() throws MyException {
        PrgState state = PrgState.of(Examples.EX8);
        IRepository repo = new Repository(state, tempDir.resolve("log8.txt").toString());
        new Controller(repo, false).allStep();

        assertEquals(
                List.of(new IntValue(20), new IntValue(35)),
                state.getOut().toList()
        );
        assertEquals(new IntValue(30), state.getHeap().get(1));
    }

    @Test
    void ex9PreservesIndirectlyReachableAddressWithSafeGarbageCollector() throws MyException {
        PrgState state = PrgState.of(Examples.EX9);
        IRepository repo = new Repository(state, tempDir.resolve("log9.txt").toString());
        new Controller(repo, false).allStep();

        assertEquals(List.of(new IntValue(20)), state.getOut().toList());
    }

    @Test
    void ex10ExecutesWhileLoopAndPrintsFinalValue() throws MyException {
        PrgState state = PrgState.of(Examples.EX10);
        IRepository repo = new Repository(state, tempDir.resolve("log10.txt").toString());
        new Controller(repo, false).allStep();

        assertEquals(
                List.of(new IntValue(4), new IntValue(3), new IntValue(2), new IntValue(1), new IntValue(0)),
                state.getOut().toList()
        );
    }
}
