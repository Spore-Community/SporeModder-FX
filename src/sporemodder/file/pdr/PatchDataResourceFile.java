package sporemodder.file.pdr;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import sporemodder.file.dbpf.DBPFPacker;
import sporemodder.file.filestructures.FileStream;
import sporemodder.file.filestructures.StreamReader;
import sporemodder.file.filestructures.StreamWriter;

public class PatchDataResourceFile {
    private static final int MAGIC = 0x44504145;     // EAPD
    private static final int VERSION_1 = 0x302E3120;  // 1.0
    private static final int FIRST_VERSION = 1;
    private static final int LAST_VERSION = 3;
    private static final int SUPPORTED_PLATFORM = 2;

	public final List<AssetBlock> assets = new ArrayList<>();
	public final List<AssetBlock> samples = new ArrayList<>();

    public void read(StreamReader in) throws IOException {
		if (in.readLEInt() != MAGIC)
			throw new IOException("PDR Error: unexpected MAGIC, file pointer " + in.getFilePointer());

        int version = in.readLEInt();
        if (version != VERSION_1 && (version < FIRST_VERSION || version > LAST_VERSION))
            throw new IOException("PDR Error: unsupported EAPD Binary Patch version (" + version + "), file pointer " + in.getFilePointer());
        
        int platform = in.readLEInt();
        if (platform != SUPPORTED_PLATFORM)
			throw new IOException("PDR Error: unsupported platform type (" + platform + "), file pointer " + in.getFilePointer());

        in.readLEInt(); // file length
        int totalAssets = in.readLEInt();
        int totalSamples = in.readLEInt();
        
        for (int i = 0; i < totalAssets; i++) {
            AssetBlock asset = new AssetBlock();
            asset.read(in, version, "pd");
            assets.add(asset);
        }
        for (int i = 0; i < totalSamples; i++) {
            AssetBlock sample = new AssetBlock();
            sample.read(in, version, "snr");
            samples.add(sample);
        }
    }

    public void write(StreamWriter out) throws IOException {
        out.writeLEInt(MAGIC);
        out.writeLEInt(LAST_VERSION);
        out.writeLEInt(SUPPORTED_PLATFORM);
        out.writeLEInt(0);              // file length
        out.writeLEInt(assets.size());
        out.writeLEInt(samples.size());

        for (AssetBlock asset : assets) asset.write(out);
        for (AssetBlock sample : samples) sample.write(out);
		out.seek(12);
		out.writeLEUInt(out.length());
    }

    public void writeFiles(File outputFolder) throws IOException {
		if (!outputFolder.exists()) outputFolder.mkdir();
        
        for (int i = 0; i < assets.size(); i++) {
            AssetBlock asset = assets.get(i);
            File file = new File(outputFolder, String.format("%03d(%s).%s", i, asset.getName(), asset.getExtension()));
			try (FileStream out = new FileStream(file, "rw")) {
		        out.write(asset.getChunk());
		    }
		}

        for (int i = 0; i < samples.size(); i++) {
            AssetBlock sample = samples.get(i);
            File file = new File(outputFolder, String.format("%03d(%s).%s", i, sample.getName(), sample.getExtension()));
            try (FileStream out = new FileStream(file, "rw")) {
		        out.write(sample.getChunk());
		    }
		}
    }
    
	public void process(File folder, DBPFPacker packer) throws IOException {
		for (File file : folder.listFiles()) {
			if (file.getName().endsWith(".pd")) {
				if (packer != null) packer.setCurrentFile(file);
				processAssetBlock(file, folder, "pd");
			}
			if (file.getName().endsWith(".snr")) {
				if (packer != null) packer.setCurrentFile(file);
				processAssetBlock(file, folder, "snr");
			}
		}
	}
	
	public void processAssetBlock(File file, File parentFolder, String extension) throws IOException {
		AssetBlock assetBlock = new AssetBlock();
        int firstScope = file.getName().indexOf("(") + 1;
        int lastScope = file.getName().lastIndexOf(")");
		assetBlock.setName(file.getName().substring(firstScope, lastScope));
		assetBlock.setExtension(extension);
        
		try (FileStream stream = new FileStream(file, "r")) {
            assetBlock.setChunk(stream);
        }
		addAssetBlock(assetBlock, extension);
	}
	
	public void addAssetBlock(AssetBlock block, String extension) {
        if      (extension == "pd")  assets.add(block);
        else if (extension == "snr") samples.add(block);
	}
}
