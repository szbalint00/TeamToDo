package backend;

public class AppConfig {
	private final String lastDbName;
	private final int lastGroupId;

	public AppConfig(String lastDbName, int lastGroupId) {
		this.lastDbName = lastDbName;
		this.lastGroupId = lastGroupId;
	}

	public String getLastDbName() {
		return lastDbName;
	}

	public int getLastGroupId() {
		return lastGroupId;
	}
}