package com.xrbpowered.aethertown.render.terrain;

import java.awt.Color;
import java.awt.image.BufferedImage;

import org.lwjgl.opengl.GL11;

import com.xrbpowered.aethertown.render.env.SeasonalTexture;
import com.xrbpowered.aethertown.world.tiles.Plaza;
import com.xrbpowered.gl.res.texture.Texture;

public class TerrainTexture extends SeasonalTexture {

	private static final int[] days = {14, 22, 35, 48, 56, 70, 77};
	
	private static final Color[][] colors = {
		{
			new Color(0x699b47),
			new Color(0x699b47),
			new Color(0x65993d),
			new Color(0x6a9c40),
			new Color(0x729d47),
			new Color(0x729d47),
			TerrainBuilder.snowColor
		},
		{
			new Color(0x5e8c47),
			new Color(0x689447),
			new Color(0x729c47),
			new Color(0x7da547),
			new Color(0x8eaa55),
			new Color(0xa3b167),
			TerrainBuilder.snowColor
		},
		{
			TerrainBuilder.cliffColor,
			TerrainBuilder.cliffColor,
			TerrainBuilder.cliffColor,
			TerrainBuilder.cliffColor,
			TerrainBuilder.cliffColor,
			TerrainBuilder.cliffColor,
			TerrainBuilder.cliffColor
		},
		{
			Plaza.plazaColor,
			Plaza.plazaColor,
			Plaza.plazaColor,
			Plaza.plazaColor,
			Plaza.plazaColor,
			Plaza.plazaColor,
			new Color(0xd5dadc)
		}
	};
	
	private static final TerrainMaterial defaultTerrain = TerrainMaterial.rock;
	
	private Texture[] ts = null;
	private TerrainMaterial[][] map;
	
	public TerrainTexture(int xsize, int zsize) {
		this.width = xsize;
		this.height = zsize;
		this.map = new TerrainMaterial[xsize][zsize];
	}
	
	public void set(int x, int z, TerrainMaterial c) {
		map[x][z] = c;
	}
	
	public TerrainTexture create() {
		ts = new Texture[days.length];
		for(int i=0; i<ts.length; i++) {
			BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
			int[] data = new int[width * height * 4];
			int offs = 0;
			for(int z=0; z<height; z++)
				for(int x=0; x<width; x++) {
					TerrainMaterial m = map[x][z];
					if(m==null)
						m = defaultTerrain;
					Color col = colors[m.ordinal()][i];
					data[offs+3] = 255;
					data[offs+0] = col.getRed();
					data[offs+1] = col.getGreen();
					data[offs+2] = col.getBlue();
					offs += 4;
				}
			img.getRaster().setPixels(0, 0, width, height, data);
			ts[i] = new Texture(img, true, false);
		}
		fillArray(days, ts);
		return this;
	}

	public void release() {
		if(ts!=null) {
			for(Texture t : ts)
				GL11.glDeleteTextures(t.getId());
		}
	}
}
