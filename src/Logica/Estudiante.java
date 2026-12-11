package Logica;

/**
 * Socio de tipo Estudiante con límite máximo de 3 préstamos activos simultáneos.
 * Autor: Jhair — Programación II (UCB, Gestión 2026)
 */
public class Estudiante extends Socio {

    private static final long serialVersionUID = 1L;
    public static final int LIMITE_PRESTAMOS_ESTUDIANTE = 3;

    private String rude;
    private String curso;
    private String paralelo;

    public Estudiante() {
        super();
    }

    public Estudiante(int idSocio, String ci, String nombreCompleto, String telefono,
                      boolean estadoActivo, String rude, String curso, String paralelo) {
        super(idSocio, ci, nombreCompleto, telefono, estadoActivo);
        setRude(rude);
        setCurso(curso);
        setParalelo(paralelo);
    }

    public String getRude() {
        return rude;
    }

    public void setRude(String rude) {
        if (rude == null || rude.trim().isEmpty()) {
            throw new IllegalArgumentException("El código RUDE del estudiante es obligatorio.");
        }
        String limpio = rude.trim();
        if (!limpio.matches("^[A-Za-z0-9\\-]{4,30}$")) {
            throw new IllegalArgumentException("El RUDE debe contener entre 4 y 30 caracteres alfanuméricos.");
        }
        this.rude = limpio;
    }

    public String getCurso() {
        return curso;
    }

    public void setCurso(String curso) {
        if (curso == null || curso.trim().isEmpty()) {
            throw new IllegalArgumentException("El curso del estudiante es obligatorio.");
        }
        this.curso = curso.trim();
    }

    public String getParalelo() {
        return paralelo;
    }

    public void setParalelo(String paralelo) {
        if (paralelo == null || paralelo.trim().isEmpty()) {
            throw new IllegalArgumentException("El paralelo del estudiante es obligatorio.");
        }
        this.paralelo = paralelo.trim();
    }

    @Override
    public int obtenerLimitePrestamos() {
        return LIMITE_PRESTAMOS_ESTUDIANTE;
    }

    @Override
    public String obtenerDatosSocio() {
        return String.format(
                "[ESTUDIANTE] %s | RUDE: %s | Curso: %s | Paralelo: %s",
                super.obtenerDatosSocio(),
                rude,
                curso,
                paralelo
        );
    }
}
