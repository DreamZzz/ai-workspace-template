package com.quickstart.template.platform.provider.ai.text;

public class TextGenerationChunk {
    private final String delta;
    private final int index;
    private final boolean done;
    private final String finishReason;

    public TextGenerationChunk(String delta, int index, boolean done, String finishReason) {
        this.delta = delta;
        this.index = index;
        this.done = done;
        this.finishReason = finishReason;
    }

    public static TextGenerationChunk delta(String delta, int index) {
        return new TextGenerationChunk(delta, index, false, null);
    }

    public static TextGenerationChunk done(int index, String finishReason) {
        return new TextGenerationChunk("", index, true, finishReason);
    }

    public String getDelta() {
        return delta;
    }

    public int getIndex() {
        return index;
    }

    public boolean isDone() {
        return done;
    }

    public String getFinishReason() {
        return finishReason;
    }
}
