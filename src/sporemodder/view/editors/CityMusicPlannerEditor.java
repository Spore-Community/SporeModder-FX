package sporemodder.view.editors;

import javafx.scene.Node;
import sporemodder.util.ProjectItem;
import sporemodder.view.UserInterface;
import sporemodder.file.cmp.CityMusicPlannerFile;

public class CityMusicPlannerEditor extends ArgScriptEditor<CityMusicPlannerFile> {
	public CityMusicPlannerEditor() {
		super();
		
		CityMusicPlannerFile unit = new CityMusicPlannerFile();
		stream = unit.generateStream();
	}
	
	@Override protected void onStreamParse() {
		stream.getData().clear();
	}
	
	@Override protected void showInspector(boolean show) {
		if (show) {
			UserInterface.get().getInspectorPane().configureDefault("City Music Planner (CMP)", null, null);
		} else {
			UserInterface.get().getInspectorPane().reset();
		}
	}
	
	@Override public void setActive(boolean isActive) {
		super.setActive(isActive);
		showInspector(isActive);
	}
	
	public static class Factory implements EditorFactory {

		@Override
		public ItemEditor createInstance() {
			return new CityMusicPlannerEditor();
		}

		@Override
		public boolean isSupportedFile(ProjectItem item) {
			return !item.isFolder() && item.getName().endsWith(".cmp_t");
		}
		
		@Override
		public Node getIcon(ProjectItem item) {
			return null;
		}
	}
}
