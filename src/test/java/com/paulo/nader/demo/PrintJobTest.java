package com.paulo.nader.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

/**
 * Tests the behavior of {@link PrintJob}.
 */
class PrintJobTest {

    // PJ-01
    @Test
    void returnsAssignedPrintId() {
        PrintJob job = new PrintJob(2001L, "uploads/model.stl", "user-42", null);

        assertEquals(2001L, job.getPrintId());
    }

    // PJ-02
    @Test
    void defaultsToPrintIdZero() {
        PrintJob job = new PrintJob("uploads/model.stl");

        assertEquals(0L, job.getPrintId());
    }

    // PJ-03
    @Test
    void returnsAssignedFilePath() {
        PrintJob job = new PrintJob("uploads/model.stl");

        assertEquals("uploads/model.stl", job.getFilePath());
    }

    // PJ-04
    @Test
    void returnsNullForMissingFilePath() {
        PrintJob job = new PrintJob(null);

        assertNull(job.getFilePath());
    }

    // PJ-05
    @Test
    void returnsSubmittingUserId() {
        PrintJob job = new PrintJob(2001L, "uploads/model.stl", "user-42", null);

        assertEquals("user-42", job.getUserId());
    }

    // PJ-06
    @Test
    void returnsNullForMissingUserId() {
        PrintJob job = new PrintJob("uploads/model.stl");

        assertNull(job.getUserId());
    }

    // PJ-07
    @Test
    void returnsAssignedEstimatedPrintTime() {
        PrintJob job = new PrintJob("uploads/model.stl");
        job.setEstimatedPrintTime(120L);

        assertEquals(120L, job.getEstimatedPrintTime());
    }

    // PJ-08
    @Test
    void defaultsToEstimatedPrintTimeZero() {
        PrintJob job = new PrintJob("uploads/model.stl");

        assertEquals(0L, job.getEstimatedPrintTime());
    }

    // PJ-09
    @Test
    void updatesFilePath() {
        PrintJob job = new PrintJob("uploads/model.stl");
        job.setFilePath("uploads/test.stl");

        assertEquals("uploads/test.stl", job.getFilePath());
    }

    // PJ-10
    @Test
    void storesNullAndEmptyFilePathsAsSupplied() {
        PrintJob nullPathJob = new PrintJob("uploads/model.stl");
        PrintJob emptyPathJob = new PrintJob("uploads/model.stl");

        nullPathJob.setFilePath(null);
        emptyPathJob.setFilePath("");

        assertNull(nullPathJob.getFilePath());
        assertEquals("", emptyPathJob.getFilePath());
    }

    // PJ-11
    @Test
    void updatesEstimatedPrintTime() {
        PrintJob job = new PrintJob("uploads/model.stl");
        job.setEstimatedPrintTime(60L);

        job.setEstimatedPrintTime(120L);

        assertEquals(120L, job.getEstimatedPrintTime());
    }

    // PJ-12
    @Test
    void rejectsNegativeEstimatedPrintTime() {
        PrintJob job = new PrintJob("uploads/model.stl");

        assertThrows(IllegalArgumentException.class,
                () -> job.setEstimatedPrintTime(-10L));
    }

    // PJ-13
    @Test
    void acceptsZeroEstimatedPrintTime() {
        PrintJob job = new PrintJob("uploads/model.stl");

        job.setEstimatedPrintTime(0L);

        assertEquals(0L, job.getEstimatedPrintTime());
    }

    // PJ-14
    @Test
    void updatesPrintId() {
        PrintJob job = new PrintJob("uploads/model.stl");

        job.setPrintId(3001L);

        assertEquals(3001L, job.getPrintId());
    }

    // PJ-15
    @Test
    void updatesUserId() {
        PrintJob job = new PrintJob("uploads/model.stl");

        job.setUserId("user-99");

        assertEquals("user-99", job.getUserId());
    }

    // PJ-16
    @Test
    void storesNullAndEmptyUserIdsAsSupplied() {
        PrintJob nullUserJob = new PrintJob("uploads/model.stl");
        PrintJob emptyUserJob = new PrintJob("uploads/model.stl");

        nullUserJob.setUserId(null);
        emptyUserJob.setUserId("");

        assertNull(nullUserJob.getUserId());
        assertEquals("", emptyUserJob.getUserId());
    }

    // PJ-17
    @Test
    void updatesStatus() {
        PrintJob job = new PrintJob("uploads/model.stl");

        job.setStatus(PrintStatus.COMPLETED);

        assertEquals(PrintStatus.COMPLETED, job.getStatus());
    }

    // PJ-18
    @Test
    void statusConstructorSetsAllAssignedValues() {
        PrintSettings settings = new PrintSettings(50, false, true);

        PrintJob job = new PrintJob(
                2002L,
                "uploads/status.stl",
                PrintStatus.PRINTING,
                "user-42",
                settings);

        assertEquals(2002L, job.getPrintId());
        assertEquals("uploads/status.stl", job.getFilePath());
        assertEquals(PrintStatus.PRINTING, job.getStatus());
        assertEquals("user-42", job.getUserId());
        assertSame(settings, job.getPrintSettings());
    }

    // PJ-19
    @Test
    void fourArgumentConstructorSetsWaitingStatus() {
        PrintSettings settings = new PrintSettings(20, true, false);

        PrintJob job = new PrintJob(
                2001L,
                "uploads/model.stl",
                "user-42",
                settings);

        assertEquals(PrintStatus.WAITING, job.getStatus());
        assertSame(settings, job.getPrintSettings());
    }

    // PJ-20
    @Test
    void returnsAssignedPrintSettings() {
        PrintSettings settings = new PrintSettings(30, false, true);
        PrintJob job = new PrintJob(
                2001L,
                "uploads/model.stl",
                "user-42",
                settings);

        assertSame(settings, job.getPrintSettings());
    }

    // PJ-21
    @Test
    void filePathConstructorDefaultsPrintJobFieldsToUnassignedValues() {
        PrintJob job = new PrintJob("uploads/model.stl");

        assertEquals(0L, job.getPrintId());
        assertNull(job.getUserId());
        assertNull(job.getPrintSettings());
        assertNull(job.getStatus());
        assertEquals(0L, job.getEstimatedPrintTime());
    }

    // PJ-22
    @Test
    void toStringIncludesAllPrintJobFields() {
        PrintSettings settings = new PrintSettings(25, true, false);
        PrintJob job = new PrintJob(
                2001L,
                "uploads/model.stl",
                "user-42",
                settings);
        job.setEstimatedPrintTime(120L);

        assertEquals(
                "PrintJob [printId=2001, filePath=uploads/model.stl, userId=user-42, "
                        + "printSettings=PrintSettings [infillPercentage=25, useRaft=true, useSupports=false], "
                        + "estimatedPrintTime=120, status=WAITING]",
                job.toString());
    }
}
