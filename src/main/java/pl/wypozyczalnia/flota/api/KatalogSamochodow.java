package pl.wypozyczalnia.flota.api;

import java.util.List;
import java.util.Optional;

/**
 * To, czego inne moduly potrzebuja od floty. Implementuje modul floty.
 */
public interface KatalogSamochodow {

	Optional<DaneSamochodu> znajdz(Long samochodId);

	List<DaneSamochodu> pobierzDostepneDoWynajmu();

}
