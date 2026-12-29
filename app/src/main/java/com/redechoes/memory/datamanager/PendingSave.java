package com.redechoes.memory.datamanager;

import com.google.gson.JsonObject;

import java.util.concurrent.CompletableFuture;

/** A save whose file is being written in another thread. The DataManager completes it. */
public class PendingSave {

    private final int id;
    private final JsonObject data;
    private final CompletableFuture<Boolean> written;

    PendingSave(int id, JsonObject data, CompletableFuture<Boolean> written) {
        this.id = id;
        this.data = data;
        this.written = written;
    }

    /** True when the write has finished, also if it failed. */
    public boolean isDone() {
        return written.isDone();
    }

    int id() {
        return id;
    }

    JsonObject data() {
        return data;
    }

    /** To be called only when the write has finished. */
    boolean isWritten() {
        return !written.isCompletedExceptionally() && written.join();
    }
}
