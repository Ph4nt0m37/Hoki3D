package com.paulo.nader.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyLong;

import java.util.List;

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
    void testGetPrintQueueReturnsSameQueueInstance() {
        SLQueue<PrintJob> queue1 = printQueue.getPrintQueue();
        SLQueue<PrintJob> queue2 = printQueue.getPrintQueue();

        assertSame(queue1, queue2,
                "Both calls should return the same queue instance");
    }

    @Test
    void testAddPrintJob() {
        PrintJob job = new PrintJob("awesome.stl");

        assertTrue(printQueue.add(job));

        assertTrue(printQueue.getPrintQueue().contains(job),
                "Queue should contain the added print job");
    }

    @Test
    void testAddMultiplePrintJobs() {
        PrintJob job1 = new PrintJob("awesome.stl");
        PrintJob job2 = new PrintJob("awesome.stl");

        printQueue.add(job1);
        printQueue.add(job2);

        assertTrue(printQueue.getPrintQueue().contains(job1));
        assertTrue(printQueue.getPrintQueue().contains(job2));
    }

    @Test
    void testRemovePrintJob() {
        PrintJob job = new PrintJob("awesome.stl");

        printQueue.add(job);
        printQueue.remove(job);

        assertFalse(printQueue.getPrintQueue().contains(job),
                "Queue should no longer contain the removed job");
    }

    @Test
    void testRemoveJobDoesNotRemoveOtherJobs() {
        PrintJob job1 = new PrintJob("awesome.stl");
        PrintJob job2 = new PrintJob("awesome.stl");

        printQueue.add(job1);
        printQueue.add(job2);

        printQueue.remove(job1);

        assertFalse(printQueue.getPrintQueue().contains(job1));
        assertTrue(printQueue.getPrintQueue().contains(job2));
    }

    @Test
    void testAddingSameJobTwice() {
        PrintJob job = new PrintJob("awesome.stl");

        printQueue.add(job);
        printQueue.add(job);

        SLQueue<PrintJob> printQueueContents = printQueue.getPrintQueue();

        assertTrue(printQueueContents.contains(job));
        assertEquals(2, printQueueContents.size());
    }

    @Test
    void testConstructorLoadsQueuedPrintsFromDatabase() throws SQLException {
        SLQueue<PrintJob> loadedQueue = new SLQueue<>();
        loadedQueue.enqueue(new PrintJob(
                1001L,
                "loaded.stl",
                "user-42", null));
        when(databaseController.getQueuedPrints()).thenReturn(loadedQueue);

        PrintQueue loadedPrintQueue = new PrintQueue(databaseController);

        assertSame(loadedQueue, loadedPrintQueue.getPrintQueue());
        assertEquals(1, loadedPrintQueue.getPrintQueue().size());
    }

    @Test
    void testConstructorUsesEmptyQueueWhenLoadingFails() throws SQLException {
        when(databaseController.getQueuedPrints())
                .thenThrow(new SQLException("Database unavailable"));

        PrintQueue failedPrintQueue = new PrintQueue(databaseController);

        assertTrue(failedPrintQueue.getPrintQueue().isEmpty());
    }

    @Test
    void testAddPrintSavesJobBeforeEnqueuing() throws SQLException {
        PrintJob job = new PrintJob(
                1001L,
                "new-job.stl",
                "user-42", null);

        assertTrue(printQueue.add(job));

        verify(databaseController).savePrintJob(job);
        assertSame(job, queue.toList().get(0));
    }

    @Test
    void testAddPrintReturnsFalseAndDoesNotEnqueueWhenDatabaseSaveFails()
            throws SQLException {
        PrintJob job = new PrintJob(
                1001L,
                "new-job.stl",
                "user-42", null);
        doThrow(new SQLException("Database unavailable"))
                .when(databaseController)
                .savePrintJob(job);

        assertFalse(printQueue.add(job));
        assertTrue(queue.toList().isEmpty());
    }

    @Test
    void testRemovePrintRemovesDatabaseAndQueueEntry() throws SQLException {
        PrintJob job = new PrintJob(
                1001L,
                "remove-job.stl",
                "user-42", null);
        printQueue.add(job);

        assertTrue(printQueue.remove(job));

        verify(databaseController).removePrintJob(1L);
        assertTrue(queue.toList().isEmpty());
    }

    @Test
    void testRemovePrintReturnsFalseAndKeepsQueueWhenDatabaseFails()
            throws SQLException {
        PrintJob job = new PrintJob(
                1001L,
                "remove-job.stl",
                "user-42", null);
        printQueue.getPrintQueue().enqueue(job);
        doThrow(new SQLException("Database unavailable"))
                .when(databaseController)
                .removePrintJob(1001L);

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
    void testStartNextPrintReturnsNullWhenDatabaseSaveFails()
            throws SQLException {
        PrintJob nextJob = new PrintJob(
                1001L,
                "next-job.stl",
                "user-42", null);
        queue.enqueue(nextJob);
        doThrow(new SQLException("Database unavailable"))
                .when(databaseController)
                .saveCompletedPrint(nextJob);

        assertNull(printQueue.startNextPrint());
    }
    
    @Test
    void testMovePrintJobToFront() throws SQLException {
        PrintJob job1 = new PrintJob(
                1001L, "first.stl", "user-42", null);
        PrintJob job2 = new PrintJob(
                1002L, "second.stl", "user-42", null);

        printQueue.add(job1);
        printQueue.add(job2);

        assertTrue(printQueue.move(job2, 0));

        assertSame(job2, queue.peek());
        assertEquals(List.of(job2, job1), queue.toList());
        assertEquals(2, queue.size());

        verify(databaseController).savePrintQueue(printQueue);
    }

    @Test
    void testMovePrintJobToRear() throws SQLException {
        PrintJob job1 = new PrintJob(
                1001L, "first.stl", "user-42", null);
        PrintJob job2 = new PrintJob(
                1002L, "second.stl", "user-42", null);
        PrintJob job3 = new PrintJob(
                1003L, "third.stl", "user-42", null);

        printQueue.add(job1);
        printQueue.add(job2);
        printQueue.add(job3);

        assertTrue(printQueue.move(job1, 2));

        assertEquals(List.of(job2, job3, job1), queue.toList());
        assertEquals(3, queue.size());

        verify(databaseController).savePrintQueue(printQueue);
    }

    @Test
    void testMovePrintJobToMiddle() throws SQLException {
        PrintJob job1 = new PrintJob(
                1001L, "first.stl", "user-42", null);
        PrintJob job2 = new PrintJob(
                1002L, "second.stl", "user-42", null);
        PrintJob job3 = new PrintJob(
                1003L, "third.stl", "user-42", null);

        printQueue.add(job1);
        printQueue.add(job2);
        printQueue.add(job3);

        assertTrue(printQueue.move(job3, 1));

        assertEquals(List.of(job1, job3, job2), queue.toList());
        assertEquals(3, queue.size());

        verify(databaseController).savePrintQueue(printQueue);
    }

    @Test
    void testMoveNonexistentPrintJob() throws SQLException {
        PrintJob existingJob = new PrintJob(
                1001L, "existing.stl", "user-42", null);
        PrintJob missingJob = new PrintJob(
                1002L, "missing.stl", "user-42", null);

        printQueue.add(existingJob);

        assertFalse(printQueue.move(missingJob, 0));
        assertEquals(1, queue.size());
        assertSame(existingJob, queue.peek());

        verify(databaseController, never())
                .savePrintQueue(printQueue);
    }

    @Test
    void testMovePrintJobToInvalidPosition() throws SQLException {
        PrintJob job = new PrintJob(
                1001L, "first.stl", "user-42", null);

        printQueue.add(job);

        assertFalse(printQueue.move(job, -1));
        assertFalse(printQueue.move(job, 10));

        assertSame(job, queue.peek());
        assertEquals(1, queue.size());

        verify(databaseController, never())
                .savePrintQueue(printQueue);
    }

    @Test
    void testMovePrintReturnsFalseWhenDatabaseFails()
            throws SQLException {
        PrintJob job1 = new PrintJob(
                1001L, "first.stl", "user-42", null);
        PrintJob job2 = new PrintJob(
                1002L, "second.stl", "user-42", null);

        printQueue.add(job1);
        printQueue.add(job2);

        doThrow(new SQLException("Database unavailable"))
                .when(databaseController)
                .savePrintQueue(printQueue);

        assertFalse(printQueue.move(job2, 0));

        verify(databaseController).savePrintQueue(printQueue);
    }
    
    @Test
    void testCancelPrintJob() throws SQLException {
        PrintJob job = new PrintJob(
                1001L, "cancel.stl", "user-42", null);

        printQueue.add(job);

        assertTrue(printQueue.cancel(job));

        assertFalse(queue.contains(job));
        assertTrue(queue.isEmpty());
        assertEquals(PrintStatus.CANCELLED, job.getStatus());

        verify(databaseController).removePrintJob(1001L);
        verify(databaseController).saveCompletedPrint(job);
    }

    @Test
    void testCancelNonexistentPrintJob() throws SQLException {
        PrintJob job = new PrintJob(
                1001L, "missing.stl", "user-42", null);

        assertFalse(printQueue.cancel(job));

        assertTrue(queue.isEmpty());
        assertEquals(PrintStatus.WAITING, job.getStatus());

        
        verify(databaseController, never())
                .removePrintJob(anyLong());

        verify(databaseController, never())
                .saveCompletedPrint(any());
    }

    @Test
    void testCancelPrintDoesNotRemoveOtherJobs() {
        PrintJob job1 = new PrintJob(
                1001L, "first.stl", "user-42", null);
        PrintJob job2 = new PrintJob(
                1002L, "second.stl", "user-42", null);

        printQueue.add(job1);
        printQueue.add(job2);

        assertTrue(printQueue.cancel(job1));

        assertFalse(queue.contains(job1));
        assertTrue(queue.contains(job2));
        assertEquals(1, queue.size());

        assertEquals(PrintStatus.CANCELLED, job1.getStatus());
        assertEquals(PrintStatus.WAITING, job2.getStatus());
    }

    @Test
    void testCancelPrintReturnsFalseWhenDatabaseSaveFails()
            throws SQLException {
        PrintJob job = new PrintJob(
                1001L, "cancel.stl", "user-42", null);

        printQueue.add(job);

        doThrow(new SQLException("Database unavailable"))
                .when(databaseController)
                .saveCompletedPrint(job);

        assertFalse(printQueue.cancel(job));

        verify(databaseController).saveCompletedPrint(job);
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
