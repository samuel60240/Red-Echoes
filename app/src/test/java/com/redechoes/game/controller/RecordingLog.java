package com.redechoes.game.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

/** Collects the warnings logged by a class while a test is running. Close it to stop. */
class RecordingLog extends Handler {

    final List<String> warnings = new ArrayList<>();
    private final Logger logger;

    RecordingLog(Class<?> source) {
        logger = Logger.getLogger(source.getName());
        logger.addHandler(this);
    }

    @Override
    public void publish(LogRecord record) {
        if (record.getLevel() == Level.WARNING) {
            warnings.add(record.getMessage());
        }
    }

    @Override
    public void flush() {
        // Nothing to flush
    }

    @Override
    public void close() {
        logger.removeHandler(this);
    }
}
