package ma.dentinos.config;

/**
 * Point d'accès central aux composants de l'application.
 *
 * <p>Les interfaces et implémentations des repositories et services étant
 * absentes du projet, ce contexte ne peut pas les instancier pour le moment.
 * Il reste disponible comme singleton sans créer de références vers ces
 * classes manquantes.</p>
 */
public final class ApplicationContext {

    private static final ApplicationContext INSTANCE = new ApplicationContext();

    private ApplicationContext() {
    }

    public static ApplicationContext getInstance() {
        return INSTANCE;
    }
}
