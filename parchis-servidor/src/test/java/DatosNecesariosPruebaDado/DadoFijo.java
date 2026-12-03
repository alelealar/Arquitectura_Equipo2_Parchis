package DatosNecesariosPruebaDado;

import com.eq2.parchis.servidor.Dados.IDado;

/**
 * Implementación de un dado con resultados controlados
 * para realizar pruebas unitarias.
 */
public class DadoFijo implements IDado {

    private final int[] valores;
    private int indice;

    public DadoFijo(int... valores) {
        if (valores == null || valores.length == 0) {
            throw new IllegalArgumentException("Debe proporcionar al menos un valor");
        }
        for (int valor : valores) {
            if (valor < 1 || valor > 6) {
                throw new IllegalArgumentException("Los valores deben estar entre 1 y 6");
            }
        }
        this.valores = valores.clone();
        this.indice = 0;
    }

    @Override
    public int lanzar() {
        if (indice >= valores.length) {
            throw new IllegalStateException("No quedan lanzamientos programados");
        }
        return valores[indice++];
    }
}
