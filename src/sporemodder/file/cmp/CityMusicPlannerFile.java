package sporemodder.file.cmp;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import sporemodder.file.argscript.ArgScriptArguments;
import sporemodder.file.argscript.ArgScriptBlock;
import sporemodder.file.argscript.ArgScriptLine;
import sporemodder.file.argscript.ArgScriptParser;
import sporemodder.file.argscript.ArgScriptStream;
import sporemodder.file.argscript.ArgScriptWriter;
import sporemodder.file.filestructures.StreamReader;
import sporemodder.file.filestructures.StreamWriter;
import sporemodder.file.DocumentError;

public class CityMusicPlannerFile {
    public static final int MAGIC = 0x504D4320;  //' CMP' in little endian
    public static final int VERSION = 1;

    public int rhythm;
    public int instrument;
    public final List<Integer> pitches = new ArrayList<Integer>();
    public final List<Float> durations = new ArrayList<Float>();
    public final List<Integer> ambiences = new ArrayList<Integer>();
    public final float[] volumes = { 1.0f, 1.0f, 1.0f };    //actualy ArrayList<Float>(), but game resets it if size > 3

	public void read(StreamReader in) throws IOException {
        if (in.readLEInt() != MAGIC)
            throw new IOException("Invalid magic.");

        int version = in.readInt();
        if (version != VERSION)
            throw new IOException("Unsupported version: " + version);

        rhythm = in.readInt();
        instrument = in.readInt();

        int count = in.readInt();
        for (int i = 0; i < count; i++) pitches.add(in.readInt());
        for (int i = 0; i < count; i++) durations.add(in.readFloat());

        count = in.readInt();
        for (int i = 0; i < count; i++) ambiences.add(in.readInt());

        in.readInt();
        in.readFloats(volumes);
    }

	public void write(StreamWriter out) throws Exception {
        out.writeLEInt(MAGIC);
        out.writeInt(VERSION);

        out.writeInt(rhythm);
        out.writeInt(instrument);

        out.writeInt(pitches.size());
        for (Integer pitch : pitches) out.writeInt(pitch);
        for (Float duration : durations) out.writeFloat(duration);

        out.writeInt(ambiences.size());
        for (Integer ambience : ambiences) out.writeInt(ambience);

        out.writeInt(3);
        out.writeFloats(volumes);
    }

    public ArgScriptWriter toArgScript() {
        ArgScriptWriter writer = new ArgScriptWriter();

        writer.command("rhythm").ints(rhythm);
        writer.option("volume").floats(volumes[1]);

        writer.command("instrument").ints(instrument);

        writer.command("ambiences").arguments(ambiences);
        writer.option("volume").floats(volumes[0]);

        writer.command("notes");
        writer.option("volume").floats(volumes[2]);
        writer.startBlock();
        for (int i = 0; i < pitches.size(); i++) {
            writer.command("note").ints(pitches.get(i)).floats(durations.get(i));
        }
        writer.endBlock().commandEND();

        return writer;
    }

    public void clear() {
        pitches.clear();
        durations.clear();
        ambiences.clear();
    }

    public ArgScriptStream<CityMusicPlannerFile> generateStream() {
        ArgScriptStream<CityMusicPlannerFile> stream = new ArgScriptStream<>();
		stream.setData(this);
		stream.addDefaultParsers();
		
        final ArgScriptArguments args = new ArgScriptArguments();
		stream.addParser("rhythm", ArgScriptParser.create((parser, line) -> {
			if (line.getArguments(args, 0, 1)) {
				if (args.size() == 1) rhythm = Optional.ofNullable(stream.parseInt(args, 0)).orElse(0);
			}
			if (line.getOptionArguments(args, "volume", 1)) {
				volumes[1] = Optional.ofNullable(stream.parseFloat(args, 0)).orElse(1.0f);
			}
		}));

		stream.addParser("instrument", ArgScriptParser.create((parser, line) -> {
			if (line.getArguments(args, 0, 1)) {
                if (args.size() == 1) instrument = Optional.ofNullable(stream.parseInt(args, 0)).orElse(0);
			}
		}));

		stream.addParser("ambiences", ArgScriptParser.create((parser, line) -> {
			if (line.getArguments(args, 0, Integer.MAX_VALUE)) {
				ambiences.clear();
                stream.parseInts(args, ambiences);
			}
            if (ambiences.size() > 4) {
                stream.addWarning(
                    new DocumentError("unmodified game can only read the first 4 ambiences",
                    line.getKeywordPosition(), args.getEndPosition()));
            }
			if (line.getOptionArguments(args, "volume", 1)) {
				volumes[0] = Optional.ofNullable(stream.parseFloat(args, 0)).orElse(1.0f);
			}
		}));
        
        stream.addParser("notes", new ArgScriptBlock<CityMusicPlannerFile>() {
            @Override
            public void parse(ArgScriptLine line) {
                if (line.getOptionArguments(args, "volume", 1)) {
                    volumes[2] = Optional.ofNullable(stream.parseFloat(args, 0)).orElse(1.0f);
                }
                stream.startBlock(this);
            }
			@Override public void setData(ArgScriptStream<CityMusicPlannerFile> stream, CityMusicPlannerFile data) {
				super.setData(stream, data);
				
				final ArgScriptArguments args = new ArgScriptArguments();
				this.addParser("note",ArgScriptParser.create((parser, line) -> {
					if (line.getArguments(args, 2)) {
						int pitch = Optional.ofNullable(stream.parseInt(args, 0)).orElse(0);
                        float duration = Optional.ofNullable(stream.parseFloat(args, 1)).orElse(1.0f);
                        pitches.add(pitch); durations.add(duration);
					}
                    if (pitches.size() > 16 || durations.size() > 16) {
                        stream.addWarning(
                            new DocumentError("unmodified game can only read the first 16 notes",
                            line.getKeywordPosition(), args.getEndPosition()));
                    }
		        }));
			}
            
			// @Override
			// public boolean processLine(String line) {
            //     String[] values = line.split(" ");
            //     Integer value = Integer.parseInt(values[0].trim());
            //     if (value > Integer.MAX_VALUE || value < Integer.MIN_VALUE) {
            //         stream.addError(new DocumentError
            //             (String.format("32-bit unsigned integer out of the range (%d, %d).",
            //             Integer.MIN_VALUE, Integer.MAX_VALUE), 0, line.length()));
            //     } else pitches.add(value);
            //     Float fValue = Float.parseFloat(values[1].trim());
            //     if (fValue > Float.MAX_VALUE || fValue < Float.MIN_VALUE) {
            //         stream.addError(new DocumentError
            //             (String.format("32-bit unsigned integer out of the range (%d, %d).",
            //             Float.MIN_VALUE, Float.MAX_VALUE), 0, line.length()));
            //     }
            //     else durations.add(fValue);
            //     if (pitches.size() > 16 || durations.size() > 16)
            //         stream.addError(new DocumentError("Unrecognised flag name",
			// 				args.getRealPosition(args.getPosition(line.length())),
            //                 args.getRealPosition(args.getEndPosition(line.length()))));
			// 	return true;
            // }
			// @Override
			// public void onBlockEnd() {
			// 	stream.endSpecialBlock();
            // }
        });

		return stream;
    }
}
