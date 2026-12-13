/*
 * Decompiled with CFR 0.152.
 */
package me.alpha432.oyvey.util.render.batch;

public final class BatchStats {
    private int submittedGlyphs;
    private int submittedImages;
    private int quads;
    private int vertices;
    private int indices;
    private int textures;
    private int drawCalls;

    public void reset() {
        this.submittedGlyphs = 0;
        this.submittedImages = 0;
        this.quads = 0;
        this.vertices = 0;
        this.indices = 0;
        this.textures = 0;
        this.drawCalls = 0;
    }

    void addGlyph() {
        ++this.submittedGlyphs;
    }

    void addImage() {
        ++this.submittedImages;
    }

    void addQuad() {
        ++this.quads;
        this.vertices += 4;
        this.indices += 6;
    }

    void addDrawCall() {
        ++this.textures;
        ++this.drawCalls;
    }

    public void copyFrom(BatchStats other) {
        this.submittedGlyphs = other.submittedGlyphs;
        this.submittedImages = other.submittedImages;
        this.quads = other.quads;
        this.vertices = other.vertices;
        this.indices = other.indices;
        this.textures = other.textures;
        this.drawCalls = other.drawCalls;
    }

    public int submittedGlyphs() {
        return this.submittedGlyphs;
    }

    public int submittedImages() {
        return this.submittedImages;
    }

    public int quads() {
        return this.quads;
    }

    public int vertices() {
        return this.vertices;
    }

    public int indices() {
        return this.indices;
    }

    public int textures() {
        return this.textures;
    }

    public int drawCalls() {
        return this.drawCalls;
    }

    public String toString() {
        return "BatchStats{glyphs=" + this.submittedGlyphs + ", images=" + this.submittedImages + ", quads=" + this.quads + ", vertices=" + this.vertices + ", indices=" + this.indices + ", textures=" + this.textures + ", drawCalls=" + this.drawCalls + "}";
    }
}

