package com.xrbpowered.aethertown.render.env;

import static com.xrbpowered.aethertown.utils.ColorBlend.toVector;
import static com.xrbpowered.gl.res.shader.Shader.uniform;

import java.awt.Color;

import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL20;

import com.xrbpowered.aethertown.render.BlockLighting;
import com.xrbpowered.aethertown.utils.MathUtils;
import com.xrbpowered.aethertown.world.Tile;
import com.xrbpowered.aethertown.world.gen.plot.houses.IllumLayer;
import com.xrbpowered.aethertown.world.stars.WorldTime;

public class ShaderEnvironment {

	public static interface EnvironmentShader {
		public int getProgramId();
		public EnvironmentUniforms getEnvironmentUniforms();
	}
	
	public static class EnvironmentUniforms {
		private int cloudColorLocation;
		private int horizonColorLocation;
		private int zenithColorLocation;
		private int lightSkyColorLocation;
		private int lightSkyDirectionLocation;

		private int illumTriggerLocation;
		private int illumMaskLocation;
		private int fogNearLocation;
		private int fogFarLocation;

		private int cloudTopLocation;
		private int cloudBottomLocation;
		private int cloudNearLocation;

		private int lightDirectionLocation;
		private int lightColorLocation;
		private int midColorLocation;
		private int shadowColorLocation;

		private int lightWashTopLocation;
		private int lightWashBottomLocation;
		private int lightSkyWashLocation;

		private int flashColorLocation;

		public EnvironmentUniforms(int pId) {
			storeUniformLocations(pId);
		}
		
		public void storeUniformLocations(int pId) {
			cloudColorLocation = GL20.glGetUniformLocation(pId, "cloudColor");
			horizonColorLocation = GL20.glGetUniformLocation(pId, "horizonColor");
			zenithColorLocation = GL20.glGetUniformLocation(pId, "zenithColor");
			lightSkyColorLocation = GL20.glGetUniformLocation(pId, "lightSkyColor");
			lightSkyDirectionLocation = GL20.glGetUniformLocation(pId, "lightSkyDirection");

			illumTriggerLocation = GL20.glGetUniformLocation(pId, "illumTrigger");
			illumMaskLocation = GL20.glGetUniformLocation(pId, "illumMask");
			
			fogNearLocation = GL20.glGetUniformLocation(pId, "fogNear");
			fogFarLocation = GL20.glGetUniformLocation(pId, "fogFar");
			
			cloudTopLocation = GL20.glGetUniformLocation(pId, "cloudTop");
			cloudBottomLocation = GL20.glGetUniformLocation(pId, "cloudBottom");
			cloudNearLocation = GL20.glGetUniformLocation(pId, "cloudNear");
			
			lightDirectionLocation = GL20.glGetUniformLocation(pId, "lightDirection");
			lightColorLocation = GL20.glGetUniformLocation(pId, "lightColor");
			midColorLocation = GL20.glGetUniformLocation(pId, "midColor");
			shadowColorLocation = GL20.glGetUniformLocation(pId, "shadowColor");

			lightWashTopLocation = GL20.glGetUniformLocation(pId, "lightWashTop");
			lightWashBottomLocation = GL20.glGetUniformLocation(pId, "lightWashBottom");
			lightSkyWashLocation = GL20.glGetUniformLocation(pId, "lightSkyWash");

			flashColorLocation = GL20.glGetUniformLocation(pId, "flashColor");
		}
		
		public void updateUniforms(int pId, ShaderEnvironment env) {
			GL20.glUseProgram(pId);
			
			uniform(cloudColorLocation, env.cloudColor);
			uniform(horizonColorLocation, env.horizonColor);
			uniform(zenithColorLocation, env.zenithColor);
			uniform(lightSkyColorLocation, env.lightSkyColor);
			uniform(lightSkyDirectionLocation, env.lightSkyDirection);

			GL20.glUniform1f(illumTriggerLocation, BlockLighting.illumTrigger);
			GL20.glUniform1i(illumMaskLocation, env.illumMask);
			
			GL20.glUniform1f(fogNearLocation, env.fogNear);
			GL20.glUniform1f(fogFarLocation, env.fogFar);
			
			GL20.glUniform1f(cloudTopLocation, env.cloudTop);
			GL20.glUniform1f(cloudBottomLocation, env.cloudBottom);
			GL20.glUniform1f(cloudNearLocation, env.cloudNear);
			
			uniform(lightDirectionLocation, env.lightDirection);
			uniform(lightColorLocation, env.lightColor);
			uniform(midColorLocation, env.midColor);
			uniform(shadowColorLocation, env.shadowColor);

			GL20.glUniform1f(lightWashTopLocation, env.lightWashTop);
			GL20.glUniform1f(lightWashBottomLocation, env.lightWashBottom);
			GL20.glUniform1f(lightSkyWashLocation, env.lightSkyWash);

			uniform(flashColorLocation, flashOn ? flashColor : Color.BLACK);

			GL20.glUseProgram(0);
		}
	}
	
	public static boolean flashOn = false;
	public static Color flashColor = new Color(0x777777);
	
	public final Vector3f lightDirection = new Vector3f(-0.55f, -0.65f, -0.45f);
	public final Vector3f lightSkyDirection = new Vector3f(-0.55f, -0.65f, -0.45f);
	public final Vector4f lightColor = toVector(new Color(0xffffff), null);
	public final Vector4f midColor = toVector(new Color(0xccccbb), null);
	public final Vector4f shadowColor = toVector(new Color(0x8899bb), null);

	public final Vector4f cloudColor = toVector(new Color(0xf1f8fa), null);
	public final Vector4f horizonColor = toVector(new Color(0xdaefef), null);
	public final Vector4f zenithColor = toVector(new Color(0x98d3ef), null);
	public final Vector4f lightSkyColor = toVector(new Color(0xf2f7ff), null);
	
	public float fogNear = 15f*Tile.size;
	public float fogFar = 63f*Tile.size;
	
	public float cloudTop = 0f;
	public float cloudBottom = -30f;
	public float cloudNear = 20f;
	
	public boolean renderStars = false;
	public float lightWashTop = 1f;
	public float lightWashBottom = 1f;
	public float lightSkyWash = 1f;
	
	public int illumMask = 0;
	
	public ShaderEnvironment() {
	}
	
	public ShaderEnvironment(ShaderEnvironment s) {
		copyFrom(s);
	}

	public ShaderEnvironment setLightColors(Color lightColor, Color midColor, Color shadowColor) {
		toVector(lightColor, this.lightColor);
		toVector(midColor, this.midColor);
		toVector(shadowColor, this.shadowColor);
		return this;
	}
	
	public ShaderEnvironment setSkyColors(Color cloudColor, Color horizonColor, Color zenithColor, Color lightSkyColor) {
		toVector(cloudColor, this.cloudColor);
		toVector(horizonColor, this.horizonColor);
		toVector(zenithColor, this.zenithColor);
		toVector(lightSkyColor, this.lightSkyColor);
		return this;
	}

	public ShaderEnvironment setRenderStars(boolean r, float lightWashTop, float lightWashBottom, float lightSkyWash) {
		this.renderStars = r;
		this.lightWashTop = lightWashTop;
		this.lightWashBottom = lightWashBottom;
		this.lightSkyWash = lightSkyWash;
		return this;
	}
	
	public ShaderEnvironment setLighting(Vector4f sun, int hourOfDay) {
		lightDirection.set(-sun.x, -Math.abs(sun.y), -sun.z);
		lightSkyDirection.set(-sun.x, -sun.y, -sun.z);
		illumMask = IllumLayer.getMask(hourOfDay);
		return this;
	}
	
	public void recalc(Vector4f sun) {
		setLighting(sun, WorldTime.getHourOfDay());
	}

	public void updateShader(EnvironmentShader shader) {
		shader.getEnvironmentUniforms().updateUniforms(shader.getProgramId(), this);
	}

	public void copyFrom(ShaderEnvironment s) {
		lightDirection.set(s.lightDirection);
		lightSkyDirection.set(s.lightSkyDirection);
		lightColor.set(s.lightColor);
		midColor.set(s.midColor);
		shadowColor.set(s.shadowColor);

		cloudColor.set(s.cloudColor);
		horizonColor.set(s.horizonColor);
		zenithColor.set(s.zenithColor);
		lightSkyColor.set(s.lightSkyColor);
		
		fogNear = s.fogNear;
		fogFar = s.fogFar;
		
		renderStars = s.renderStars;
		lightWashTop = s.lightWashTop;
		lightWashBottom = s.lightWashBottom;
		lightSkyWash = s.lightSkyWash;
	}

	public void blend(ShaderEnvironment s0, ShaderEnvironment s1, float s) {
		s0.lightColor.lerp(s1.lightColor, s, this.lightColor);
		s0.midColor.lerp(s1.midColor, s, this.midColor);
		s0.shadowColor.lerp(s1.shadowColor, s, this.shadowColor);

		s0.cloudColor.lerp(s1.cloudColor, s, this.cloudColor);
		s0.horizonColor.lerp(s1.horizonColor, s, this.horizonColor);
		s0.zenithColor.lerp(s1.zenithColor, s, this.zenithColor);
		s0.lightSkyColor.lerp(s1.lightSkyColor, s, this.lightSkyColor);
		
		fogNear = MathUtils.lerp(s0.fogNear, s1.fogNear, s);
		fogFar = MathUtils.lerp(s0.fogFar, s1.fogFar, s);
		
		renderStars = s0.renderStars || s1.renderStars;
		lightWashTop = MathUtils.lerp(s0.lightWashTop, s1.lightWashTop, s);
		lightWashBottom = MathUtils.lerp(s0.lightWashBottom, s1.lightWashBottom, s);
		lightSkyWash = MathUtils.lerp(s0.lightSkyWash, s1.lightSkyWash, s);
	}
	
	// obsolete
	public static ShaderEnvironment clearDay = new ShaderEnvironment();

	// obsolete
	public static ShaderEnvironment evening = new ShaderEnvironment()
			.setLightColors(
					new Color(0xfff2d9),
					new Color(0x4d73cc),
					new Color(0x405999))
			.setSkyColors(
					new Color(0xefe8db),
					new Color(0xccd1e6),
					new Color(0x99a3bb),
					new Color(0xf2f7ff));

	public static ShaderEnvironment twilight = new ShaderEnvironment()
			.setLightColors(
					new Color(0xaa776d),
					new Color(0x444455),
					new Color(0x22273e))
			.setSkyColors(
					new Color(0x50546d),
					new Color(0x5b6682), // 0x6b7692
					new Color(0x353c5a),
					new Color(0x8baacc))
			.setRenderStars(true, 0.3f, 0.5f, 1f);

	public static ShaderEnvironment clearNight = new ShaderEnvironment()
			.setLightColors(
					new Color(0x03040b), // 0x111527 // 0x03040b
					new Color(0x010103), // 0x020407 // 0x010103
					new Color(0x000000))
			.setSkyColors(
					new Color(0x0e1520), // 0x0e1520 // 171c22),
					new Color(0x050b13),
					new Color(0x000204),
					new Color(0x00050e19, true))
			.setRenderStars(true, 0f, 0.4f, 0f);

	public static ShaderEnvironment cloudyNight = new ShaderEnvironment()
			.setLightColors(
					new Color(0x111517),
					new Color(0x07090a),
					new Color(0x030505))
			.setSkyColors(
					new Color(0x17150e),
					new Color(0x0b0b07),
					new Color(0x12110b),
					new Color(0x0015140e, true));

	public static ShaderEnvironment newDay = new ShaderEnvironment()
			.setLightColors(
					new Color(0xffffff),
					new Color(0xb0aea1),
					new Color(0x4a5f7d))
			.setSkyColors(
					new Color(0xf1f8fa),
					new Color(0xdae9ee),
					new Color(0x4099e8),
					new Color(0xd6eefa));

	public static ShaderEnvironment newDawn = new ShaderEnvironment()
			.setLightColors(
					new Color(0xffcd8c), // 0xffe2b9
					new Color(0x5574bc), // 0x4d73cc
					new Color(0x405999))
			.setSkyColors(
					new Color(0xf0e8d4),
					new Color(0xd4e1ec),
					new Color(0x6883c4),
					new Color(0xd7e8ee));

	public static ShaderEnvironment daybreak = new ShaderEnvironment()
			.setLightColors(
					new Color(0xffaf75),
					new Color(0x5e6293),
					new Color(0x31406b))
			.setSkyColors(
					new Color(0xd4b99e),
					new Color(0xb0b3c6),
					new Color(0x516b98),
					new Color(0xd5c6b8))
			.setRenderStars(true, 0.75f, 0.85f, 1f);

}
