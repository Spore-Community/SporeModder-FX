package sporemodder.file.effects;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import sporemodder.HashManager;
import sporemodder.file.argscript.ArgScriptArguments;
import sporemodder.file.argscript.ArgScriptBlock;
import sporemodder.file.argscript.ArgScriptParser;
import sporemodder.file.argscript.ArgScriptStream;
import sporemodder.file.argscript.ArgScriptWriter;
import sporemodder.file.filestructures.StreamReader;
import sporemodder.file.filestructures.StreamWriter;
import sporemodder.file.filestructures.StructureEndian;
import sporemodder.file.filestructures.Structure;
import sporemodder.file.filestructures.StructureFieldEndian;
import sporemodder.file.filestructures.StructureLength;
import sporemodder.file.filestructures.metadata.StructureMetadata;
import sporemodder.util.ColorRGB;
import sporemodder.util.Vector4;

@Structure(StructureEndian.BIG_ENDIAN)
public class LabsCreatureEffect extends EffectComponent {
    /**
	* The structure metadata used for reading/writing this class.
	*/
	public static final StructureMetadata<LabsCreatureEffect> STRUCTURE_METADATA = StructureMetadata.generate(LabsCreatureEffect.class);
	
	public static final String KEYWORD = "labsCreature";
	public static final int TYPE_CODE = 0x0032;

	public static final int FLAG = 0x1;
	public static final int FLAG_COLOR = 0x2;
	public static final int FLAG_ALPHA = 0x4;
	public static final int FLAG_GLOW = 0x8;
	public static final int FLAG_PARAM0 = 0x10;
	public static final int FLAG_PARAM1 = 0x20;
	public static final int FLAG_MATERIAL = 0x40;
	public static final int FLAG_TRANSITION = 0x80;
	public static final int FLAG_SIZE = 0x100;
	public static final int FLAG_SUSTAIN = 0x4000000;

	public static final int FLAG_COLOR_OPT_REPLACE_SRC = 0x200;
	public static final int FLAG_COLOR_OPT_REPLACE_DST = 0x400000;
	public static final int FLAG_COLOR_OPT_ADD_SRC = 0x4000;
	public static final int FLAG_COLOR_OPT_ADD_DST = 0x80000;

	public static final int FLAG_ALPHA_OPT_REPLACE_SRC = 0x400;
	public static final int FLAG_ALPHA_OPT_REPLACE_DST = 0x100000;
	public static final int FLAG_ALPHA_OPT_ADD_SRC = 0x8000;
	public static final int FLAG_ALPHA_OPT_ADD_DST = 0x800000;

	public static final int FLAG_GLOW_OPT_REPLACE_SRC = 0x800;
	public static final int FLAG_GLOW_OPT_REPLACE_DST = 0x200000;
	public static final int FLAG_GLOW_OPT_ADD_SRC = 0x10000;
	public static final int FLAG_GLOW_OPT_ADD_DST = 0x1000000;

	public static final int FLAG_PARAM0_OPT_REPLACE_SRC = 0x1000;
	public static final int FLAG_PARAM0_OPT_ADD_SRC = 0x20000;

	public static final int FLAG_PARAM1_OPT_REPLACE_SRC = 0x2000;
	public static final int FLAG_PARAM1_OPT_ADD_SRC = 0x40000;
	
	public static final EffectComponentFactory FACTORY = new Factory();

	@Structure(StructureEndian.BIG_ENDIAN)
	public static class LabsBlend {
		public static final StructureMetadata<LabsBlend> STRUCTURE_METADATA = StructureMetadata.generate(LabsBlend.class);

		public float color;
    	public float alpha;
    	public float glow;
    	public float param0;
    	public float param1;
		
		public LabsBlend() {};
		public LabsBlend(LabsBlend other) {
			color = other.color;
			alpha = other.alpha;
			glow = other.glow;
			param0 = other.param0;
			param1 = other.param1;
		}
		public void copy(LabsBlend other) {
			color = other.color;
			alpha = other.alpha;
			glow = other.glow;
			param0 = other.param0;
			param1 = other.param1;
		}
	}

    public int flags;
	public float life;
    public short loop;
    @StructureFieldEndian(StructureEndian.LITTLE_ENDIAN) public final ColorRGB color = ColorRGB.white();
    public float alpha = 1.0f;
    @StructureFieldEndian(StructureEndian.LITTLE_ENDIAN) public final ColorRGB glow = ColorRGB.black();
    @StructureFieldEndian(StructureEndian.LITTLE_ENDIAN) public final Vector4 param0 = new Vector4();
    @StructureFieldEndian(StructureEndian.LITTLE_ENDIAN) public final Vector4 param1 = new Vector4();
    public float transition;
    public float size;	
    public final LabsBlend blendIn = new LabsBlend();
    public final LabsBlend blendOut = new LabsBlend();
    public int material;
	public int priority;
   	@StructureLength.Value(32) public final List<ColorRGB> colors = new ArrayList<ColorRGB>();
	@StructureLength.Value(32) public final List<Float> alphas = new ArrayList<Float>();
	@StructureLength.Value(32) public final List<ColorRGB> glows = new ArrayList<ColorRGB>();
	@StructureLength.Value(32) public final List<Vector4> param0s = new ArrayList<Vector4>();
	@StructureLength.Value(32) public final List<Vector4> param1s = new ArrayList<Vector4>();
    @StructureLength.Value(32) public final List<Integer> materials = new ArrayList<Integer>();
	@StructureLength.Value(32) public final List<Float> transitions = new ArrayList<Float>();
	@StructureLength.Value(32) public final List<Float> sizes = new ArrayList<Float>();
	

	public LabsCreatureEffect(EffectDirectory effectDirectory, int version) {
		super(effectDirectory, version);
	}
    
	@Override public void copy(EffectComponent _effect) {
		LabsCreatureEffect effect = (LabsCreatureEffect) _effect;
		
		flags = effect.flags;
		life = effect.life;
		loop = effect.loop;

		color.copy(effect.color);

		alpha = effect.alpha;

		glow.copy(effect.glow);
		param0.set(effect.param0);
		param1.set(effect.param1);

		transition = effect.transition;
		size = effect.size;

		blendIn.copy(effect.blendIn);
		blendOut.copy(effect.blendOut);

		material = effect.material;
		priority = effect.priority;

		colors.addAll(effect.colors);
		alphas.addAll(effect.alphas);
		glows.addAll(effect.glows);
		param0s.addAll(effect.param0s);
		param1s.addAll(effect.param1s);
		materials.addAll(effect.materials);
		transitions.addAll(effect.transitions);
		sizes.addAll(effect.sizes);
	}

	// Darkspore address 004676d0
	protected static class Parser extends EffectBlockParser<LabsCreatureEffect> {
		@Override
		protected LabsCreatureEffect createEffect(EffectDirectory effectDirectory) {
			return new LabsCreatureEffect(effectDirectory, FACTORY.getMaxVersion());
		}

		@Override
		public void addParsers() {
			final ArgScriptArguments args = new ArgScriptArguments();
			
			this.addParser("life", ArgScriptParser.create((parser, line) -> {
				if (line.getArguments(args, 1)) {
					effect.life = stream.parseFloat(args, 0);
					effect.flags |= FLAG;
				}
				if (!line.hasFlag("single")) {
					Number value = null;
					if (line.getOptionArguments(args, "loop", 0, 1)) {
						if (args.size() == 1 && (value = stream.parseFloat(args, 0)) != null)
							effect.loop = value.shortValue();
						else effect.loop = 0;
					}
					else if (line.getOptionArguments(args, "sustain", 0, 1)) {
						effect.flags |= FLAG_SUSTAIN;
						if (args.size() == 1 && (value = stream.parseFloat(args, 0)) != null)
							effect.loop = value.shortValue();
						else effect.loop = 1;
					}
				} else effect.loop = 1;
			}));

			this.addParser("color", ArgScriptParser.create((parser, line) -> {
				if (line.getArguments(args, 1, Integer.MAX_VALUE)) {
					effect.flags |= FLAG;
					effect.flags |= FLAG_COLOR;

					if (args.size() != 1) {
						effect.colors.clear();
						stream.parseColorRGBs(args, effect.colors);
					} else stream.parseColorRGB(args, 0, effect.color);
				}
			}));

			this.addParser("colorOpt", ArgScriptParser.create((parser, line) -> {
				if (line.hasFlag("replaceSrc")) 	effect.flags |= FLAG_COLOR_OPT_REPLACE_SRC;
				else if (line.hasFlag("addSrc")) 	effect.flags |= FLAG_COLOR_OPT_ADD_SRC;

				if (line.hasFlag("replaceDst")) 	effect.flags |= FLAG_COLOR_OPT_REPLACE_DST;
				else if (line.hasFlag("addDst")) 	effect.flags |= FLAG_COLOR_OPT_ADD_DST;

				if (line.getOptionArguments(args, "blendIn", 1, Integer.MAX_VALUE))
					effect.blendIn.color = stream.parseFloat(args, 0);

				if (line.getOptionArguments(args, "blendOut", 1, Integer.MAX_VALUE))
					effect.blendOut.color = stream.parseFloat(args, 0);
			}));

			this.addParser("alpha", ArgScriptParser.create((parser, line) -> {
				if (line.getArguments(args, 1, Integer.MAX_VALUE)) {
					effect.flags |= FLAG;
					effect.flags |= FLAG_ALPHA;

					if (args.size() != 1) {
						effect.alphas.clear();
						stream.parseFloats(args, effect.alphas);
					} else effect.alpha = stream.parseFloat(args, 0);
				}
			}));

			this.addParser("alphaOpt", ArgScriptParser.create((parser, line) -> {
				if (line.hasFlag("replaceSrc")) 	effect.flags |= FLAG_ALPHA_OPT_REPLACE_SRC;
				else if (line.hasFlag("addSrc")) 	effect.flags |= FLAG_ALPHA_OPT_ADD_SRC;

				if (line.hasFlag("replaceDst")) 	effect.flags |= FLAG_ALPHA_OPT_REPLACE_DST;
				else if (line.hasFlag("addDst")) 	effect.flags |= FLAG_ALPHA_OPT_ADD_DST;

				if (line.getOptionArguments(args, "blendIn", 1, Integer.MAX_VALUE))
					effect.blendIn.alpha = stream.parseFloat(args, 0);

				if (line.getOptionArguments(args, "blendOut", 1, Integer.MAX_VALUE))
					effect.blendOut.alpha = stream.parseFloat(args, 0);
			}));

			this.addParser("glow", ArgScriptParser.create((parser, line) -> {
				if (line.getArguments(args, 1, Integer.MAX_VALUE)) {
					effect.flags |= FLAG;
					effect.flags |= FLAG_GLOW;

					if (args.size() != 1) {
						effect.glows.clear();
						stream.parseColorRGBs(args, effect.glows);
					} else stream.parseColorRGB(args, 0, effect.glow);
				}
			}));

			this.addParser("glowOpt", ArgScriptParser.create((parser, line) -> {
				if (line.hasFlag("replaceSrc")) 	effect.flags |= FLAG_GLOW_OPT_REPLACE_SRC;
				else if (line.hasFlag("addSrc")) 	effect.flags |= FLAG_GLOW_OPT_ADD_SRC;

				if (line.hasFlag("replaceDst")) 	effect.flags |= FLAG_GLOW_OPT_REPLACE_DST;
				else if (line.hasFlag("addDst")) 	effect.flags |= FLAG_GLOW_OPT_ADD_DST;

				if (line.getOptionArguments(args, "blendIn", 1, Integer.MAX_VALUE))
					effect.blendIn.glow = stream.parseFloat(args, 0);

				if (line.getOptionArguments(args, "blendOut", 1, Integer.MAX_VALUE))
					effect.blendOut.glow = stream.parseFloat(args, 0);
			}));

			this.addParser("param0", ArgScriptParser.create((parser, line) -> {
				if (line.getArguments(args, 1, Integer.MAX_VALUE)) {
					effect.flags |= FLAG;
					effect.flags |= FLAG_PARAM0;
					
					float[] array = new float[4];
					if (args.size() != 1) {
						effect.param0s.clear();
						for (int i = 0; i < args.size(); i++) {
							stream.parseVector4(args, i, array);
							Vector4 v = new Vector4(array);
							effect.param0s.add(v);
						}
					} else {
						stream.parseVector4(args, 0, array);
						effect.param0.set(array[0], array[1], array[2], array[3]);
					}
				}
			}));

			this.addParser("param0Opt", ArgScriptParser.create((parser, line) -> {
				if (line.hasFlag("replaceSrc")) 	effect.flags |= FLAG_PARAM0_OPT_REPLACE_SRC;
				else if (line.hasFlag("addSrc")) 	effect.flags |= FLAG_PARAM0_OPT_ADD_SRC;

				if (line.getOptionArguments(args, "blendIn", 1, Integer.MAX_VALUE))
					effect.blendIn.param0 = stream.parseFloat(args, 0);

				if (line.getOptionArguments(args, "blendOut", 1, Integer.MAX_VALUE))
					effect.blendOut.param0 = stream.parseFloat(args, 0);
			}));

			this.addParser("param1", ArgScriptParser.create((parser, line) -> {
				if (line.getArguments(args, 1, Integer.MAX_VALUE)) {
					effect.flags |= FLAG;
					effect.flags |= FLAG_PARAM1;
					
					float[] array = new float[4];
					if (args.size() != 1) {
						effect.param1s.clear();
						for (int i = 0; i < args.size(); i++) {
							stream.parseVector4(args, i, array);
							Vector4 v = new Vector4(array);
							effect.param1s.add(v);
						}
					} else {
						stream.parseVector4(args, 0, array);
						effect.param1.set(array[0], array[1], array[2], array[3]);
					}
				}
			}));

			this.addParser("param1Opt", ArgScriptParser.create((parser, line) -> {
				if (line.hasFlag("replaceSrc")) 	effect.flags |= FLAG_PARAM1_OPT_REPLACE_SRC;
				else if (line.hasFlag("addSrc")) 	effect.flags |= FLAG_PARAM1_OPT_ADD_SRC;

				if (line.getOptionArguments(args, "blendIn", 1, Integer.MAX_VALUE))
					effect.blendIn.param1 = stream.parseFloat(args, 0);

				if (line.getOptionArguments(args, "blendOut", 1, Integer.MAX_VALUE))
					effect.blendOut.param1 = stream.parseFloat(args, 0);
			}));


			this.addParser("material", ArgScriptParser.create((parser, line) -> {
				if (line.getArguments(args, 1, Integer.MAX_VALUE)) {
					effect.flags |= FLAG;
					effect.flags |= FLAG_MATERIAL;
					if (args.size() != 1) {
						effect.materials.clear();
						Integer value = null;
						for (int i = 0; i < args.size(); i++) {
							value = stream.parseInt(args, i);
							if (value != null) {
								if (value.intValue() == 0x2ea8fb98) value = 0;
								effect.materials.add(value);
							}
						}
					} else {
						effect.material = stream.parseInt(args, 0);
						if (effect.material == 0x2ea8fb98) effect.material = 0;
					}
				}
			}));

			this.addParser("transition", ArgScriptParser.create((parser, line) -> {
				if (line.getArguments(args, 1, Integer.MAX_VALUE)) {
					effect.flags |= FLAG;
					effect.flags |= FLAG_MATERIAL;
					if (args.size() != 1) {
						effect.transitions.clear();
						stream.parseFloats(args, effect.transitions);
					} else effect.transition = stream.parseFloat(args, 0);
				}
			}));

			this.addParser("size", ArgScriptParser.create((parser, line) -> {
				if (line.getArguments(args, 1, Integer.MAX_VALUE)) {
					effect.flags |= FLAG;
					effect.flags |= FLAG_SIZE;
					if (args.size() != 1) {
						effect.sizes.clear();
						stream.parseFloats(args, effect.sizes);
					} else effect.size = stream.parseFloat(args, 0);
				}
			}));

			this.addParser("priority", ArgScriptParser.create((parser, line) -> {
				if (line.getArguments(args, 1)) {
					effect.priority = stream.parseInt(args, 0);
				}
			}));
		}
	}
	
    
	public static class Factory implements EffectComponentFactory {
		@Override public Class<? extends EffectComponent> getComponentClass() {
			return LabsCreatureEffect.class;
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
			return 2;
		}

		@Override
		public int getMaxVersion() {
			return 2;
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
		public boolean onlySupportsInline() {
			return false;
		}

		@Override
		public EffectComponent create(EffectDirectory effectDirectory, int version) {
			return new LabsCreatureEffect(effectDirectory, version);
		}
	}

	@Override 
	public void addComponentEffect() {}
	
	@Override
	public EffectComponentFactory getFactory() {
		return FACTORY;
	}
	
	@Override
	public void read(StreamReader stream) throws IOException {
		STRUCTURE_METADATA.read(this, stream);
	}

	@Override
	public void write(StreamWriter stream) throws IOException {
		STRUCTURE_METADATA.write(this, stream);
	}
    
	@Override
	public void toArgScript(ArgScriptWriter writer) {
		writer.command(KEYWORD).arguments(name);
		writer.startBlock();

		writer.command("life").floats(life);

		boolean isSingle = loop == 1 && (flags & FLAG_SUSTAIN) == 0;
		writer.flag("single", isSingle);

		if (!isSingle && (flags & FLAG_SUSTAIN) == 0) {
			writer.option("loop").arguments(loop);
		}
		else if (!isSingle && (flags & FLAG_SUSTAIN) == FLAG_SUSTAIN) {
			writer.option("sustain").arguments(loop);
		}

		if ((flags & FLAG_COLOR) == FLAG_COLOR) {
			writer.command("color");
			if (!colors.isEmpty()) writer.colors(colors);
			else writer.color(color);

			writer.command("colorOpt");
			boolean colorSrc = (flags & FLAG_COLOR_OPT_REPLACE_SRC) != 0 && (flags & FLAG_COLOR_OPT_ADD_SRC) == 0;
			writer.flag("replaceSrc", colorSrc == true);
			writer.flag("addSrc", colorSrc == false);

			boolean colorDst = (flags & FLAG_COLOR_OPT_REPLACE_DST) != 0 && (flags & FLAG_COLOR_OPT_ADD_DST) == 0;
			writer.flag("replaceDst", colorDst == true);
			writer.flag("addDst", colorDst == false);

			if (blendIn.color != 0) writer.option("blendIn").floats(blendIn.color);
			if (blendOut.color != 0) writer.option("blendOut").floats(blendOut.color);
		}

		if ((flags & FLAG_ALPHA) == FLAG_ALPHA) {
			writer.command("alpha");
			if (!alphas.isEmpty()) writer.floats(alphas);
			else writer.floats(alpha);

			writer.command("alphaOpt");
			boolean alphaSrc = (flags & FLAG_ALPHA_OPT_REPLACE_SRC) != 0 && (flags & FLAG_ALPHA_OPT_ADD_SRC) == 0;
			writer.flag("replaceSrc", alphaSrc == true);
			writer.flag("addSrc", alphaSrc == false);

			boolean alphaDst = (flags & FLAG_ALPHA_OPT_REPLACE_DST) != 0 && (flags & FLAG_ALPHA_OPT_ADD_DST) == 0;
			writer.flag("replaceDst", alphaDst == true);
			writer.flag("addDst", alphaDst == false);
			if (blendIn.alpha != 0) writer.option("blendIn").floats(blendIn.alpha);
			if (blendOut.alpha != 0) writer.option("blendOut").floats(blendOut.alpha);
		}

		if ((flags & FLAG_GLOW) == FLAG_GLOW) {
			writer.command("glow");
			if (!glows.isEmpty()) writer.colors(glows);
			else writer.color(glow);

			writer.command("glowOpt");
			writer.flag("replaceSrc", (flags & FLAG_GLOW_OPT_REPLACE_SRC) != 0);
			writer.flag("addSrc", (flags & FLAG_GLOW_OPT_ADD_SRC) != 0);

			writer.flag("replaceDst", (flags & FLAG_GLOW_OPT_REPLACE_DST) != 0);
			writer.flag("addDst", (flags & FLAG_GLOW_OPT_ADD_DST) != 0);

			if (blendIn.glow != 0) writer.option("blendIn").floats(blendIn.glow);
			if (blendOut.glow != 0) writer.option("blendOut").floats(blendOut.glow);
		}

		if ((flags & FLAG_PARAM0) == FLAG_PARAM0) {
			writer.command("param0");
			if (!param0s.isEmpty()) writer.vector4s(param0s);
			else writer.vector4(param0);

			writer.command("param0Opt");
			writer.flag("replaceSrc", (flags & FLAG_PARAM0_OPT_REPLACE_SRC) != 0);
			writer.flag("addSrc", (flags & FLAG_PARAM0_OPT_ADD_SRC) != 0);

			if (blendIn.param0 != 0) writer.option("blendIn").floats(blendIn.param0);
			if (blendOut.param0 != 0) writer.option("blendOut").floats(blendOut.param0);
		}

		if ((flags & FLAG_PARAM1) == FLAG_PARAM1) {
			writer.command("param1");
			if (!param1s.isEmpty()) writer.vector4s(param1s);
			else writer.vector4(param1);
			
			writer.command("param1Opt");
			writer.flag("replaceSrc", (flags & FLAG_PARAM1_OPT_REPLACE_SRC) != 0);
			writer.flag("addSrc", (flags & FLAG_PARAM1_OPT_ADD_SRC) != 0);

			if (blendIn.param1 != 0) writer.option("blendIn").floats(blendIn.param1);
			if (blendOut.param1 != 0) writer.option("blendOut").floats(blendOut.param1);

			if ((flags & FLAG_MATERIAL) == FLAG_MATERIAL) {
				writer.command("material");
				if (!materials.isEmpty()) writer.arguments(materials);
				else writer.arguments(HashManager.get().getFileName(material));
			}
		}

		if ((flags & FLAG_TRANSITION) == FLAG_TRANSITION) {
			writer.command("transition");
			if (!transitions.isEmpty()) writer.floats(transitions);
			else writer.floats(transition);
		}

		if ((flags & FLAG_SIZE) == FLAG_SIZE) {
			writer.command("size");
			if (!sizes.isEmpty()) writer.floats(sizes);
			else writer.floats(size);
		}

		if (priority != 0) writer.command("priority").ints(priority);
		
		writer.endBlock().commandEND();
    }
}
