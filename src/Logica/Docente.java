package Logica;

/**
 * Socio de tipo Docente con límite máximo de 5 préstamos activos simultáneos.
 * Autor: Jhair — Programación II (UCB, Gestión 2026)
 */
public class Docente extends Socio {

    private static final long serialVersionUID = 1L;
    public static final int LIMITE_PRESTAMOS_DOCENTE = 5;

    private String item;
    private String especialidad;

    public Docente() {
        super();
    }

    public Docente(int idSocio, String ci, String nombreCompleto, String telefono,
                   boolean estadoActivo, String item, String especialidad) {
        super(idSocio, ci, nombreCompleto, telefono, estadoActivo);
        setItem(item);
        setEspecialidad(especialidad);
    }

    public String getItem() {
        return item;
    }

    public void setItem(String item) {
        if (item == null || item.trim().isEmpty()) {
            throw new IllegalArgumentException("El número de ítem del docente es obligatorio.");
        }
        String limpio = item.trim();
        if (!limpio.matches("^[A-Za-z0-9\\-_]{3,30}$")) {
            throw new IllegalArgumentException("El ítem debe contener entre 3 y 30 caracteres válidos.");
        }
        this.item = limpio;
    }

    public String getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(String especialidad) {
        if (especialidad == null || especialidad.trim().isEmpty()) {
            throw new IllegalArgumentException("La especialidad del docente es obligatoria.");
        }
        this.especialidad = especialidad.trim();
    }

    @Override
    public int obtenerLimitePrestamos() {
        return LIMITE_PRESTAMOS_DOCENTE;
    }

    @Override
    public String obtenerDatosSocio() {
        return String.format(
                "[DOCENTE] %s | Ítem: %s | Especialidad: %s",
                super.obtenerDatosSocio(),
                item,
                especialidad
        );
    }
}
