package sporemodder.file.pdr;

import java.io.File;

import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import sporemodder.HashManager;
import sporemodder.ProjectManager;
import sporemodder.UIManager;
import sporemodder.file.Converter;
import sporemodder.file.ResourceKey;
import sporemodder.file.dbpf.DBPFPacker;
import sporemodder.file.filestructures.FileStream;
import sporemodder.file.filestructures.MemoryStream;
import sporemodder.file.filestructures.StreamReader;
import sporemodder.file.filestructures.StreamWriter;
import sporemodder.util.ProjectItem;

public class PatchDataResourceConverter implements Converter {
	
	private static final int TYPE_ID = 0x022D2C83;
	private static String EXTENSION = "pdr";
	
	public boolean decode(StreamReader stream, File outputFolder) throws Exception {
        PatchDataResourceFile pdr = new PatchDataResourceFile();
        pdr.read(stream);
		
		if (outputFolder.exists() && outputFolder.isDirectory()) {
			for (File file : outputFolder.listFiles()) {
				file.delete();
			}
		}

		pdr.writeFiles(outputFolder);

        return true;
	}

	@Override
	public boolean decode(StreamReader stream, File outputFolder, ResourceKey key) throws Exception {
		return decode(stream, Converter.getOutputFile(key, outputFolder, "unpacked"));
	}

	@Override
	public boolean encode(File input, StreamWriter output) throws Exception {
		PatchDataResourceFile pdr = new PatchDataResourceFile();
		pdr.process(input, null);
		pdr.write(output);
		
		return true;
	}

	@Override
	public boolean encode(File input, DBPFPacker packer, int groupID) throws Exception {
		if (isEncoder(input)) {
			try (MemoryStream output = new MemoryStream()) {
				PatchDataResourceFile pdr = new PatchDataResourceFile();
				pdr.process(input, packer);
				pdr.write(output);
				
				String[] splits = input.getName().split("\\.", 2);
				
				ResourceKey name = packer.getTemporaryName();
				name.setInstanceID(HashManager.get().getFileHash(splits[0]));
				name.setGroupID(groupID);
				name.setTypeID(TYPE_ID);
				
				packer.writeFile(name, output.getRawData(), (int)output.length());
				
				return true;
			}
		}
		return false;
	}

	@Override
	public boolean isDecoder(ResourceKey key) {
		return key.getTypeID() == TYPE_ID;
	}

	private void checkExtensions() {
		if (EXTENSION == null) {
			EXTENSION = HashManager.get().getTypeName(TYPE_ID);
		}
	}
	
	@Override
	public boolean isEncoder(File file) {
		checkExtensions();
		return file.isDirectory() && file.getName().endsWith("." + EXTENSION + ".unpacked");
	}

	@Override
	public String getName() {
		return "EAPD Binary Patch File (." + HashManager.get().getTypeName(TYPE_ID) + ")";
	}

	@Override
	public boolean isEnabledByDefault() {
		return false;
	}

	@Override
	public int getOriginalTypeID(String extension) {
		checkExtensions();
		return TYPE_ID;
	}
	
	@Override
	public void generateContextMenu(ContextMenu contextMenu, ProjectItem item) {
		if (!item.isRoot()) {
			
			if (item.isMod() && isEncoder(item.getFile())) {
				MenuItem menuItem = new MenuItem("Pack to PDR");
				menuItem.setMnemonicParsing(false);
				menuItem.setOnAction(event -> {
					// This is after isEncoder(), so we can assume it has extension
					final String name = item.getName().substring(0, item.getName().lastIndexOf("."));
					File file = new File(item.getFile().getParentFile(), name);
					
					boolean result = UIManager.get().tryAction(() -> {
						try (FileStream stream = new FileStream(file, "rw")) {
							encode(item.getFile(), stream);
							
							ProjectManager.get().selectItem(ProjectManager.get().getSiblingItem(item, name));
						}
					}, "Cannot encode file.");
					if (!result) {
						// Delete the file, as it hasn't been written properly
						file.delete();
					}
				});
				contextMenu.getItems().add(menuItem);
			}
			else {
				ResourceKey key = ProjectManager.get().getResourceKey(item);
				
				if (isDecoder(key)) {
					MenuItem menuItem = new MenuItem("Unpack into .pd and .snr files");
					menuItem.setMnemonicParsing(false);
					menuItem.setOnAction(event -> {
						final File outputFile = Converter.getOutputFile(key, item.getFile().getParentFile(), "unpacked");
						boolean result = UIManager.get().tryAction(() -> {
							try (FileStream stream = new FileStream(item.getFile(), "r")) {
								decode(stream, outputFile);
								
								ProjectManager.get().selectItem(ProjectManager.get().getSiblingItem(item, outputFile.getName()));
							}
						}, "Cannot decode file.");
						if (!result) {
							// Delete the file, as it hasn't been written properly
							outputFile.delete();
						}
					});
					contextMenu.getItems().add(menuItem);
				}
			}
		}
	}
}
