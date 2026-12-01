package main;

import backend.AppConfig;
import backend.JsonFileManager;
import gui.StartScreen;
import gui.Workspace;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import javax.swing.UIManager;

public class Main {
	public static void main() {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception _) {
				//
			}
			JsonFileManager jsonService = new JsonFileManager();
			try {
				AppConfig config = jsonService.loadConfig();
				if (config != null && config.getLastDbName() != null
						&& Files.exists(Paths.get("dbs/" + config.getLastDbName() + ".db"))) {
					Workspace workspace = new Workspace(config.getLastDbName(), config.getLastGroupId());
					workspace.show();
					return;
				}
			} catch (IOException _) {
				//
			}
			
			StartScreen app = new StartScreen();
			app.show();
	}
}