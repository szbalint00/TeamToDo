package tests;

import static org.junit.Assert.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import backend.AppConfig;
import backend.DBManager;
import backend.Group;
import backend.GroupsData;
import backend.JsonFileManager;
import backend.Task;
import backend.TasksData;

import com.google.gson.*;

public class JUnitTests {

	private static final String TEST_DB_NAME = "junit_test_db";
	private DBManager dbManager;

	@Before
	public void setUp() throws IOException {
		Files.deleteIfExists(Paths.get("dbs/" + TEST_DB_NAME + ".db"));
		dbManager = new DBManager(TEST_DB_NAME);
	}

	@After
	public void deleteDB() throws IOException {
		Files.deleteIfExists(Paths.get("dbs/" + TEST_DB_NAME + ".db"));
	}

	@Test
	public void addGroup() throws SQLException {
		GroupsData groupsData = new GroupsData();
		Group newGroup = dbManager.insertNewGroup("TEST GROUP");
		groupsData.addGroup(newGroup);

		assertEquals(1, groupsData.getRowCount());
		assertEquals("TEST GROUP", groupsData.getValueAt(0, 0));
	}

	@Test
	public void addGroupandTasks() throws SQLException {
		Group group = dbManager.insertNewGroup("TEST GROUP WITH TASKS");
		Task t1 = dbManager.insertNewTask(group.getGroupID(), false, "Task 1", "Comment 1");
		Task t2 = dbManager.insertNewTask(group.getGroupID(), false, "Task 2", "Comment 2");

		GroupsData groupsData = new GroupsData();
		groupsData.initGroups(dbManager);

		TasksData selectedTasks = groupsData.selectGroup(0).getData();
		assertEquals(2, selectedTasks.getRowCount());
		assertEquals("Task 1", selectedTasks.getValueAt(0, 1));
		assertEquals("Task 2", selectedTasks.getValueAt(1, 1));

		selectedTasks.setValueAt(true, 0, 0);
		assertTrue(selectedTasks.selectTask(0).getIsDone());
		assertFalse(selectedTasks.selectTask(1).getIsDone());
	}

	@Test
	public void dbReloadandSave() throws SQLException {
		Group group = dbManager.insertNewGroup("GROUP");
		dbManager.insertNewTask(group.getGroupID(), false, "Task 1", "Comment 1");

		GroupsData sessionData = new GroupsData();
		sessionData.initGroups(dbManager);

		Task taskInMemory = sessionData.selectGroup(0).getData().selectTask(0);
		taskInMemory.setIsDone(true);

		for (int i = 0; i < sessionData.getRowCount(); i++) {
			Group currG = sessionData.selectGroup(i);
			dbManager.updateGroup(currG);
			TasksData currTData = currG.getData();
			for (int j = 0; j < currTData.getRowCount(); j++) {
				dbManager.updateTask(currTData.selectTask(j));
			}
		}

		GroupsData reloadedData = new GroupsData();
		reloadedData.initGroups(dbManager);

		assertTrue(reloadedData.selectGroup(0).getData().selectTask(0).getIsDone());
	}

	@Test
	public void taskStatusChange() {
		Task task = new Task(1, false, "Task Name", "Task Comment");

		assertEquals(1, task.getTaskID());
		assertEquals("Task Name", task.getTaskName());
		assertEquals("Task Comment", task.getComment());
		assertFalse(task.getIsDone());

		task.setIsDone(true);
		assertTrue(task.getIsDone());
	}

	@Test
	public void testGroupCreation() {
		Group group = new Group(10, "Group");

		assertEquals(10, group.getGroupID());
		assertEquals("Group", group.getGroupName());
		assertNotNull(group.getData());
		assertEquals(0, group.getData().getRowCount());
	}

	@Test
	public void testTasksDataClassAndEdit() {
		TasksData tasksData = new TasksData();
		tasksData.addTask(new Task(1, false, "Task Name", "Task Comment"));

		assertEquals(3, tasksData.getColumnCount());
		assertEquals("Status", tasksData.getColumnName(0));
		assertEquals("Task", tasksData.getColumnName(1));
		assertEquals("Comment", tasksData.getColumnName(2));

		assertEquals(Boolean.class, tasksData.getColumnClass(0));
		assertEquals(String.class, tasksData.getColumnClass(1));

		assertTrue(tasksData.isCellEditable(0, 0));
		assertFalse(tasksData.isCellEditable(0, 1));
		assertFalse(tasksData.isCellEditable(0, 2));
	}

	@Test
	public void testGroupsDataColumn() {
		GroupsData groupsData = new GroupsData();
		groupsData.addGroup(new Group(1, "Group"));

		assertEquals(1, groupsData.getColumnCount());
		assertEquals("Groups", groupsData.getColumnName(0));
		assertEquals(String.class, groupsData.getColumnClass(0));
		assertFalse(groupsData.isCellEditable(0, 0));
	}

	@Test(expected = IllegalArgumentException.class)
	public void testEmptyDatabaseNameThrowsException() {
		new DBManager("   ");
	}

	@Test
	public void testDatabaseNameSanitization() {
		String dirtyName = "teszt/db:név*1";
		new DBManager(dirtyName);

		assertTrue(Files.exists(Paths.get("dbs/teszt_db_n_v_1.db")));
		try {
			Files.deleteIfExists(Paths.get("dbs/teszt_db_n_v_1.db"));
		} catch (IOException ignored) {
		}
	}

	@Test
	public void testInsertAndGetGroups() throws SQLException {
		Group created = dbManager.insertNewGroup("Group");
		assertNotNull(created);
		assertEquals("Group", created.getGroupName());

		List<Group> groups = dbManager.getGroups();
		assertEquals(1, groups.size());
		assertEquals(created.getGroupID(), groups.get(0).getGroupID());
	}

	@Test
	public void testInsertAndGetTasks() throws SQLException {
		Group group = dbManager.insertNewGroup("Group");
		Task createdTask = dbManager.insertNewTask(group.getGroupID(), false, "Task Name", "Task Comment");

		assertNotNull(createdTask);

		List<Task> tasks = dbManager.getTasks(group.getGroupID());
		assertEquals(1, tasks.size());
		assertEquals("Task Name", tasks.get(0).getTaskName());
		assertEquals("Task Comment", tasks.get(0).getComment());
		assertFalse(tasks.get(0).getIsDone());
	}

	@Test
	public void testUpdateTaskInDatabase() throws SQLException {
		Group group = dbManager.insertNewGroup("Group");
		Task task = dbManager.insertNewTask(group.getGroupID(), false, "Task Name", "Comment");

		task.setIsDone(true);
		dbManager.updateTask(task);

		List<Task> updatedTasks = dbManager.getTasks(group.getGroupID());
		assertTrue(updatedTasks.get(0).getIsDone());
	}

	@Test
	public void testJsonSessionConfigSaveAndLoad() throws IOException {
		String tempConfig = "test_config.json";
		JsonFileManager jsonService = new JsonFileManager();
		AppConfig config = new AppConfig("test_db", 42);

		try {
			jsonService.saveConfig(config, tempConfig);
			AppConfig loaded = jsonService.loadConfig(tempConfig);

			assertNotNull(loaded);
			assertEquals("test_db", loaded.getLastDbName());
			assertEquals(42, loaded.getLastGroupId());
		} finally {
			Files.deleteIfExists(Paths.get(tempConfig));
		}
	}
}