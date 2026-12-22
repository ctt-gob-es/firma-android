package es.gob.afirma.android.util;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.OnBackPressedDispatcherOwner;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.LifecycleOwner;

public class Utils {

    /**
     * Registra una accion personalizada para el boton Atras de una Activity.
     *
     * @param activity Actividad en la que se registra el callback.
     * @param action Accion que se ejecutara al pulsar Atras.
     * @return Callback registrado.
     */
    public static OnBackPressedCallback registerBackPressedCallback(
            OnBackPressedDispatcherOwner activity,
            Runnable action) {

        return registerBackPressedCallback(
                activity,
                (LifecycleOwner) activity,
                action
        );
    }

    /**
     * Registra una accion personalizada para el boton Atras de un Fragment.
     *
     * @param fragment Fragment en el que se registra el callback.
     * @param action Accion que se ejecutara al pulsar Atras.
     * @return Callback registrado.
     */
    public static OnBackPressedCallback registerBackPressedCallback(
            Fragment fragment,
            Runnable action) {

        return registerBackPressedCallback(
                (OnBackPressedDispatcherOwner) fragment.requireActivity(),
                fragment.getViewLifecycleOwner(),
                action
        );
    }


    /**
     * Registra un callback asociado al ciclo de vida indicado.
     *  @param owner Propietario del despachador de eventos de retroceso.
     *  @param lifecycleOwner Propietario del ciclo de vida al que se asocia el callback.
     *  @param action Acción que se ejecutará al pulsar el botón de retroceso.
     *  @return Callback registrado para gestionar el evento de retroceso.
     */
    private static OnBackPressedCallback registerBackPressedCallback(
            OnBackPressedDispatcherOwner owner,
            LifecycleOwner lifecycleOwner,
            Runnable action) {

        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                action.run();
            }
        };

        owner.getOnBackPressedDispatcher().addCallback(
                lifecycleOwner,
                callback
        );

        return callback;
    }

    /**
     * Ejecuta la navegacion Atras predeterminada de Android,
     * desactivando previamente el callback personalizado.
     *
     * @param activity Actividad desde la que se navega.
     * @param callback Callback que debe desactivarse.
     */
    public static void navigateBack(
            FragmentActivity activity,
            OnBackPressedCallback callback) {

        callback.setEnabled(false);
        activity.getOnBackPressedDispatcher().onBackPressed();
    }

}
