/****************************************************************************
* Copyright (C) 2019 Eric Mor
*
* This file is part of SporeModder FX.
*
* SporeModder FX is free software: you can redistribute it and/or modify
* it under the terms of the GNU General Public License as published by
* the Free Software Foundation, either version 3 of the License, or
* (at your option) any later version.
*
* This program is distributed in the hope that it will be useful,
* but WITHOUT ANY WARRANTY; without even the implied warranty of
* MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
* GNU General Public License for more details.
*
* You should have received a copy of the GNU General Public License
* along with this program.  If not, see <http://www.gnu.org/licenses/>.
****************************************************************************/
package sporemodder.file.effects;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import sporemodder.HashManager;
import sporemodder.file.argscript.ArgScriptArguments;
import sporemodder.file.argscript.ArgScriptBlock;
import sporemodder.file.argscript.ArgScriptEnum;
import sporemodder.file.argscript.ArgScriptLine;
import sporemodder.file.argscript.ArgScriptParser;
import sporemodder.file.argscript.ArgScriptStream;
import sporemodder.file.argscript.ArgScriptWriter;
import sporemodder.file.filestructures.StreamReader;
import sporemodder.file.filestructures.StreamWriter;
import sporemodder.util.ColorRGB;

public class LightEffect extends EffectComponent {
	
	public static final String KEYWORD = "light";
	public static final int TYPE_CODE = 0x000A;
	
	public static final EffectComponentFactory FACTORY = new Factory();
	
	public static final ArgScriptEnum ENUM_TYPE = new ArgScriptEnum();
	static {
		ENUM_TYPE.add(0, "ambient");
		ENUM_TYPE.add(1, "dir");
		ENUM_TYPE.add(1, "directional");
		ENUM_TYPE.add(2, "point");
		ENUM_TYPE.add(3, "spot");
		ENUM_TYPE.add(4, "area");

		// Darkspore enums
		ENUM_TYPE.add(5, "hemisphere");
		ENUM_TYPE.add(6, "line");
		ENUM_TYPE.add(32, "user1");
		ENUM_TYPE.add(33, "user2");
		ENUM_TYPE.add(34, "user3");
		ENUM_TYPE.add(35, "user4");
	}
	
	public static final int FLAG_SUSTAIN = 8;
	public static final int FLAG_SUSTAIN_DARKSPORE = 1;

	public int flags;  // ?
	public int type;  // byte
	public float life;
	public int loop;  // short
	public final List<ColorRGB> color = new ArrayList<ColorRGB>(Arrays.asList(ColorRGB.white()));
	public final List<Float> strength = new ArrayList<Float>(Arrays.asList(1.0f));
	public final List<Float> size = new ArrayList<Float>(Arrays.asList(1.0f));  // also spotWidth
	public float spotWidthPenumbra;

	// Darkspore (version 4)
	public ColorRGB diffuseColor = ColorRGB.white();
	public ColorRGB specularColor = ColorRGB.white();
	public ColorRGB bumpColor = ColorRGB.white();	// just a guess
	public float range = Float.MAX_VALUE;
	public final float[] rangeExtend = new float[3];
	public float spotWidth = 1.0f;
	// field_80 -> spotWidthPenumbra
	public float falloff;
	public final ResourceID texture = new ResourceID();
	public final byte[] tileUV = {1, 1};
	public byte frameStart;
	public byte frameCount;
	public byte frameRandom;
	public float frameSpeed;

	
	public LightEffect(EffectDirectory effectDirectory, int version) {
		super(effectDirectory, version);
	}
	
	@Override public void copy(EffectComponent _effect) {
		LightEffect effect = (LightEffect) _effect;
		
		flags = effect.flags;
		type = effect.type;
		life = effect.life;
		loop = effect.loop;
		color.addAll(effect.color);
		strength.addAll(effect.strength);
		size.addAll(effect.size);
		spotWidthPenumbra = effect.spotWidthPenumbra;
	}
	
	@Override public void read(StreamReader in) throws IOException {
		
		System.out.println(in.getFilePointer());
		
		flags = in.readInt();  // & 0xF ?
		type = in.readByte();
		
		if (version > 1) 
		{
			life = in.readFloat();
			loop = in.readShort();
		}
		
		int colorCount = in.readInt();
		for (int i = 0; i < colorCount; i++) {
			ColorRGB color = new ColorRGB();
			color.readLE(in);
			this.color.add(color);
		}
		
		int strengthCount = in.readInt();
		for (int i = 0; i < strengthCount; i++) strength.add(in.readFloat());
		
		int sizeCount = in.readInt();
		for (int i = 0; i < sizeCount; i++) size.add(in.readFloat());
		
		if (version == 4) {
			diffuseColor.readLE(in);
			specularColor.readLE(in);
			bumpColor.readLE(in);
			range = in.readFloat();
			in.readFloats(rangeExtend);
			spotWidth = in.readFloat();
			spotWidthPenumbra = in.readFloat();
			falloff = in.readFloat();
			texture.read(in);
			tileUV[0] = in.readByte();
			tileUV[1] = in.readByte();
			frameStart = in.readByte();
			frameCount = in.readByte();
			frameRandom = in.readByte();
			frameSpeed = in.readFloat();
		} else spotWidthPenumbra = in.readFloat();
	}

	@Override public void write(StreamWriter out) throws IOException {
		out.writeInt(flags);
		out.writeByte(type);
		
		if (version > 1) {
			out.writeFloat(life);
			out.writeShort(loop);
		}
		
		out.writeInt(color.size());
		for (ColorRGB f : color) f.writeLE(out);
		
		out.writeInt(strength.size());
		for (float f : strength) out.writeFloat(f);
		
		out.writeInt(size.size());
		for (float f : size) out.writeFloat(f);
		
		if (version == 4) {
			diffuseColor.writeLE(out);
			specularColor.writeLE(out);
			bumpColor.writeLE(out);
			out.writeFloat(range);
			out.writeFloats(rangeExtend);
			out.writeFloat(spotWidth);
			out.writeFloat(spotWidthPenumbra);
			out.writeFloat(falloff);
			texture.write(out);
			out.writeByte(tileUV[0]);
			out.writeByte(tileUV[0]);
			out.writeByte(frameStart);
			out.writeByte(frameCount);
			out.writeByte(frameRandom);
			out.writeFloat(frameSpeed);
		} else out.writeFloat(spotWidthPenumbra);
	}
	
	// Darkspore address 00cbf770
	protected static class Parser extends EffectBlockParser<LightEffect> {
		@Override
		protected LightEffect createEffect(EffectDirectory effectDirectory) {
			return new LightEffect(effectDirectory, 2);
		}

		@Override
		protected void additionalLineParsing(ArgScriptLine line) {
			effect.version = line.hasFlag("darkspore") ? FACTORY.getMaxVersion() : 2;
		}

		@Override
		public void addParsers() {
			
			final ArgScriptArguments args = new ArgScriptArguments();

			this.addParser("type", ArgScriptParser.create((parser, line) -> {
				if (line.getArguments(args, 1)) {
					effect.type = ENUM_TYPE.get(args, 0);
				}
			}));
			
			this.addParser("life", ArgScriptParser.create((parser, line) -> {
				Number value = null;
				
				if (line.getArguments(args, 1) && (value = stream.parseFloat(args, 0)) != null) {
					effect.life = value.floatValue();
				}
				
				if (line.hasFlag("single")) {
					effect.loop = 1;
				}
				else if (line.getOptionArguments(args, "loop", 0, 1)) {
					if (args.size() == 1 && (value = stream.parseInt(args, 0)) != null) {
						effect.loop = value.intValue();
					}
					else {
						effect.loop = 0;
					}
				}
				else if (line.getOptionArguments(args, "sustain", 0, 1)) {
					if (args.size() == 1 && (value = stream.parseInt(args, 0)) != null) {
						effect.loop = value.intValue();
					}
					else {
						effect.loop = 1;
					}
					effect.flags |= effect.version != 4 ? FLAG_SUSTAIN : FLAG_SUSTAIN_DARKSPORE;
				}
			}));
			
			this.addParser(ArgScriptParser.create((parser, line) -> {
				if (line.getArguments(args, 1, Integer.MAX_VALUE)) {
					boolean parseDiffuseColor = effect.version == 4 && effect.color.size() == 1;
					if (!parseDiffuseColor) {
						effect.color.clear();
						stream.parseColorRGBs(args, effect.color);
					} else stream.parseColorRGB(args, 0, effect.diffuseColor);
				}
			}), "color", "colour");
			
			this.addParser(ArgScriptParser.create((parser, line) -> {
				if (line.getArguments(args, 1, Integer.MAX_VALUE)) {
					boolean parseDiffuseColor = effect.version == 4 && effect.color.size() == 1;
					if (!parseDiffuseColor) {
						effect.color.clear();
						stream.parseColorRGB255s(args, effect.color);
					} else stream.parseColorRGB255(args, 0, effect.diffuseColor);
				}
			}), "color255", "colour255");
			
			this.addParser("size", ArgScriptParser.create((parser, line) -> {
				if (line.getArguments(args, 1, Integer.MAX_VALUE)) {
					effect.size.clear();
					stream.parseFloats(args, effect.size);
				}
			}));
			
			this.addParser("spotWidth", ArgScriptParser.create((parser, line) -> {
				Number value = null;
				if (line.getArguments(args, 1, Integer.MAX_VALUE)) {
					boolean parseSpotWidth = effect.version == 4 && effect.size.size() == 1;
					if (!parseSpotWidth) {
						effect.spotWidth = 1.0f;
						effect.size.clear();
						stream.parseFloats(args, effect.size);
					} else effect.spotWidth = stream.parseFloat(args, 0);
				}
				
				if (line.getOptionArguments(args, "penumbra", 1) && (value = stream.parseFloat(args, 0)) != null) {
					effect.spotWidthPenumbra = value.floatValue();
				}

				if (effect.version == 4 && line.getOptionArguments(args, "falloff", 1) &&
				(value = stream.parseFloat(args, 0)) != null) {
					effect.falloff = value.floatValue();
				}
			}));

			this.addParser("DiffuseColor", ArgScriptParser.create((parser, line) -> {
				if (line.getArguments(args, 1)) {
					stream.parseColorRGB(args, 0, effect.diffuseColor);
				}
			}));
			this.addParser("SpecularColor", ArgScriptParser.create((parser, line) -> {
				if (line.getArguments(args, 1)) {
					stream.parseColorRGB(args, 0, effect.specularColor);
				}
			}));
			this.addParser("BumpColor", ArgScriptParser.create((parser, line) -> {
				if (line.getArguments(args, 1)) {
					stream.parseColorRGB(args, 0, effect.bumpColor);
				}
			}));

			this.addParser("strength", ArgScriptParser.create((parser, line) -> {
				if (line.getArguments(args, 1, Integer.MAX_VALUE)) {
					effect.strength.clear();
					stream.parseFloats(args, effect.strength);
				}
			}));

			this.addParser("range", ArgScriptParser.create((parser, line) -> {
				if (line.getArguments(args, 1)) {
					effect.range = stream.parseFloat(args, 0);

					if (line.getOptionArguments(args, "constant", 1)) {
						effect.rangeExtend[0] =  stream.parseFloat(args, 0);
					}
					if (line.getOptionArguments(args, "linear", 1)) {
						effect.rangeExtend[1] =  stream.parseFloat(args, 0);
					}
					if (line.getOptionArguments(args, "quadratic", 1)) {
						effect.rangeExtend[2] =  stream.parseFloat(args, 0);
					}
				}
			}));

			this.addParser("texture", ArgScriptParser.create((parser, line) -> {
				if (line.getArguments(args, 1)) {
					effect.texture.parse(args, 0);

					if (line.getOptionArguments(args, "tile", 1, 2)) {
						effect.tileUV[0] = stream.parseByte(args, 0);

						if (args.size() == 2) {
							effect.tileUV[1] = stream.parseByte(args, 1);
						}
					}
				}
			}));
			
			this.addParser("frames", ArgScriptParser.create((parser, line) -> {
				if (line.getOptionArguments(args, "speed", 1)) {
					effect.frameSpeed = stream.parseFloat(args, 0);
				}
				if (line.getOptionArguments(args, "count", 1)) {
					effect.frameCount = stream.parseByte(args, 0);
				}
				if (line.getOptionArguments(args, "start", 1)) {
					effect.frameStart = stream.parseByte(args, 0);
				}
				if (line.getOptionArguments(args, "random", 1)) {
					effect.frameRandom = stream.parseByte(args, 0);
				}
			}));
			
			this.addParser("flags", ArgScriptParser.create((parser, line) -> {
				Number value = null;
				if (line.getArguments(args, 1) && (value = stream.parseInt(args, 0)) != null) {
					effect.flags = value.intValue();
				}
			}));
		}
	}
	
	public static class Factory implements EffectComponentFactory {
		@Override public Class<? extends EffectComponent> getComponentClass() {
			return LightEffect.class;
		}
		@Override public String getKeyword() {
			return KEYWORD;
		}
		@Override
		public int getTypeCode() {
			return TYPE_CODE;
		}

		@Override
		public int getMinVersion() {
			return 1;
		}

		@Override
		public int getMaxVersion() {
			return 4;
		}
		
		@Override
		public void addEffectParser(ArgScriptStream<EffectUnit> stream) {
			stream.addParser(KEYWORD, new Parser());
		}
		
		@Override
		public void addGroupEffectParser(ArgScriptBlock<EffectUnit> effectBlock) {
			effectBlock.addParser(KEYWORD, VisualEffectBlock.createGroupParser(TYPE_CODE));
		}

		@Override
		public EffectComponent create(EffectDirectory effectDirectory, int version) {
			return new LightEffect(effectDirectory, version);
		}

		@Override
		public boolean onlySupportsInline() {
			return false;
		}
	}

	@Override 
	public void addComponentEffect() {}
	
	@Override
	public EffectComponentFactory getFactory() {
		return FACTORY;
	}
	
	@Override
	public void toArgScript(ArgScriptWriter writer) {
		writer.command(KEYWORD).arguments(name).flag("darkspore", version == FACTORY.getMaxVersion()).startBlock();
		
		writer.command("type").arguments(ENUM_TYPE.get(type));
		
		writer.command("life").floats(life);

		int flag_sustain = version != 4 ? FLAG_SUSTAIN : FLAG_SUSTAIN_DARKSPORE;
		if (loop == 1 && (flags & flag_sustain) != flag_sustain) writer.option("single");
		else if ((flags & flag_sustain) == 0) writer.option("loop").ints(loop);
		else writer.option("sustain").ints(loop);
		
		if (color.size() > 1) writer.command("color").colors(color);
		writer.command("strength").floats(strength);
		if (version != 4) {
			if (spotWidthPenumbra != 0) writer.command("spotWidth").floats(size)
					.option("penumbra").floats(spotWidthPenumbra);
			
			else writer.command("size").floats(size);
		} else {
			if (spotWidth != 1.0f) writer.command("spotWidth").floats(spotWidth);
			else writer.command("spotWidth").floats(size);

			if (spotWidthPenumbra != 0) writer.option("penumbra").floats(spotWidthPenumbra);
			if (falloff != 0) 			writer.option("falloff").floats(falloff);
		}

		if (version == 4) {
			if (diffuseColor != ColorRGB.white()) writer.command("DiffuseColor").color(diffuseColor);
			if (specularColor != ColorRGB.white()) writer.command("SpecularColor").color(specularColor);
			if (bumpColor != ColorRGB.white()) writer.command("BumpColor").color(bumpColor);

			if (!strength.isEmpty()) writer.command("strength").floats(strength);
			if (range != Float.MAX_VALUE || rangeExtend[0] != 0 || rangeExtend[1] != 0 || rangeExtend[2] != 0) {
				writer.command("range").floats(range);
				if (rangeExtend[0] != 0) writer.option("constant").floats(rangeExtend[0]);
				if (rangeExtend[1] != 0) writer.option("linear").floats(rangeExtend[1]);
				if (rangeExtend[2] != 0) writer.option("quadratic").floats(rangeExtend[2]);
			}
			if (!texture.isDefault()) writer.command("texture").arguments(texture);

			if (frameSpeed != 0 || frameCount != 0 || frameStart != 0 || frameRandom != 0) {
				writer.command("frames");
				if (frameSpeed != 0) writer.option("speed").floats(frameSpeed);
				if (frameCount != 0) writer.option("count").arguments(frameCount);
				if (frameStart != 0) writer.option("start").arguments(frameStart);
				if (frameRandom != 0) writer.option("random").arguments(frameRandom);
			}
		}
		
		if (flags != 0) writer.command("flags").arguments(HashManager.get().hexToString(flags));
		
		writer.endBlock().commandEND();
	}
}
