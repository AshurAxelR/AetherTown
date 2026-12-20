package com.xrbpowered.aethertown.world.gen.plot.houses;

import static com.xrbpowered.aethertown.world.gen.plot.houses.IllumLayer.*;

import java.util.Random;

import org.joml.Vector3f;

public class IllumPattern {

	public static final IllumPattern legacy = new IllumPattern(living, new Vector3f(0.5f, 0.8f, 0.8f), new Vector3f(1, 1, 1), false).setDim(0.35f, 0.1f);
	public static final IllumPattern residential = new IllumPattern(living, new Vector3f(0.5f, 0.8f, 0.8f), new Vector3f(0.8f, 0.9f, 1f), false).setDim(0.85f, 0f);

	public static final IllumPattern shop = new IllumPattern(alwaysOn, new Vector3f(1.0f, 0.9f, 0.8f), new Vector3f(1.0f, 1.0f, 0.9f), true).setTrigger(2.25f, 2.75f);
	public static final IllumPattern officeLobby = new IllumPattern(officeHours, new Vector3f(1.0f, 0.9f, 0.6f), new Vector3f(1.0f, 1.0f, 0.8f), true).setTrigger(1.9f, 2.35f);
	public static final IllumPattern office = new IllumPattern(officeHours, new Vector3f(1.0f, 0.9f, 0.6f), new Vector3f(1.0f, 1.0f, 0.8f), true).setDim(0.65f, 0.3f).setTrigger(1.9f, 2.35f);
	public static final IllumPattern restaurant = new IllumPattern(leisure, new Vector3f(0.5f, 0.8f, 0.8f), new Vector3f(0.9f, 0.85f, 0.9f), false).setTrigger(1.95f, 2.5f);
	public static final IllumPattern hotel = new IllumPattern(alwaysOn, new Vector3f(0.6f, 0.9f, 0.85f), new Vector3f(0.75f, 0.9f, 0.9f), false).setTrigger(1.85f, 2.2f);
	public static final IllumPattern hotelRooms = new IllumPattern(living, new Vector3f(0.35f, 0.8f, 0.8f), new Vector3f(0.6f, 0.85f, 0.9f), false).setTrigger(1.5f, 2f).setDim(0.65f, 0.15f);
	public static final IllumPattern hospital = new IllumPattern(alwaysOn, new Vector3f(0.9f, 0.9f, 0.8f), new Vector3f(0.95f, 0.95f, 1.0f), true).setTrigger(2f);
	public static final IllumPattern hospitalWards = new IllumPattern(living, new Vector3f(0.9f, 0.9f, 0.5f), new Vector3f(0.95f, 0.95f, 0.9f), true).setTrigger(2f).setDim(0.65f, 0.4f);
	public static final IllumPattern library = new IllumPattern(education, new Vector3f(0.7f, 0.9f, 0.85f), new Vector3f(0.8f, 0.9f, 0.9f), false).setTrigger(2.5f, 2.65f);
	
	public IllumLayer layer;
	public Vector3f low, high;
	public boolean cool = false;
	public float dimRate = 0;
	public float dim = 0.05f;
	public float minTrigger = 1.6f;
	public float maxTrigger = 2f;

	public IllumPattern(IllumLayer layer, Vector3f low, Vector3f high, boolean cool) {
		this.layer = layer;
		this.low = low;
		this.high = high;
		this.cool = cool;
	}
	
	public IllumPattern setDim(float rate, float dim) {
		this.dimRate = rate;
		this.dim = dim;
		return this;
	}

	public IllumPattern setTrigger(float min, float max) {
		this.minTrigger = min;
		this.maxTrigger = max;
		return this;
	}

	public IllumPattern setTrigger(float value) {
		return setTrigger(value, value);
	}
	
	public float getTrigger(float offs) {
		return minTrigger + (maxTrigger-minTrigger)*offs;
	}

	public static Vector3f calcMod(Random random, IllumPattern illum) {
		if(illum==null)
			return null;
		float r, g, b;
		if(illum.cool) {
			b = random.nextFloat()*(illum.high.z-illum.low.z)+illum.low.z;
			g = b*(random.nextFloat()*(illum.high.y-illum.low.y)+illum.low.y);
			r = g*(random.nextFloat()*(illum.high.x-illum.low.x)+illum.low.x);
		}
		else {
			r = random.nextFloat()*(illum.high.x-illum.low.x)+illum.low.x;
			g = r*(random.nextFloat()*(illum.high.y-illum.low.y)+illum.low.y);
			b = g*(random.nextFloat()*(illum.high.z-illum.low.z)+illum.low.z);
		}
		Vector3f mod = new Vector3f(r, g, b);
		if(random.nextFloat()<illum.dimRate)
			mod.mul(illum.dim);
		return mod;
	}
}
