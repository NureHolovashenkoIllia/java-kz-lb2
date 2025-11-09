package ua.nure.kz.controller.command;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ua.nure.kz.controller.command.impl.*;
import ua.nure.kz.service.TeamService;
import ua.nure.kz.service.UserService;
import ua.nure.kz.service.impl.TeamServiceImpl;
import ua.nure.kz.service.impl.UserServiceImpl;

import java.util.HashMap;
import java.util.Map;

public class CommandFactory {

    private static final Logger logger = LogManager.getLogger(CommandFactory.class);
    private static volatile CommandFactory factory;

    private final Map<String, Command> commands = new HashMap<>();

    private final UserService userService = new UserServiceImpl();
    private final TeamService teamService = new TeamServiceImpl();

    private CommandFactory() {

        commands.put("/login", new ShowLoginCommand());
        commands.put("/postLogin", new LoginCommand(userService));
        commands.put("/logout", new LogoutCommand());

        commands.put("/users/list", new UserListCommand(userService, teamService));
        commands.put("/users/add", new ShowUserFormCommand(teamService));
        commands.put("/users/edit", new ShowUserFormCommand(userService, teamService));
        commands.put("/users/save", new SaveUserCommand(userService));
        commands.put("/users/delete", new ShowUserDeleteConfirmCommand(userService));
        commands.put("/users/deleteConfirm", new DeleteUserCommand(userService));

        commands.put("/teams/list", new TeamListCommand(teamService));
        commands.put("/teams/add", new ShowTeamFormCommand());
        commands.put("/teams/edit", new ShowTeamFormCommand(teamService));
        commands.put("/teams/save", new SaveTeamCommand(teamService));
        commands.put("/teams/delete", new ShowTeamDeleteConfirmCommand(teamService));
        commands.put("/teams/deleteConfirm", new DeleteTeamCommand(teamService));

        commands.put("/", new HomeCommand());
    }

    public static CommandFactory getInstance() {
        if (factory == null) {
            synchronized (CommandFactory.class) {
                if (factory == null) {
                    factory = new CommandFactory();
                }
            }
        }
        return factory;
    }

    public Command getCommand(String path) {
        Command command = commands.get(path);
        if (command == null) {
            logger.warn("Не знайдено команду для шляху: {}. Повертаємо 404.", path);
            return new NotFoundCommand();
        }
        return command;
    }
}