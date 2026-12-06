package sporemodder.file.effects;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import sporemodder.HashManager;
import sporemodder.file.ResourceKey;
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

@Structure(StructureEndian.BIG_ENDIAN)
public class LabsModelEffect extends EffectComponent {
    /**
	* The structure metadata used for reading/writing this class.
	*/
	public static final StructureMetadata<LabsModelEffect> STRUCTURE_METADATA = StructureMetadata.generate(LabsModelEffect.class);
	
	public static final String KEYWORD = "labsModel";
	public static final int TYPE_CODE = 0x0031;
	
	public static final EffectComponentFactory FACTORY = new Factory();

	public static final int FLAGS_MESSAGE = 4;  // 1 << 2
	public static final int FLAGS_PERSIST = 8;  // 1 << 3
	public static final int FLAGS_FIXED_SIZE = 0x10;  // 1 << 4
	public static final int FLAGS_NO_ATTACHMENTS = 0x20;  // 1 << 5

    public int flags;
    public float size = 1.0f;
    @StructureFieldEndian(StructureEndian.LITTLE_ENDIAN) public final ColorRGB color = ColorRGB.white();
	public float alpha = 1.0f;
	public int instanceID;
	public int groupID;
	@StructureLength.Value(32) public final List<GameModelAnimation> animations = new ArrayList<GameModelAnimation>();
    public byte overrideSet;
	public int messageID;

	public LabsModelEffect(EffectDirectory effectDirectory, int version) {
		super(effectDirectory, version);
	}
    
	@Override public void copy(EffectComponent _effect) {
		LabsModelEffect effect = (LabsModelEffect) _effect;
		
		flags = effect.flags;
        size = effect.size;

        color.copy(effect.color);

        alpha = effect.alpha;
        instanceID = effect.instanceID;
        groupID = effect.groupID;

        animations.addAll(effect.animations);
        
        overrideSet = effect.overrideSet;

        messageID = effect.messageID;
	}

	// Darkspore address 0047a390
	protected static class Parser extends EffectBlockParser<LabsModelEffect> {
		@Override
		protected LabsModelEffect createEffect(EffectDirectory effectDirectory) {
			return new LabsModelEffect(effectDirectory, FACTORY.getMaxVersion());
		}

		@Override
		public void addParsers() {
			final ArgScriptArguments args = new ArgScriptArguments();

			this.addParser("name", ArgScriptParser.create((parser, line) -> {
				if (line.getArguments(args, 1)) {
					ResourceKey key = new ResourceKey();
					String[] keys = new String[3];
					if (key.parse(args, 0, keys)) {
						effect.instanceID = key.getInstanceID();
						effect.groupID = key.getGroupID();
						
						line.addHyperlinkForArgument(EffectDirectory.HYPERLINK_FILE, keys, 0);
					}
				}
				
				if (line.getOptionArguments(args, "message", 1)) {
					ResourceKey key = new ResourceKey();
					if (key.parse(args, 0)) {
						effect.messageID = key.getInstanceID();
						effect.flags |= FLAGS_MESSAGE;
					}
				}
				
				Number value = null;
				if (line.getOptionArguments(args, "overrideSet", 1) && (value = stream.parseUInt(args, 0)) != null) {
					effect.overrideSet = value.byteValue();
				}
				
				if (line.hasFlag("noAttachments")) {
					effect.flags |= FLAGS_NO_ATTACHMENTS;
				}
			}));
			
			this.addParser("size", ArgScriptParser.create((parser, line) -> {
				Number value = null;
				if (line.getArguments(args, 1) &&
						(value = stream.parseFloat(args, 0)) != null) {
					effect.size = value.floatValue();
				}
				
				if (line.hasFlag("fixed")) {
					effect.flags |= FLAGS_FIXED_SIZE;
				}
			}));

			this.addParser("color", ArgScriptParser.create((parser, line) -> {
				if (line.getArguments(args, 1)) {
					stream.parseColorRGB(args, 0, effect.color);
				}
			}));
			this.addParser("alpha", ArgScriptParser.create((parser, line) -> {
				Number value = null;
				if (line.getArguments(args, 1) &&
						(value = stream.parseFloat(args, 0)) != null) {
					effect.alpha = value.floatValue();
				}
			}));
			
			this.addParser("animate", ArgScriptParser.create((parser, line) -> {
				GameModelAnimation anim = new GameModelAnimation();
				anim.parse(stream, line);
				effect.animations.add(anim);
			}));

			
			this.addParser("persist", ArgScriptParser.create((parser, line) -> {
				Boolean value = null;
				if (line.getArguments(args, 1) &&
						(value = stream.parseBoolean(args, 0)) != null) {
					
					if (value == true) effect.flags |= FLAGS_PERSIST;
					else effect.flags &= ~FLAGS_PERSIST;
				}
			}));
		}
	}
	
    
	public static class Factory implements EffectComponentFactory {
		@Override public Class<? extends EffectComponent> getComponentClass() {
			return LabsModelEffect.class;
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
			return 1;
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
			return new LabsModelEffect(effectDirectory, version);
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
		
		writer.command("name").arguments(new ResourceID(groupID, instanceID));
		if ((flags & FLAGS_MESSAGE) != 0) writer.option("message").arguments(HashManager.get().getFileName(messageID));
		
		if (overrideSet != 0) writer.option("overrideSet").ints(overrideSet);
		
		writer.flag("noAttachments", (flags & FLAGS_NO_ATTACHMENTS) == FLAGS_NO_ATTACHMENTS);
		
		boolean isFixed = (flags & FLAGS_FIXED_SIZE) != 0;
		if (size != 1.0f || isFixed) {
			writer.command("size").floats(size);
			writer.flag("fixed", isFixed);
		}
		
		if (!color.isWhite()) writer.command("color").color(color);
		
		if (alpha != 1.0f) writer.command("alpha").floats(alpha);
		
		if ((flags & FLAGS_PERSIST) == FLAGS_PERSIST) writer.command("persist").arguments("true");
		
		if (!animations.isEmpty()) {
			writer.blankLine();
			for (GameModelAnimation anim : animations) {
				anim.toArgScript(writer);
			}
		}
		writer.endBlock().commandEND();
    }
}
