package sporemodder.file.gait;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import sporemodder.file.argscript.ArgScriptArguments;
import sporemodder.file.argscript.ArgScriptBlock;
import sporemodder.file.argscript.ArgScriptLine;
import sporemodder.file.argscript.ArgScriptParser;
import sporemodder.file.argscript.ArgScriptStream;
import sporemodder.file.argscript.ArgScriptWriter;
import sporemodder.file.argscript.ParserUtils;
import sporemodder.file.filestructures.StreamReader;
import sporemodder.file.filestructures.StreamWriter;
import sporemodder.file.gait.GaitPathData.GaitPathPosKey;
import sporemodder.file.gait.GaitPathData.GaitPathRotKey;
import sporemodder.file.gait.GaitPathData.GaitSplineParams;
import sporemodder.util.Vector3;
import sporemodder.util.Vector4;

public class GaitRootMovementKey {
    public float speedi;
	public final List<GaitPathPosKey> posKeys = new ArrayList<>();
	public final List<GaitPathRotKey> rotKeys = new ArrayList<>();
    
	
	public void read(StreamReader in) throws IOException {
		speedi = in.readLEFloat();
		int numPosKeys = in.readLEInt();
		int numRotKeys = in.readLEInt();
		in.readLEInt(); // vftable?
		
		for (int i = 0; i < numPosKeys; i++) {
			GaitPathPosKey key = new GaitPathPosKey();
			key.read(in);
			posKeys.add(key);
		}
		
		for (int i = 0; i < numRotKeys; i++) {
			GaitPathRotKey key = new GaitPathRotKey();
			key.read(in);
			rotKeys.add(key);
		}
	}
	
	public void write(StreamWriter out) throws IOException {
		out.writeLEFloat(speedi);
		out.writeLEInt(posKeys.size());
		out.writeLEInt(rotKeys.size());
		out.writeLEInt(0xCDCDCDCD);
        
		for (GaitPathPosKey key : posKeys) key.write(out);
		for (GaitPathRotKey key : rotKeys) key.write(out);
	}
	
	public void toArgScript(ArgScriptWriter writer) {
		writer.command("rootMovementKey").startBlock();
		writer.command("speedi").floats(speedi);

        for (GaitPathPosKey key : posKeys) {
            writer.blankLine();
            writer.command("tick").ints(key.tick);
            writer.command("pos").vector3(key.pos);
            GaitPathData.splineParamsToArgScript(writer, key.spl);
        }
        
        for (GaitPathRotKey key : rotKeys) {
            writer.blankLine();
            writer.command("tick").ints(key.tick);
            writer.command("rot").vector4(key.rot);
            GaitPathData.splineParamsToArgScript(writer, key.spl);
        }

		writer.endBlock().commandEND();
	}
	
	public static ArgScriptBlock<GaitFile> createArgScriptBlock(List<GaitRootMovementKey> dstList) {
		return new ArgScriptBlock<GaitFile>() {
			GaitRootMovementKey grmk;
			int lastTick;
			String lastCommandType;  // pos, rot
			
			@Override
			public void parse(ArgScriptLine line) {
				grmk = new GaitRootMovementKey();
				dstList.add(grmk);
				lastTick = -1;
				lastCommandType = null;
				
				stream.startBlock(this);
			}
			
			@Override
			public void setData(ArgScriptStream<GaitFile> stream, GaitFile data) {
				super.setData(stream, data);
				
				ParserUtils.createFloatParser("speedi", stream, value -> { grmk.speedi = value; });
                
                final ArgScriptArguments args = new ArgScriptArguments();
				stream.addParser("tick", ArgScriptParser.create((parser, line) -> {
					Number n;
					if (line.getArguments(args, 1) && (n = stream.parseUInt(args, 0)) != null) {
						lastTick = n.intValue();
						lastCommandType = null;
					}
				}));
				
				stream.addParser("pos", ArgScriptParser.create((parser, line) -> {
					if (lastTick == -1) {
						line.createError("Tick has not been set yet");
					}
					GaitPathPosKey key = new GaitPathPosKey();
					key.tick = lastTick;
					for (int i = 0; i < key.spl.length; i++) key.spl[i] = new GaitSplineParams(); 
					lastTick = -1;
					lastCommandType = "pos";
					
					float[] values = new float[3];
					if (line.getArguments(args, 1) && stream.parseVector3(args, 0, values)) {
						key.pos.set(new Vector3(values));
						grmk.posKeys.add(key);
					}
				}));
				
				stream.addParser("rot", ArgScriptParser.create((parser, line) -> {
					if (lastTick == -1) {
						line.createError("Tick has not been set yet");
					}
					GaitPathRotKey key = new GaitPathRotKey();
					key.tick = lastTick;
					for (int i = 0; i < key.spl.length; i++) key.spl[i] = new GaitSplineParams(); 
					lastTick = -1;
					lastCommandType = "rot";
					
					float[] values = new float[4];
					if (line.getArguments(args, 1) && stream.parseVector4(args, 0, values)) {
						key.rot.set(new Vector4(values));
						grmk.rotKeys.add(key);
					}
				}));
				
				stream.addParser("spl", ArgScriptParser.create((parser, line) -> {
					if (lastCommandType == null) {
						line.createError("Need to specify 'pos', 'rot' or 'bnd' before");
						return;
					}
					GaitSplineParams[] params = null;
					if (lastCommandType.equals("pos")) {
						params = grmk.posKeys.get(grmk.posKeys.size() - 1).spl;
					}
					else if (lastCommandType.equals("rot")) {
						params = grmk.rotKeys.get(grmk.rotKeys.size() - 1).spl;
					}
					
					Number n1, n2;
					if (line.getArguments(args, 2 * params.length)) {
						for (int i = 0; i < params.length; i++) {
							if ((n1 = stream.parseFloat(args, i*2)) != null && 
									(n2 = stream.parseFloat(args, i*2 + 1)) != null) {
								params[i].spl[0] = n1.floatValue();
								params[i].spl[1] = n2.floatValue();
							}
						}
					}
				}));
				
				stream.addParser("tanFl", ArgScriptParser.create((parser, line) -> {
					if (lastCommandType == null) {
						line.createError("Need to specify 'pos', 'rot' or 'bnd' before");
						return;
					}
					GaitSplineParams[] params = null;
					if (lastCommandType.equals("pos")) {
						params = grmk.posKeys.get(grmk.posKeys.size() - 1).spl;
					}
					else if (lastCommandType.equals("rot")) {
						params = grmk.rotKeys.get(grmk.rotKeys.size() - 1).spl;
					}
					
					Number n1, n2;
					if (line.getArguments(args, 2 * params.length)) {
						for (int i = 0; i < params.length; i++) {
							if ((n1 = stream.parseInt(args, i*2, -128, 127)) != null && 
									(n2 = stream.parseInt(args, i*2, -128, 127)) != null) {
								params[i].tanFl[0] = n1.intValue();
								params[i].tanFl[1] = n2.intValue();
							}
						}
					}
				}));
				
				stream.addParser("herFl", ArgScriptParser.create((parser, line) -> {
					if (lastCommandType == null) {
						line.createError("Need to specify 'pos', 'rot' or 'bnd' before");
						return;
					}
					GaitSplineParams[] params = null;
					if (lastCommandType.equals("pos")) {
						params = grmk.posKeys.get(grmk.posKeys.size() - 1).spl;
					}
					else if (lastCommandType.equals("rot")) {
						params = grmk.rotKeys.get(grmk.rotKeys.size() - 1).spl;
					}
					
					Number n1;
					if (line.getArguments(args, params.length)) {
						for (int i = 0; i < params.length; i++) {
							if ((n1 = stream.parseInt(args, i, -32768, 32767)) != null) {
								params[i].herFl = n1.intValue();
							}
						}
					}
				}));
			}
		};
	}
}
