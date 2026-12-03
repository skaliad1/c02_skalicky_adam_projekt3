package rasterize;

import raster.Raster;

import java.awt.Color;

public abstract class LineRasterizer {
    protected Raster raster;
    protected Color color = Color.WHITE;

    public LineRasterizer(Raster raster) {
        this.raster = raster;
    }

    public void setColor(Color color) {
        if (color != null) {
            this.color = color;
        }
    }

    public abstract void rasterize(int x1, int y1, int x2, int y2);
}