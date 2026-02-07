// Callbacks.java
package bf.soumlankoande.carn_dett26.network.dettes;

import bf.soumlankoande.carn_dett26.models.dette.*;

// Callback pour récupérer une dette
public interface DetteCallback {
    void onDetteRecuperee(Dette dette);
    void onErreur(String message);

}
