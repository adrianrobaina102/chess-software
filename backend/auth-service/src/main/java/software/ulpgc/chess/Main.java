package software.ulpgc.chess;

import software.ulpgc.chess.infrastructure.service.AuthWiring;
import software.ulpgc.chess.infrastructure.service.WebService;

import java.sql.SQLException;

public class Main {
    public static void main(String[] args) throws SQLException {
        AuthWiring wiring = new AuthWiring();
        String id = args.length > 0 ? args[0] : "as1";
        String host = args.length > 1 ? args[1] : "localhost";
        int port = args.length > 2 ? Integer.parseInt(args[2]) : 7071;
        String consul = args.length > 3 ? args[3] : "http://localhost:8500";

        new WebService("auth_service_v1", id, host, port, consul, wiring::registerEndpoints).start();
        System.out.println("Auth-service iniciado en http://" + host + ":" + port);
    }
}
