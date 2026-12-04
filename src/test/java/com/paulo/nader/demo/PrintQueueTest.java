package com.paulo.nader.demo;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.sql.SQLException;
import java.util.NoSuchElementException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PrintQueueTest {

    private DatabaseController databaseController;
    private PrintQueue printQueue;
    private SLQueue<PrintJob> queue;

    @BeforeEach
    void setUp() throws SQLException {
        databaseController = mock(DatabaseController.class);
        queue = new SLQueue<>();

        when(databaseController.getQueuedPrints()).thenReturn(queue);
        when(databaseController.getCurrentPrint()).thenReturn(null);

        printQueue = new PrintQueue(databaseController);
    }

    @Test
    void getPrintQueueReturnsQueue() {
        assertSame(queue, printQueue.getPrintQueue());
    }

    @Test
    void addAddsJobToQueueAndSavesIt() throws SQLException {
        PrintJob job = new PrintJob(1L, "model.stl", "user-1", null);

        assertTrue(printQueue.add(job));

        verify(databaseController).savePrintJob(job);
        assertSame(job, queue.toList().get(0));
    }

    @Test
    void addReturnsFalseWhenDatabaseSaveFails() throws SQLException {
        PrintJob job = new PrintJob(1L, "model.stl", "user-1", null);
        doThrow(new SQLException()).when(databaseController).savePrintJob(job);

        assertFalse(printQueue.add(job));
        assertTrue(queue.toList().isEmpty());
    }

    @Test
    void removeRemovesJobFromQueueAndDatabase() throws SQLException {
        PrintJob job = new PrintJob(1L, "model.stl", "user-1", null);
        queue.enqueue(job);

        assertTrue(printQueue.remove(job));

        verify(databaseController).removePrintJob(1L);
        assertTrue(queue.toList().isEmpty());
    }

    @Test
    void removeReturnsFalseWhenDatabaseRemovalFails() throws SQLException {
        PrintJob job = new PrintJob(1L, "model.stl", "user-1", null);
        queue.enqueue(job);
        doThrow(new SQLException())
                .when(databaseController).removePrintJob(1L);

        assertFalse(printQueue.remove(job));
        assertSame(job, queue.toList().get(0));
    }

    @Test
    void moveMovesJobAndSavesQueue() throws SQLException {
        PrintJob first = new PrintJob(1L, "first.stl", "user-1", null);
        PrintJob second = new PrintJob(2L, "second.stl", "user-1", null);
        queue.enqueue(first);
        queue.enqueue(second);

        assertTrue(printQueue.move(second, 0));

        assertSame(second, queue.toList().get(0));
        verify(databaseController).savePrintQueue(printQueue);
    }

    @Test
    void moveReturnsFalseWhenDatabaseSaveFails() throws SQLException {
        PrintJob first = new PrintJob(1L, "first.stl", "user-1", null);
        PrintJob second = new PrintJob(2L, "second.stl", "user-1", null);
        queue.enqueue(first);
        queue.enqueue(second);

        doThrow(new SQLException())
                .when(databaseController).savePrintQueue(printQueue);

        assertFalse(printQueue.move(second, 0));
    }

    @Test
    void moveReturnsFalseWhenJobCannotBeMoved() throws SQLException {
        PrintJob job = new PrintJob(1L, "model.stl", "user-1", null);
        queue.enqueue(job);

        assertFalse(printQueue.move(job, 5));

        verify(databaseController, never()).savePrintQueue(printQueue);
    }

    @Test
    void cancelCancelsJobAndSavesCompletedPrint() throws SQLException {
        PrintJob job = new PrintJob(1L, "model.stl", "user-1", null);
        queue.enqueue(job);

        assertTrue(printQueue.cancel(job));

        assertEquals(PrintStatus.CANCELLED, job.getStatus());
        assertTrue(queue.toList().isEmpty());
        verify(databaseController).saveCompletedPrint(job);
        verify(databaseController).removePrintJob(1L);
    }

    @Test
    void cancelReturnsFalseWhenJobIsNotQueued() throws SQLException {
        PrintJob job = new PrintJob(1L, "model.stl", "user-1", null);

        assertFalse(printQueue.cancel(job));

        verify(databaseController, never()).saveCompletedPrint(job);
    }

    @Test
    void startNextPrintStartsQueuedJob() throws SQLException {
        PrintJob job = new PrintJob(1L, "model.stl", "user-1", null);
        queue.enqueue(job);

        PrintJob result = printQueue.startNextPrint();

        assertSame(job, result);
        assertSame(job, printQueue.getCurrentPrint());
        assertEquals(PrintStatus.PRINTING, job.getStatus());

        verify(databaseController).saveCompletedPrint(job);
        verify(databaseController).removePrintJob(1L);
    }

    @Test
    void startNextPrintReturnsNullWhenDatabaseFails() throws SQLException {
        PrintJob job = new PrintJob(1L, "model.stl", "user-1", null);
        queue.enqueue(job);

        doThrow(new SQLException())
                .when(databaseController).saveCompletedPrint(job);

        assertNull(printQueue.startNextPrint());
    }

    @Test
    void getCurrentPrintReturnsCurrentPrint() throws SQLException {
        PrintJob job = new PrintJob(1L, "model.stl", "user-1", null);

        when(databaseController.getCurrentPrint()).thenReturn(job);

        PrintQueue anotherQueue = new PrintQueue(databaseController);

        assertSame(job, anotherQueue.getCurrentPrint());
    }

    @Test
    void constructorLoadsQueuedAndCurrentPrints() throws SQLException {
        PrintJob job = new PrintJob(1L, "model.stl", "user-1", null);
        SLQueue<PrintJob> loadedQueue = new SLQueue<>();
        loadedQueue.enqueue(job);

        when(databaseController.getQueuedPrints()).thenReturn(loadedQueue);
        when(databaseController.getCurrentPrint()).thenReturn(job);

        PrintQueue anotherQueue = new PrintQueue(databaseController);

        assertSame(loadedQueue, anotherQueue.getPrintQueue());
        assertSame(job, anotherQueue.getCurrentPrint());
    }
}