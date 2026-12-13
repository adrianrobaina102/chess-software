package software.ulpgc.chess;

import software.ulpgc.chess.infrastructure.service.GameAdapters;
import software.ulpgc.chess.infrastructure.service.GameEndpoints;
import software.ulpgc.chess.infrastructure.service.GameWiring;
import software.ulpgc.chess.infrastructure.service.WebService;

import java.sql.SQLException;

public class Main {
    public static void main(String[] args) throws SQLException {
        GameWiring wiring = new GameWiring(new GameAdapters());
        String id = args.length > 0 ? args[0] : "g1";
        String host = args.length > 1 ? args[1] : "localhost";
        int port = args.length > 2 ? Integer.parseInt(args[2]) : 7070;
        String consul = args.length > 3 ? args[3] : "http://localhost:8500";

        new WebService("game_v1", id, host, port, consul, new GameEndpoints(wiring)::register).start();
        System.out.println("Servidor iniciado en http://" + host + ":" + port);
    }
}
