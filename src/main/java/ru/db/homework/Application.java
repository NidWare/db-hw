package ru.db.homework;

import io.javalin.Javalin;
import ru.db.homework.config.CassandraConfig;
import ru.db.homework.controller.StoreController;
import ru.db.homework.dao.CassandraDAO;

import java.io.IOException;

public class Application {
    private static final int DEFAULT_PORT = 7000;
    private static final String DEFAULT_CONFIG_PATH = "config.properties";

    public static void main(String[] args) {
        String configPath = DEFAULT_CONFIG_PATH;
        int port = DEFAULT_PORT;

        for (int i = 0; i < args.length; i++) {
            if (args[i].equals("--config") && i + 1 < args.length) {
                configPath = args[i + 1];
                i++;
            } else if (args[i].equals("--port") && i + 1 < args.length) {
                try {
                    port = Integer.parseInt(args[i + 1]);
                } catch (NumberFormatException e) {
                    System.err.println("Invalid port number: " + args[i + 1]);
                    System.exit(1);
                }
                i++;
            }
        }

        System.out.println("=".repeat(60));
        System.out.println("Starting Cassandra Online Store Application");
        System.out.println("=".repeat(60));
        System.out.println("Config file: " + configPath);
        System.out.println("Server port: " + port);
        System.out.println();

        CassandraDAO dao = null;
        Javalin app = null;

        try {
            System.out.println("[1/4] Loading configuration...");
            CassandraConfig config = CassandraConfig.load(configPath);
            System.out.println("      Loaded: " + config);

            System.out.println("[2/4] Connecting to Cassandra...");
            dao = new CassandraDAO(config);
            System.out.println("      Connected successfully");
            System.out.println("      Keyspace: " + config.getKeyspace());
            System.out.println("      Tables created/verified");

            System.out.println("[3/4] Initializing HTTP controller...");
            StoreController controller = new StoreController(dao);

            System.out.println("[4/4] Starting HTTP server...");
            app = Javalin.create(javalinConfig -> {
                javalinConfig.showJavalinBanner = false;
            }).start(port);

            controller.setupRoutes(app);

            System.out.println();
            System.out.println("=".repeat(60));
            System.out.println("✓ Application started successfully!");
            System.out.println("=".repeat(60));
            System.out.println();
            System.out.println("Available endpoints:");
            System.out.println("  GET  /health                           - Health check");
            System.out.println("  GET  /get/card?id=<card_id>            - Get product card");
            System.out.println("  GET  /get/review?id=<review_id>        - Get review");
            System.out.println("  GET  /list/cards                       - List all cards");
            System.out.println("  GET  /list/reviews?card_id=<card_id>   - List reviews for card");
            System.out.println("  POST /put/card                         - Create/update card");
            System.out.println("  POST /put/review                       - Create review");
            System.out.println("  DEL  /delete/review?id=<id>&card_id=<> - Delete review");
            System.out.println();
            System.out.println("Server is running on http://localhost:" + port);
            System.out.println("Press Ctrl+C to stop");
            System.out.println("=".repeat(60));

            final CassandraDAO daoFinal = dao;
            final Javalin appFinal = app;
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                System.out.println("\nShutting down application...");
                if (appFinal != null) {
                    appFinal.stop();
                }
                if (daoFinal != null) {
                    daoFinal.close();
                }
                System.out.println("Application stopped.");
            }));

        } catch (IOException e) {
            System.err.println("ERROR: Failed to load configuration file: " + configPath);
            System.err.println("       " + e.getMessage());
            System.err.println();
            System.err.println("Please ensure the config file exists and has the following format:");
            System.err.println("  contactpoint: localhost");
            System.err.println("  user: cassandra");
            System.err.println("  password: cassandra");
            System.err.println("  keyspace: online_store");
            System.exit(1);
        } catch (Exception e) {
            System.err.println("ERROR: Failed to start application");
            System.err.println("       " + e.getMessage());
            e.printStackTrace();
            
            if (dao != null) {
                try {
                    dao.close();
                } catch (Exception ex) {
                }
            }
            if (app != null) {
                try {
                    app.stop();
                } catch (Exception ex) {
                }
            }
            System.exit(1);
        }
    }
}
