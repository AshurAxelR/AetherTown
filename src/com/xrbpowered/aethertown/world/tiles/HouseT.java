package com.xrbpowered.aethertown.world.tiles;

import java.awt.Color;
import java.util.Random;

import org.joml.Vector3f;

import com.xrbpowered.aethertown.AetherTown;
import com.xrbpowered.aethertown.actions.ObserverPointProvider;
import com.xrbpowered.aethertown.actions.TileAction;
import com.xrbpowered.aethertown.render.BasicGeometry;
import com.xrbpowered.aethertown.render.LevelRenderer;
import com.xrbpowered.aethertown.render.ObjectShader;
import com.xrbpowered.aethertown.render.TexColor;
import com.xrbpowered.aethertown.render.tiles.IllumTileComponent;
import com.xrbpowered.aethertown.render.tiles.IllumTileObjectInfo;
import com.xrbpowered.aethertown.render.tiles.TileComponent;
import com.xrbpowered.aethertown.render.tiles.TileObjectInfo;
import com.xrbpowered.aethertown.utils.Corner;
import com.xrbpowered.aethertown.utils.Dir;
import com.xrbpowered.aethertown.utils.MathUtils;
import com.xrbpowered.aethertown.world.Level;
import com.xrbpowered.aethertown.world.Tile;
import com.xrbpowered.aethertown.world.Tile.SubInfo;
import com.xrbpowered.aethertown.world.TileTemplate;
import com.xrbpowered.aethertown.world.Token;
import com.xrbpowered.aethertown.world.gen.Fences;
import com.xrbpowered.aethertown.world.gen.plot.houses.ArchitectureStyle;
import com.xrbpowered.aethertown.world.gen.plot.houses.ArchitectureTileSet;
import com.xrbpowered.aethertown.world.gen.plot.houses.HouseGenerator;
import com.xrbpowered.aethertown.world.gen.plot.houses.IllumLayer;
import com.xrbpowered.aethertown.world.gen.plot.houses.IllumPattern;

public class HouseT extends TileTemplate implements ObserverPointProvider {

	public static final float lookoutY = AetherTown.pawnHeight / Tile.ysize;
	public static final Color upperWallColor = new Color(0xd5ceba);
	public static final int roofHeight = 6;
	
	public static final HouseT template = new HouseT();
	
	private static TileComponent roof, roofEndLeft, roofEndRight;
	
	public class HouseTile extends Tile {
		public int groundy;
		public Vector3f[] illum;
		public boolean steps = false;

		public HouseTile() {
			super(HouseT.this);
		}
		
		@Override
		public void place(Level level, int x, int y, int z, Dir d) {
			super.place(level, x, y, z, d);
			groundy = basey;
		}
	}
	
	@Override
	public Tile createTile() {
		return new HouseTile();
	}
	
	@Override
	public String getTileInfo(Tile tile) {
		if(tile.sub.i==0 && tile.sub.j==0)
			return ((HouseGenerator) tile.sub.parent).getInfo();
		else
			return super.getTileInfo(tile);
	}
	
	@Override
	public TileAction getTileAction(Tile tile) {
		if(tile.sub.i==0 && tile.sub.j==0)
			return ((HouseGenerator) tile.sub.parent).getAction(false);
		else
			return null;
	}

	@Override
	public TileAction getTileAltAction(Tile tile) {
		if(tile.sub.i==0 && tile.sub.j==0)
			return ((HouseGenerator) tile.sub.parent).getAction(true);
		else
			return null;
	}

	@Override
	public int getFixedYStrength() {
		return 1;
	}
	
	@Override
	public int getGroundY(Tile tile, Corner c) {
		return ((HouseTile) tile).groundy;
	}
	
	@Override
	public int getBlockY(Tile tile) {
		HouseGenerator house = (HouseGenerator) tile.sub.parent;
		return tile.basey + house.arch.getRoofY() + HouseT.roofHeight;
	}
	
	@Override
	public int getFenceY(Tile tile, Corner c) {
		HouseGenerator house = (HouseGenerator) tile.sub.parent;
		return tile.basey + house.arch.getRoofY() - 1;
	}
	
	@Override
	public int getLightBlockY(Tile tile) {
		HouseGenerator house = (HouseGenerator) tile.sub.parent;
		return tile.basey + house.arch.getRoofY() + HouseT.roofHeight/2;
	}
	
	@Override
	public float getYOut(Tile tile, Dir d, float sout, float sx, float sz, float prevy) {
		if(((HouseTile) tile).steps && d==tile.d.flip())
			return Fences.getFenceYOut(tile.basey, sout);
		else
			return Float.NEGATIVE_INFINITY;
	}
	
	@Override
	public void createComponents() {
		ArchitectureTileSet.createComponents();
		roof = new TileComponent(
				BasicGeometry.slope(Tile.size, roofHeight*Tile.ysize, ObjectShader.vertexInfo),
				ChurchT.roofTexture);
		roofEndLeft = new TileComponent(
				BasicGeometry.slopeSideLeft(Tile.size, roofHeight*Tile.ysize, ObjectShader.vertexInfo),
				TexColor.get(upperWallColor));
		roofEndRight = new TileComponent(
				BasicGeometry.slopeSideRight(Tile.size, roofHeight*Tile.ysize, ObjectShader.vertexInfo),
				TexColor.get(upperWallColor));
	}

	@Override
	public void decorateTile(Tile atile, Random random) {
		HouseTile tile = (HouseTile) atile;
		HouseGenerator house = (HouseGenerator) tile.sub.parent;
		tile.illum = new Vector3f[house.arch.floorCount];
		for(int f=0; f<tile.illum.length; f++)
			tile.illum[f] = IllumPattern.calcMod(random, house.arch.getIllum(f));
		if(tile.sub.i==0 && tile.sub.j==0 && tile.getAdj(tile.d.flip()).t==StreetSlope.template1)
			tile.steps = true;
	}
	
	@Override
	public void createGeometry(Tile atile, LevelRenderer r) {
		HouseTile tile = (HouseTile) atile;
		r.terrain.addWalls(tile);
		if(tile.steps)
			Fences.steps.addInstance(r, new TileObjectInfo(tile).rotate(tile.d.flip()));
		
		SubInfo sub = tile.sub;
		HouseGenerator house = (HouseGenerator) sub.parent;
		ArchitectureStyle arch = house.arch;
		int[] yloc = tile.level.h.yloc(tile.x, tile.z);
		
		int left = -house.left+house.marginLeft;
		int right = house.right-house.marginRight;
		int front = house.marginFront;
		int back = house.fwd-house.marginBack;
		
		for(int f=0; f<arch.floorCount; f++) {
			IllumLayer illumLayer = arch.getIllumLayer(f);
			IllumPattern illum = arch.getIllum(f);
			float illumTrigger = illum==null ? 0f : illum.getTrigger(house.illumTriggerOffs);
			Vector3f illumMod = tile.illum[f];
			r.blockLighting.addLight(illumLayer, tile, tile.basey+arch.getLightY(f), illumMod, 0.35f, true);
			if(sub.j==front)
				(f==0 && sub.i==0 && sub.j==front ? arch.getDoor() : arch.getWall(f, Dir.south, tile, yloc))
						.addInstance(r, new IllumTileObjectInfo(tile, 0, arch.getFloorY(f), 0)
						.illum(illumLayer, illumTrigger).illumMod(illumMod).rotate(tile.d.flip()));
			if(sub.i==left)
				arch.getWall(f, Dir.west, tile, yloc).addInstance(r, new IllumTileObjectInfo(tile, 0, arch.getFloorY(f), 0)
						.illum(illumLayer, illumTrigger).illumMod(illumMod).rotate(tile.d.ccw()));
			if(sub.i==right)
				arch.getWall(f, Dir.east, tile, yloc).addInstance(r, new IllumTileObjectInfo(tile, 0, arch.getFloorY(f), 0)
						.illum(illumLayer, illumTrigger).illumMod(illumMod).rotate(tile.d.cw()));
			if(sub.j==back)
				arch.getWall(f, Dir.north, tile, yloc).addInstance(r, new IllumTileObjectInfo(tile, 0, arch.getFloorY(f), 0)
						.illum(illumLayer, illumTrigger).illumMod(illumMod).rotate(tile.d));
			
			if(f==0 && sub.i==0 && sub.j==front) {
				IllumTileComponent sign = house.role.getSign();
				if(sign!=null) {
					Dir da = house.right>=house.left ? tile.d.cw() : tile.d.ccw();
					sign.addInstance(r, new IllumTileObjectInfo(tile, -tile.d.dx*0.5f+da.dx*0.5f, house.role.getSignY(), -tile.d.dz*0.5f+da.dz*0.5f)
							.illum(illumLayer, illumTrigger).rotate(tile.d.flip()));
				}
			}
		}

		int roofy = arch.getRoofY();
		if(house.alignStraight) {
			roof.addInstance(r, new TileObjectInfo(tile, 0, roofy, 0).rotate(sub.i==left ? tile.d.ccw() : tile.d.cw()));
			if(sub.j==front)
				(sub.i==left ? roofEndLeft : roofEndRight).addInstance(r, new TileObjectInfo(tile, 0, roofy, 0).rotate(tile.d.flip()));
			if(sub.j==back)
				(sub.i==left ? roofEndRight : roofEndLeft).addInstance(r, new TileObjectInfo(tile, 0, roofy, 0));
		}
		else {
			roof.addInstance(r, new TileObjectInfo(tile, 0, roofy, 0).rotate(sub.j==0 ? tile.d.flip() : tile.d));
			if(sub.i==left)
				(sub.j==house.fwd ? roofEndLeft : roofEndRight).addInstance(r, new TileObjectInfo(tile, 0, roofy, 0).rotate(tile.d.ccw()));
			if(sub.i==right)
				(sub.j==house.fwd ? roofEndRight : roofEndLeft).addInstance(r, new TileObjectInfo(tile, 0, roofy, 0).rotate(tile.d.cw()));
		}
	}
	
	private TileObjectInfo getObserverPoint(HouseGenerator house, int i, int j, Dir d, int f, int dright) {
		Token t = house.tokenAt(i, j);
		Tile atile = t.level.map[t.x][t.z];
		if(!(atile instanceof HouseTile)) {
			System.err.printf("getObserverPoint(): Tile at[%d, %d] is not HouseTile\n", i, j);
			return null;
		}
		HouseTile tile = (HouseTile) atile;

		ArchitectureStyle arch = house.arch;
		int[] yloc = tile.level.h.yloc(tile.x, tile.z);
		if(arch.isBlankWall(f, d, tile, yloc))
			return null;

		Dir td = tile.d.apply(d);
		return TileObjectInfo.forDOut(tile, td, 0.52f, dright*0.22f, arch.getFloorY(f) + lookoutY);
	}
	
	@Override
	public TileObjectInfo[][] getObserverPoints(Tile tile, boolean alt) {
		HouseGenerator house = (HouseGenerator) tile.sub.parent;
		ArchitectureStyle arch = house.arch;
		
		int left = -house.left+house.marginLeft;
		int right = house.right-house.marginRight;
		int front = house.marginFront;
		int back = house.fwd-house.marginBack;
		
		int row0, rows;
		if(house.addRole==null) {
			row0 = 0;
			rows = arch.floorCount;
		}
		else if(alt) {
			row0 = 1;
			rows = arch.floorCount-1;
		}
		else {
			row0 = 0;
			rows = 1;
		}
		int cols = (right-left+back-front+2)*4;
		TileObjectInfo[][] points = new TileObjectInfo[rows][cols];
		
		for(int row=0; row<rows; row++) {
			int f = row+row0;
			int col = 0;
			for(int i=0; i>=left; i--) {
				points[row][col++] = getObserverPoint(house, i, front, Dir.south, f, -1);
				points[row][col++] = getObserverPoint(house, i, front, Dir.south, f, 1);
			}
			for(int j=front; j<=back; j++) {
				points[row][col++] = getObserverPoint(house, left, j, Dir.west, f, -1);
				points[row][col++] = getObserverPoint(house, left, j, Dir.west, f, 1);
			}
			for(int i=left; i<=right; i++) {
				points[row][col++] = getObserverPoint(house, i, back, Dir.north, f, -1);
				points[row][col++] = getObserverPoint(house, i, back, Dir.north, f, 1);
			}
			for(int j=back; j>=front; j--) {
				points[row][col++] = getObserverPoint(house, right, j, Dir.east, f, -1);
				points[row][col++] = getObserverPoint(house, right, j, Dir.east, f, 1);
			}
			for(int i=right; i>0; i--) {
				points[row][col++] = getObserverPoint(house, i, front, Dir.south, f, -1);
				points[row][col++] = getObserverPoint(house, i, front, Dir.south, f, 1);
			}
		}
		return points;
	}
	
	@Override
	public boolean finalizeTile(Tile atile, Random random) {
		HouseTile tile = (HouseTile) atile;
		int max = tile.basey;
		int lim = tile.basey+1000;
		int maxGround = tile.basey;
		for(Dir d : Dir.values()) {
			Tile adj = tile.getAdj(d);
			if(adj==null)
				continue;
			if(adj.t==Hill.template && Hill.template.getMaxDelta(adj)>=6) {
				int[] yloc = tile.level.h.yloc(adj.x, adj.z);
				int maxy = MathUtils.max(yloc);
				if(maxy>max) {
					max = maxy;
					if(max>lim) max = lim;
				}
				if(maxy>maxGround)
					maxGround = maxy;
			}
			if(adj.t.getFixedYStrength()>1) {
				int y = adj.getGroundY();
				if(y<lim) {
					lim = y;
					if(max>lim) max = lim;
				}
				if(y>maxGround)
					maxGround = y;
			}
		}
		HouseGenerator house = (HouseGenerator) tile.sub.parent;
		if(maxGround>tile.basey+house.arch.maxGround()) {
			house.remove();
			HouseGenerator.resetHouseList(tile.level);
			return true;
		}
		return house.arch.matchGround(tile, max);
	}
	
	public static boolean allowLamp(Tile tile) {
		if(tile.t!=template || tile.sub==null)
			return true;
		HouseGenerator house = (HouseGenerator) tile.sub.parent;
		return tile.sub.i!=0 || tile.sub.j!=0 || house.arch.allowLampAtDoor();
	}
	
}
