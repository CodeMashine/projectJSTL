package com.javarush.mashin.projectjstl.controllers;

import com.javarush.mashin.projectjstl.config.LiquiBaseStarter;
import com.javarush.mashin.projectjstl.config.BeanFactory;
import com.javarush.mashin.projectjstl.commands.Command;
import com.javarush.mashin.projectjstl.config.Config;
import com.javarush.mashin.projectjstl.config.MyHibernate;
import com.javarush.mashin.projectjstl.service.UserService;
import com.javarush.mashin.projectjstl.util.Urls;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(value = {Urls.ROOT, Urls.HOME, Urls.QUEST_PAGE, Urls.SIGNUP, Urls.LOGOUT, Urls.LOGIN, Urls.STATISTIC,
		Urls.EDIT_PROFILE, Urls.EDIT_USERS, Urls.DELETE_PROFILE, Urls.QUEST_EDITOR, Urls.SAVE_QUEST,
		Urls.QUEST_MANAGEMENT, Urls.DELETE_QUEST})
public class FrontController extends HttpServlet {
	private final HttpResolver httpResolver = BeanFactory.getBean(HttpResolver.class);

	@Override
	public void init() throws ServletException {
		super.init();
		LiquiBaseStarter LBase = BeanFactory.getBean(LiquiBaseStarter.class);
		LBase.runMigrations();
		BeanFactory.getBean(Config.class);
	}

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		doProcess(req, resp);
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		doProcess(req, resp);
	}

	private void doProcess(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
		Command command = httpResolver.resolve(req);
		String componentPath;
		if (req.getMethod()
				.equals("POST")) {
			componentPath = command.doPost(req);
		} else {
			componentPath = command.doGet(req);
		}
		String jsp = getJsp(componentPath);

		if (componentPath.startsWith("redirect:")) {
			checkRedirect(componentPath, resp, req);
			return;
		}
		req.getRequestDispatcher(jsp)
				.forward(req, resp);
	}

	private String getJsp(String view) {
		return "WEB-INF" + view + ".jsp";
	}

	private void checkRedirect(String componentPath, HttpServletResponse resp, HttpServletRequest req) throws IOException {
		String redirectPath = componentPath.substring("redirect:".length());
		resp.setStatus(200);
		resp.sendRedirect(req.getContextPath() + redirectPath);
	}

	@Override
	public void destroy() {
		super.destroy();
		MyHibernate h = BeanFactory.getBean(MyHibernate.class);
		h.close();
	}
}
