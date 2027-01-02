package com.javarush.mashin.projectjstl.config;

import com.javarush.mashin.projectjstl.exception.ProjectJSTLException;
import liquibase.Scope;
import liquibase.command.CommandScope;
import liquibase.resource.ClassLoaderResourceAccessor;
import lombok.AllArgsConstructor;

@AllArgsConstructor

public class LiquiBaseStarter {
	private ApplicationProperties applicationProperties;

	public void runMigrations() {
		System.out.println("Running Liquibase...");

		try {
			Scope.child(Scope.Attr.resourceAccessor, new ClassLoaderResourceAccessor(), () -> {
//				CommandScope update = new CommandScope("update");
//				update.addArgumentValue("changelogFile", "db/changelog.xml");
//				update.addArgumentValue("url", "jdbc:postgresql://localhost:5432/game");
//				update.addArgumentValue("username", "postgres");
//				update.addArgumentValue("password", "postgres");
//				update.execute();

				CommandScope update = new CommandScope("update");
				update.addArgumentValue("changelogFile", "db/changelog.xml");
				update.addArgumentValue("url", applicationProperties.getProperty("hibernate.connection.url"));
				update.addArgumentValue("username", applicationProperties.getProperty("hibernate.connection.username"));
				update.addArgumentValue("password", applicationProperties.getProperty("hibernate.connection.password"));
				update.execute();
			});
		} catch (Exception e) {
			throw new ProjectJSTLException(e);
		}

		System.out.println("Running Liquibase...DONE");
	}
}
