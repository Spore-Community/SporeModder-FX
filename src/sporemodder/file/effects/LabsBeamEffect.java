package sporemodder.file.effects;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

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
import sporemodder.util.Vector3;

@Structure(StructureEndian.BIG_ENDIAN)
public class LabsBeamEffect extends EffectComponent {
    /**
	* The structure metadata used for reading/writing this class.
	*/
	public static final StructureMetadata<LabsBeamEffect> STRUCTURE_METADATA = StructureMetadata.generate(LabsBeamEffect.class);
	
	public static final String KEYWORD = "labsBeam";
	public static final int TYPE_CODE = 0x0030;
	
	public static final EffectComponentFactory FACTORY = new Factory();

	public static final int FLAG_SUSTAIN = 1;
	private static final float TWO_PI = 6.2831855f;	// Math.PI * 2;

    public int flags;
    public int segments;
    @StructureLength.Value(32) public final List<Float> field_10 = new ArrayList<Float>(Arrays.asList(1.0f));
	public float segmentsTime = 1.0f;
    public short segmentsCycles;
    @StructureLength.Value(32) public final List<Float> size = new ArrayList<Float>(Arrays.asList(1.0f));
	@StructureLength.Value(32) public final List<ColorRGB> color = new ArrayList<ColorRGB>(Arrays.asList(ColorRGB.white()));
	@StructureLength.Value(32) public final List<Float> alpha = new ArrayList<Float>(Arrays.asList(1.0f));
	public float scroll;
    public float repeat = 1.0f;
    public final float[] fade = new float[2];
    @StructureFieldEndian(StructureEndian.LITTLE_ENDIAN) public final Vector3[] endPoints = { new Vector3(), new Vector3(10.0f, 0, 0) };
    public final float[] slope = { 0.125f * TWO_PI, 0.125f * TWO_PI };
    public final float[] strength = { 2.0f, 2.0f };
    public float rotate;
    public float rate;
    public float field_98 = TWO_PI;
    public float rotate2;
    public float rate2;
    public float field_A4 = TWO_PI;
    public final float[] random = { 0, TWO_PI, -1.0f };
    public float offset;
    public float offsetRate;
    public final TextureSlot texture = new TextureSlot();
    public byte overrideSet;

	public LabsBeamEffect(EffectDirectory effectDirectory, int version) {
		super(effectDirectory, version);
	}
    
	@Override public void copy(EffectComponent _effect) {
		LabsBeamEffect effect = (LabsBeamEffect) _effect;
		
		flags = effect.flags;
		segments = effect.segments;
		field_10.addAll(effect.field_10);

        segmentsTime = effect.segmentsTime;
        segmentsCycles = effect.segmentsCycles;

		size.addAll(effect.size);
		color.addAll(effect.color);
		alpha.addAll(effect.alpha);

        scroll = effect.scroll;
        repeat = effect.repeat;

        fade[0] = effect.fade[0];
        fade[1] = effect.fade[1];

        endPoints[0].copy(effect.endPoints[0]);
        endPoints[1].copy(effect.endPoints[1]);

        slope[0] = effect.slope[0];
        slope[1] = effect.slope[1];

        strength[0] = effect.strength[0];
        strength[1] = effect.strength[1];

        rotate = effect.rotate;
        rate = effect.rate;
        field_98 = effect.field_98;

        rotate2 = effect.rotate2;
        rate2 = effect.rate2;
        field_98 = effect.field_A4;

        random[0] = effect.random[0];
        random[1] = effect.random[1];
        random[2] = effect.random[2];

        offset = effect.offset;
        offsetRate = effect.offsetRate;
		
		texture.copy(effect.texture);

        overrideSet = effect.overrideSet;
	}

	// Darkspore address 0084d600
	protected static class Parser extends EffectBlockParser<LabsBeamEffect> {
		@Override
		protected LabsBeamEffect createEffect(EffectDirectory effectDirectory) {
			return new LabsBeamEffect(effectDirectory, FACTORY.getMaxVersion());
		}

		@Override
		public void addParsers() {
			final ArgScriptArguments args = new ArgScriptArguments();
			
			this.addParser(ArgScriptParser.create((parser, line) -> {
				if (line.getArguments(args, 1, Integer.MAX_VALUE)) {
					effect.color.clear();
					stream.parseColorRGBs(args, effect.color);
				}
			}), "color", "colour");
			this.addParser(ArgScriptParser.create((parser, line) -> {
				if (line.getArguments(args, 1, Integer.MAX_VALUE)) {
					effect.color.clear();
					stream.parseColorRGB255s(args, effect.color);
				}
			}), "color255", "colour255");
			
			this.addParser(ArgScriptParser.create((parser, line) -> {
				if (line.getArguments(args, 1, Integer.MAX_VALUE)) {
					effect.alpha.clear();
					stream.parseFloats(args, effect.alpha);
				}
			}), "alpha");
			this.addParser(ArgScriptParser.create((parser, line) -> {
				if (line.getArguments(args, 1, Integer.MAX_VALUE)) {
					effect.alpha.clear();
					stream.parseFloat255s(args, effect.alpha);
				}
			}), "alpha255");
			
			this.addParser(ArgScriptParser.create((parser, line) -> {
				if (line.getArguments(args, 1, Integer.MAX_VALUE)) {
					effect.size.clear();
					stream.parseFloats(args, effect.size);
				}
			}), "size");
			
			this.addParser(ArgScriptParser.create((parser, line) -> {
				if (line.getArguments(args, 1)) {
					effect.segments = stream.parseInt(args, 0);
				}
				Number value = null;
				if (line.getOptionArguments(args, "loop", 1, 2)) {
					if ((value = stream.parseFloat(args, 0)) != null)
						effect.segmentsTime = value.floatValue();

					if (args.size() == 2 && (value = stream.parseInt(args, 1)) != null) {
						effect.segmentsCycles = value.shortValue();
					}
					else effect.segmentsCycles = 0;
				}
				else if (line.getOptionArguments(args, "sustain", 0, 2)) {
					effect.flags |= FLAG_SUSTAIN;
					if ((value = stream.parseFloat(args, 0)) != null)
						effect.segmentsTime = value.floatValue();

					if (args.size() == 2 && (value = stream.parseInt(args, 1)) != null) {
						effect.segmentsCycles = value.shortValue();
					}
					else effect.segmentsCycles = 1;
				}
				else if (line.getOptionArguments(args, "single", 0, 1)) {
					if ((value = stream.parseFloat(args, 0)) != null)
						effect.segmentsTime = value.floatValue();
					
					effect.segmentsCycles = 1;
				}
				else {
					effect.segmentsCycles = 1;
					effect.segmentsTime = 0.01f;
				}
			}), "segments");

			this.addParser(ArgScriptParser.create((parser, line) -> {
				if (line.getArguments(args, 1, 2)) {
					effect.slope[0] = stream.parseFloat(args, 0);
					effect.slope[0] *= TWO_PI;

					if (args.size() == 2) {
						effect.slope[1] = stream.parseFloat(args, 1);
						effect.slope[1] *= TWO_PI;
					}
					else effect.slope[1] = effect.slope[0];
				}
				if (line.getOptionArguments(args, "strength", 1, 2)) {
					effect.strength[0] = stream.parseFloat(args, 0);
					effect.strength[0] *= 2;
					
					if (args.size() == 2) {
						effect.strength[1] = stream.parseFloat(args, 1);
						effect.strength[1] *= 2;
					}
					else effect.strength[1] = effect.strength[0];
				}
			}), "slope");

			this.addParser(ArgScriptParser.create((parser, line) -> {
				if (line.getArguments(args, 0, 2)) {
					effect.rotate = stream.parseFloat(args, 0);
					effect.rotate *= TWO_PI;

					if (args.size() == 2) {
						effect.rotate2 = stream.parseFloat(args, 1);
						effect.rotate2 *= TWO_PI;
					}
					else effect.rotate2 = effect.rotate;
				}
				if (line.getOptionArguments(args, "rate", 1, 2)) {
					effect.rate = stream.parseFloat(args, 0);
					effect.rate *= TWO_PI;
					
					if (args.size() == 2) {
						effect.rate2 = stream.parseFloat(args, 1);
						effect.rate2 *= TWO_PI;
					}
					else effect.rate2 = effect.rate;
				}
				if (line.getOptionArguments(args, "random", 1, 3)) {
					effect.random[0] = stream.parseFloat(args, 0);
					
					if (args.size() > 1) {
						effect.random[1] = stream.parseFloat(args, 1);
						effect.random[1] *= TWO_PI;
					}
					if (args.size() > 2) {
						effect.random[2] = stream.parseFloat(args, 2);
						effect.random[2] *= TWO_PI;
					}
				}
			}), "rotate");

			this.addParser(ArgScriptParser.create((parser, line) -> {
				if (line.getArguments(args, 1))
					effect.offset = stream.parseFloat(args, 0);
				
				if (line.getOptionArguments(args, "rate", 1)) {
					effect.offsetRate = stream.parseFloat(args, 0);
				} else effect.offsetRate = 10.0f;
			}), "offset");

			this.addParser(ArgScriptParser.create((parser, line) -> {
				if (line.getArguments(args, 2)) {
					float[] array = new float[3];
					stream.parseVector3(args, 0, array);
					effect.endPoints[0].setX(array[0]);
					effect.endPoints[0].setY(array[1]);
					effect.endPoints[0].setZ(array[2]);

					stream.parseVector3(args, 0, array);
					effect.endPoints[1].setX(array[0]);
					effect.endPoints[1].setY(array[1]);
					effect.endPoints[1].setZ(array[2]);
				}
			}), "endPoints");

			this.addParser(ArgScriptParser.create((parser, line) -> {
				if (line.getArguments(args, 1, 2)) {
					float num = stream.parseFloat(args, 0);
					if (num == 0) effect.fade[0] = 0;
					else effect.fade[0] = 1.0f / num;

					if (args.size() == 2) {
						num = stream.parseFloat(args, 1);
						if (num != 0) effect.fade[1] = 1.0f / num;
					} else effect.fade[1] = 0;
				}
			}), "fade");

			this.addParser("material", ArgScriptParser.create((parser, line) -> {
				effect.texture.parse(stream, line, EffectDirectory.HYPERLINK_MATERIAL);
				effect.texture.drawMode = TextureSlot.DRAWMODE_NONE;
			}));

			this.addParser("texture", ArgScriptParser.create((parser, line) -> {
				effect.texture.parse(stream, line, EffectDirectory.HYPERLINK_TEXTURE);

				if (line.getOptionArguments(args, "overrideSet", 1)) {
					Number value;
					if ((value = stream.parseInt(args, 0)) != null) {
						effect.overrideSet = value.byteValue();
					}
				} else effect.overrideSet = 0;

				if (line.getOptionArguments(args, "scroll", 1))
					effect.scroll = stream.parseFloat(args, 0);

				if (line.getOptionArguments(args, "repeat", 1))
					effect.repeat = stream.parseFloat(args, 0);
			}));

		}
		
	}
	
    
	public static class Factory implements EffectComponentFactory {
		@Override public Class<? extends EffectComponent> getComponentClass() {
			return LabsBeamEffect.class;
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
			return new LabsBeamEffect(effectDirectory, version);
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

		if (!color.isEmpty()) writer.command("color").colors(color);

		if (!alpha.isEmpty()) writer.command("alpha").floats(alpha);

		if (!size.isEmpty()) writer.command("size").floats(size);

		if (segments != 0) {
			writer.command("segments").ints(segments);
			if ((flags & FLAG_SUSTAIN) == FLAG_SUSTAIN) {
				writer.option("sustain").floats(segmentsTime);
				if (segmentsCycles != 1) writer.ints(segmentsCycles);
			}
			else if (segmentsTime != 0.01f && segmentsCycles == 1) {
				writer.option("single").floats(segmentsTime);
			}
			else {
				writer.option("loop").floats(segmentsTime);
				if (segmentsCycles != 0) writer.ints(segmentsCycles);
			}
		}

		if (slope[0] != (0.125f * TWO_PI) || slope[1] != slope[0]) {
			writer.command("slope").floats(slope);

			if (strength[0] != 2.0f || strength[1] != strength[0]) {
				writer.option("strength").floats(strength);
			}
		}

		if (rotate != 0 || rotate2 != rotate) {
			writer.command("rotate").floats(rotate, rotate2);

			if (rate != 0 || rate2 != rate)
				writer.option("rate").floats(rate, rate2);

			if (random[0] != 0 || random[1] != TWO_PI || random[2] != -1.0f)
				writer.option("random").floats(random);
		}

		if (offset != 0) {
			writer.command("offset").floats(offset);
			if (offsetRate != 10.0f) writer.option("rate").floats(offsetRate);
		}

		if ((endPoints[0].getX() != 0 || endPoints[0].getY() != 0 || endPoints[0].getZ() != 0) ||
			(endPoints[1].getX() != 10.0f || endPoints[1].getY() != 0 || endPoints[1].getZ() != 0)) {
			writer.command("endPoints").vector3(endPoints[0]).vector3(endPoints[1]);
		}

		if (fade[0] != 0 || fade[1] != 0) {
			writer.command("fade").floats(fade);
		}

		texture.toArgScript(texture.drawMode == TextureSlot.DRAWMODE_NONE ? "material" : "texture", writer);
		if (texture.drawMode != TextureSlot.DRAWMODE_NONE) {
			if (overrideSet != 0) writer.option("overrideSet").arguments(overrideSet);

			if (scroll != 0) 	writer.option("scroll").floats(scroll);

			if (repeat != 1.0f) writer.option("repeat").floats(repeat);
		}

		writer.endBlock().commandEND();
    }
}
