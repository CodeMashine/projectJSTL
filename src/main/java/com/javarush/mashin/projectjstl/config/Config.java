package com.javarush.mashin.projectjstl.config;

import com.javarush.mashin.projectjstl.service.QuestService;
import com.javarush.mashin.projectjstl.service.UserService;
import lombok.AllArgsConstructor;



public class Config {
	private UserService userService;
	private QuestService questService;
	private MyHibernate myHibernate;
	private ApplicationProperties applicationProperties;


	public Config(UserService userService, QuestService questService, MyHibernate myHibernate, ApplicationProperties applicationProperties) {
		this.applicationProperties = applicationProperties;
		this.userService = userService;
		this.questService = questService;
		this.myHibernate = myHibernate;
	}
}





