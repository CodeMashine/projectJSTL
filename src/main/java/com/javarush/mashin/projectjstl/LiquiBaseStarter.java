package com.javarush.mashin.projectjstl;

import liquibase.Scope;
import liquibase.command.CommandScope;
import liquibase.resource.ClassLoaderResourceAccessor;

public class LiquiBaseStarter {
	public static void main(String[] args) throws Exception {
		System.out.println("Running Liquibase...");

		Scope.child(Scope.Attr.resourceAccessor, new ClassLoaderResourceAccessor(), () -> {
			CommandScope update = new CommandScope("update");

			update.addArgumentValue("changelogFile", "db/changelog.xml");
			update.addArgumentValue("url", "jdbc:postgresql://localhost:9999/quest_app_db");
			update.addArgumentValue("username", "postgres");
			update.addArgumentValue("password", "postgres");

			update.execute();
		});

		System.out.println("Running Liquibase...DONE");
	}
}
