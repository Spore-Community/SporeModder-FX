package sporemodder.file.gait;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import sporemodder.file.argscript.ArgScriptBlock;
import sporemodder.file.argscript.ArgScriptLine;
import sporemodder.file.argscript.ArgScriptStream;
import sporemodder.file.argscript.ArgScriptWriter;
import sporemodder.file.argscript.ParserUtils;
import sporemodder.file.filestructures.StreamReader;
import sporemodder.file.filestructures.StreamWriter;

public class GaitRootMovementKey {
    public float speedi;
	public final List<GaitPathData> pathData = new ArrayList<GaitPathData>();
    
	public void read(StreamReader in) throws IOException {
		speedi = in.readLEFloat();
		GaitPathData p = new GaitPathData();
		p.read(in, false);
		pathData.add(p);
	}
	
	public void write(StreamWriter out) throws IOException {
		out.writeLEFloat(speedi);
		pathData.get(0).write(out, false);
	}
	
	public void toArgScript(ArgScriptWriter writer) {
		writer.command("rootMovementKey").startBlock();
		writer.command("speedi").floats(speedi);
		pathData.get(0).toArgScript(writer);
		writer.endBlock().commandEND();
	}
	
	public static ArgScriptBlock<GaitFile> createArgScriptBlock(List<GaitRootMovementKey> dstList) {
		return new ArgScriptBlock<GaitFile>() {
			GaitRootMovementKey key;
			
			@Override
			public void parse(ArgScriptLine line) {
				key = new GaitRootMovementKey();
				dstList.add(key);
				
				stream.startBlock(this);
			}
			
			@Override
			public void setData(ArgScriptStream<GaitFile> stream, GaitFile data) {
				super.setData(stream, data);
				
				ParserUtils.createFloatParser("speedi", stream, value -> { key.speedi = value; });
				addParser("pathData", GaitPathData.createArgScriptBlock(() -> key.pathData));
			}
		};
	}
}
