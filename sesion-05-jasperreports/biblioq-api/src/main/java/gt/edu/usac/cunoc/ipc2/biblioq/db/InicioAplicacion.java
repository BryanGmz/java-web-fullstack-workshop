package gt.edu.usac.cunoc.ipc2.biblioq.db;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class InicioAplicacion implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ConexionBD.iniciar();
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        ConexionBD.cerrar();
    }
}
