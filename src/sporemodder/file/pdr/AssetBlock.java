package sporemodder.file.pdr;

import java.io.IOException;

import sporemodder.file.filestructures.FileStream;
import sporemodder.file.filestructures.Stream.StringEncoding;
import sporemodder.file.filestructures.StreamReader;
import sporemodder.file.filestructures.StreamWriter;


public class AssetBlock {
    private String assetName;
    private String extension;
    private byte[] chunk;
    private int chunkLength;

	public String getName() {
		return assetName;
	}
	public String getExtension() {
		return extension;
	}
	public byte[] getChunk() {
		return chunk;
	}
	public void setName(String input) {
		assetName = input;
	}
	public void setExtension(String input) {
		extension = input;
	}
	public void setChunk(FileStream stream) throws IOException {
        chunkLength = (int)stream.length();
        chunk = new byte[chunkLength];
        stream.readBytes(chunk);
	}

    public void read(StreamReader in, int version, String ext) throws IOException {
        extension = ext;
        if (version == 0x302E3120 || version == 1) {
            assetName = in.readString(StringEncoding.ASCII, 0x19);
            
            int index = assetName.indexOf('\u0020');
            if (index > 0) assetName = assetName.substring(0, index);
        }
        else if (version == 2) {
            assetName = in.readCString(StringEncoding.ASCII);
        }
        else if (version == 3) {
            assetName = in.readString(StringEncoding.ASCII, in.readLEInt());
            extension = in.readString(StringEncoding.ASCII, 4);
        }
        else throw new IOException("AssetBlock Error: unsupported EAPD Binary Patch version: " + version);

        assetName = assetName.trim();
        extension = extension.trim();

        chunkLength = in.readLEInt();
        chunk = new byte[chunkLength];
        in.readBytes(chunk);
    }

    public void write(StreamWriter out) throws IOException {
        // name padding
        while ((4 + assetName.length()) % 4 != 0 || assetName.charAt(assetName.length() - 1) != '\u0000') {
            assetName += '\u0000';
        }
        // extension padding
        while (extension.length() != 4) extension += '\u0000';
        out.writeLEInt(assetName.length());
        out.writeString(assetName, StringEncoding.ASCII);
        out.writeString(extension, StringEncoding.ASCII);

        out.writeLEInt(chunkLength);
        out.write(chunk);
    }
}
