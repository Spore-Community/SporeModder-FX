package sporemodder.file.gait;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import sporemodder.file.argscript.ArgScriptArguments;
import sporemodder.file.argscript.ArgScriptParser;
import sporemodder.file.argscript.ArgScriptStream;
import sporemodder.file.argscript.ArgScriptWriter;
import sporemodder.file.filestructures.StreamReader;
import sporemodder.file.filestructures.StreamWriter;

public class GaitFile {
	private static final int VERSION = 11;
	private static final int VERSION_DARKSPORE = 12;
	private static final int MAGIC = 0x54494147;  //'GAIT' in little endian
	
	public int version = VERSION;
	public final List<GaitStepLengthKey> stepLengthKeys = new ArrayList<>();
	public final List<GaitGroupKey> gaitGroupKeys = new ArrayList<>();
	public final List<GaitRootMovementKey> rootMovementKeys = new ArrayList<>();
	
	public void read(StreamReader in) throws IOException {
		//minharmo -> field_4
		if (in.readLEInt() != MAGIC)
			throw new IOException("GAIT Error: unexpected MAGIC, file pointer " + in.getFilePointer());
		
		if (in.readLEInt() != in.length())
			throw new IOException("GAIT Error: unexpected file size, file pointer " + in.getFilePointer());
		
		version = in.readLEInt();
		if (version != VERSION && version != VERSION_DARKSPORE)
			throw new IOException("GAIT Error: unexpected version, file pointer " + in.getFilePointer());
		
		if (in.readLEInt() != 1)
			throw new IOException("GAIT Error: unexpected 1 value, file pointer " + in.getFilePointer());
		
		int stepLengthKeysCount = in.readLEInt();
		int gaitGroupKeysCount = in.readLEInt();
		int rootMovementKeysCount = version == VERSION_DARKSPORE ? in.readLEInt() : 0;
		
		for (int i = 0; i < stepLengthKeysCount; i++) {
			GaitStepLengthKey stepLengthKey = new GaitStepLengthKey();
			stepLengthKey.read(in);
			stepLengthKeys.add(stepLengthKey);
		}
		
		for (int i = 0; i < gaitGroupKeysCount; i++) {
			GaitGroupKey gaitGroupKey = new GaitGroupKey();
			gaitGroupKey.read(in);
			gaitGroupKeys.add(gaitGroupKey);
		}

		for (int i = 0; i < rootMovementKeysCount; i++) {
			GaitRootMovementKey rootMovementKey = new GaitRootMovementKey();
			rootMovementKey.read(in);
			rootMovementKeys.add(rootMovementKey);
		}
		
	}
	
	public void write(StreamWriter out) throws IOException {
		out.writeLEInt(MAGIC);
		out.writeLEInt(0);  // file size
		out.writeLEInt(version);
		out.writeLEInt(1);  // ?
		
		out.writeLEInt(stepLengthKeys.size());
		out.writeLEInt(gaitGroupKeys.size());

		if (version == VERSION_DARKSPORE) {
			out.writeLEInt(rootMovementKeys.size());
		}
		
		for (GaitStepLengthKey f : stepLengthKeys) {
			f.write(out);
		}
		
		for (GaitGroupKey f : gaitGroupKeys) {
			f.write(out);
		}

		if (version == VERSION_DARKSPORE) {
			for (GaitRootMovementKey f : rootMovementKeys) {
				f.write(out);
			}
		}
		
		out.seek(4);
		out.writeLEUInt(out.length());
	}
	
	public void toArgScript(ArgScriptWriter writer) {
		writer.command("version").ints(version);
		writer.blankLine();
		
		for (GaitStepLengthKey f : stepLengthKeys) {
			f.toArgScript(writer);
			writer.blankLine();
		}
		
		for (GaitGroupKey f : gaitGroupKeys) {
			f.toArgScript(writer);
			writer.blankLine();
		}

		if (version == VERSION_DARKSPORE) {
			for (GaitRootMovementKey f : rootMovementKeys) {
				f.toArgScript(writer);
			}
		}
	}
	
	public void clear() {
		stepLengthKeys.clear();
		gaitGroupKeys.clear();
		rootMovementKeys.clear();
	}
	
	public ArgScriptWriter toArgScript() {
		ArgScriptWriter writer = new ArgScriptWriter();
		toArgScript(writer);
		return writer;
	}
	
	public ArgScriptStream<GaitFile> generateStream() {
		ArgScriptStream<GaitFile> stream = new ArgScriptStream<>();
		stream.setData(this);
		stream.addDefaultParsers();
		
		stream.addParser("version", ArgScriptParser.create((parser, line) -> {
			Number value = null;
			final ArgScriptArguments args = new ArgScriptArguments();
			if (line.getArguments(args, 1) && (value = stream.parseInt(args, 0)) != null) {
				version = value.intValue();
				if (version != VERSION && version != VERSION_DARKSPORE) {
					stream.addWarning(line.createErrorForArgument("Only versions 11 and 12 are supported", 1));
				}
			}
		}));
		
		stream.addParser("rootMovementKey", GaitRootMovementKey.createArgScriptBlock(rootMovementKeys));
		stream.addParser("stepLengthKey", GaitStepLengthKey.createArgScriptBlock(stepLengthKeys));
		stream.addParser("gaitGroupKey", GaitGroupKey.createArgScriptBlock(gaitGroupKeys));
		
		return stream;
	}
}
