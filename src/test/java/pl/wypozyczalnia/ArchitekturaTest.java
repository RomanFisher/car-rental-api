package pl.wypozyczalnia;

import static com.tngtech.archunit.base.DescribedPredicate.not;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.library.GeneralCodingRules;
import jakarta.persistence.Entity;
import org.springframework.data.repository.Repository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RestController;

/**
 * Granice modulow i warstw. Reguly dopuszczaja brak klas, bo moduly powstaja stopniowo.
 */
@AnalyzeClasses(packages = "pl.wypozyczalnia", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitekturaTest {

	@ArchTest
	static final ArchRule FLOTA_JEST_DOSTEPNA_TYLKO_PRZEZ_API = dostepTylkoPrzezApi("flota");

	@ArchTest
	static final ArchRule KLIENCI_SA_DOSTEPNI_TYLKO_PRZEZ_API = dostepTylkoPrzezApi("klienci");

	@ArchTest
	static final ArchRule WYPOZYCZENIA_SA_DOSTEPNE_TYLKO_PRZEZ_API = dostepTylkoPrzezApi("wypozyczenia");

	@ArchTest
	static final ArchRule CZESC_WSPOLNA_NIE_ZALEZY_OD_MODULOW = noClasses()
			.that().resideInAPackage("pl.wypozyczalnia.wspolne..")
			.should().dependOnClassesThat().resideInAnyPackage(
					"pl.wypozyczalnia.flota..",
					"pl.wypozyczalnia.klienci..",
					"pl.wypozyczalnia.wypozyczenia..")
			.allowEmptyShould(true);

	@ArchTest
	static final ArchRule KONTROLERY_NIE_UZYWAJA_REPOZYTORIOW = noClasses()
			.that().areAnnotatedWith(RestController.class)
			.should().dependOnClassesThat().resideInAPackage("..repozytorium..")
			.allowEmptyShould(true);

	@ArchTest
	static final ArchRule KONTROLERY_NIE_UZYWAJA_ENCJI = noClasses()
			.that().areAnnotatedWith(RestController.class)
			.should().dependOnClassesThat().areAnnotatedWith(Entity.class)
			.allowEmptyShould(true);

	@ArchTest
	static final ArchRule REPOZYTORIA_NIE_ZNAJA_WYZSZYCH_WARSTW = noClasses()
			.that().resideInAPackage("..repozytorium..")
			.should().dependOnClassesThat().resideInAnyPackage("..serwis..", "..web..")
			.allowEmptyShould(true);

	@ArchTest
	static final ArchRule ZALEZNOSCI_SA_WSTRZYKIWANE_PRZEZ_KONSTRUKTOR =
			GeneralCodingRules.NO_CLASSES_SHOULD_USE_FIELD_INJECTION;

	@ArchTest
	static final ArchRule KONTROLERY_SA_W_WARSTWIE_WEB = classes()
			.that().areAnnotatedWith(RestController.class)
			.should().resideInAPackage("..web..")
			.andShould().haveSimpleNameEndingWith("Controller")
			.allowEmptyShould(true);

	@ArchTest
	static final ArchRule SERWISY_SA_W_WARSTWIE_SERWIS = classes()
			.that().areAnnotatedWith(Service.class)
			.should().resideInAPackage("..serwis..")
			.andShould().haveSimpleNameEndingWith("Service")
			.allowEmptyShould(true);

	@ArchTest
	static final ArchRule REPOZYTORIA_SA_W_WARSTWIE_REPOZYTORIUM = classes()
			.that().areAssignableTo(Repository.class)
			.should().resideInAPackage("..repozytorium..")
			.andShould().haveSimpleNameEndingWith("Repository")
			.allowEmptyShould(true);

	@ArchTest
	static final ArchRule ENCJE_SA_W_WARSTWIE_MODEL = classes()
			.that().areAnnotatedWith(Entity.class)
			.should().resideInAPackage("..model..")
			.allowEmptyShould(true);

	private static ArchRule dostepTylkoPrzezApi(String modul) {
		String pakietModulu = "pl.wypozyczalnia." + modul;
		return noClasses()
				.that().resideOutsideOfPackage(pakietModulu + "..")
				.should().dependOnClassesThat(resideInAPackage(pakietModulu + "..")
						.and(not(resideInAPackage(pakietModulu + ".api.."))))
				.allowEmptyShould(true);
	}

}
