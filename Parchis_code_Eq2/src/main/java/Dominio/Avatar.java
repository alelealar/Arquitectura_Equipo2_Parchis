
package Dominio;

/**
 *
 * @author Julian
 */
public class Avatar {
    private int idAvatar;
    private String imagen;

    /**
     * Constructor por defecto.
     */
    public Avatar() {
    }

    /**
     * Constructor completo del avatar.
     *
     * @param idAvatar Identificador único del avatar.
     * @param imagen Ruta de la imagen del avatar.
     */
    public Avatar(int idAvatar, String imagen) {
        this.idAvatar = idAvatar;
        this.imagen = imagen;
    }

    /**
     * Obtiene el identificador del avatar.
     *
     * @return Identificador del avatar.
     */
    public int getIdAvatar() {
        return idAvatar;
    }

    /**
     * Establece el identificador del avatar.
     *
     * @param idAvatar Identificador del avatar.
     */
    public void setIdAvatar(int idAvatar) {
        this.idAvatar = idAvatar;
    }

    /**
     * Obtiene la ruta de la imagen.
     *
     * @return Ruta de la imagen del avatar.
     */
    public String getImagen() {
        return imagen;
    }

    /**
     * Establece la ruta de la imagen.
     *
     * @param imagen Ruta de la imagen del avatar.
     */
    public void setImagen(String imagen) {
        this.imagen = imagen;
    }
}
