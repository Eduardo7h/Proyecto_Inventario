package infrastructure.backup;

import java.time.Duration;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ProgramacionRespaldo {

    private final ScheduledExecutorService ejecutor =
            Executors.newSingleThreadScheduledExecutor(tarea -> {
                Thread hilo = new Thread(tarea, "programacion-respaldo");
                hilo.setDaemon(true);
                return hilo;
            });

    // Ejecuta la tarea al arrancar y después cada "intervalo" (por ejemplo, cada hora).
    public void iniciar(Runnable tarea, Duration intervalo) {
        ejecutor.scheduleWithFixedDelay(() -> {
            try {
                tarea.run();
            } catch (RuntimeException e) {
                System.err.println("Falló la tarea programada de respaldo: " + e.getMessage());
            }
        }, 0, intervalo.toMillis(), TimeUnit.MILLISECONDS);
    }

    public void detener() {
        ejecutor.shutdown();
    }
}
