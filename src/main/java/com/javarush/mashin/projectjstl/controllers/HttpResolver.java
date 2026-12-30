package com.javarush.mashin.projectjstl.controllers;

import com.javarush.mashin.projectjstl.config.BeanFactory;
import com.javarush.mashin.projectjstl.commands.Command;
import com.javarush.mashin.projectjstl.exception.ProjectJSTLException;
import com.javarush.mashin.projectjstl.util.Urls;
import jakarta.servlet.http.HttpServletRequest;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class HttpResolver {

	private final Map<String, Command> componentCache = new ConcurrentHashMap<>();

	public Command resolve(HttpServletRequest req) {
		String rawComponentName = req.getRequestURI().substring(req.getContextPath().length());
		if(componentCache.containsKey(rawComponentName)) {
			return componentCache.get(rawComponentName);
		}
		String componentName = rawComponentName.equals("/") ? Urls.HOME : rawComponentName;
		componentName = componentName.split("[/?#]")[1].replace("/", "");
		String simpleName = convertKebabStyleToCamelCase(componentName);
		String componentPackage = Command.class.getPackageName();
		String componentPath = componentPackage + "." + simpleName;
		try {
			Class<?> aClass = Class.forName(componentPath);
			Command command = (Command) BeanFactory.getBean(aClass);
			componentCache.put(rawComponentName,command);
			return command;
		} catch (ClassNotFoundException e) {
			throw new ProjectJSTLException("Requested Command class not found",e);
		}
	}

	private String convertKebabStyleToCamelCase(String input) {
		StringBuilder result = new StringBuilder();
		boolean capitalizeNext = true;
		for (char c : input.toCharArray()) {
			if (c == '-') {
				capitalizeNext = true;
			} else {
				if (capitalizeNext) {
					result.append(Character.toUpperCase(c));
					capitalizeNext = false;
				} else {
					result.append(Character.toLowerCase(c));
				}
			}
		}
		return result.toString();
	}

}
