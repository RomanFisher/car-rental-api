package pl.wypozyczalnia.wypozyczenia.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.wypozyczalnia.wypozyczenia.serwis.DaneWypozyczenia;
import pl.wypozyczalnia.wypozyczenia.serwis.ObslugaWypozyczeniaService;

@RestController
@RequestMapping(WypozyczenieController.SCIEZKA + "/{id}")
@Tag(name = "Obsluga wypozyczen", description = "Wydanie, zwrot i anulowanie.")
public class ObslugaWypozyczeniaController {

	private final ObslugaWypozyczeniaService serwis;

	public ObslugaWypozyczeniaController(ObslugaWypozyczeniaService serwis) {
		this.serwis = serwis;
	}

	@PostMapping("/wydanie")
	@Operation(summary = "Wydaj samochod",
			description = "REZERWACJA -> WYDANE. Mozliwe od dnia rozpoczecia do dnia przed zwrotem.")
	@ApiResponse(responseCode = "200", description = "Samochod wydany")
	@ApiResponse(responseCode = "404", description = "Nie znaleziono wypozyczenia",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "409", description = "Zly status lub termin albo samochod niedostepny",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public DaneWypozyczenia wydaj(@Parameter(example = "1") @PathVariable Long id) {
		return serwis.wydaj(id);
	}

	@PostMapping("/zwrot")
	@Operation(summary = "Przyjmij zwrot i nalicz kare",
			description = "WYDANE -> ZAKONCZONE. Za kazdy dzien spoznienia 150% stawki dobowej.")
	@ApiResponse(responseCode = "200", description = "Zwrot przyjety, kara w polu kara")
	@ApiResponse(responseCode = "404", description = "Nie znaleziono wypozyczenia",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "409", description = "Samochod nie jest wydany",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public DaneWypozyczenia zwroc(@Parameter(example = "1") @PathVariable Long id) {
		return serwis.zwroc(id);
	}

	@PostMapping("/anulowanie")
	@Operation(summary = "Anuluj rezerwacje", description = "REZERWACJA -> ANULOWANE.")
	@ApiResponse(responseCode = "200", description = "Rezerwacja anulowana")
	@ApiResponse(responseCode = "404", description = "Nie znaleziono wypozyczenia",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "409", description = "Wypozyczenie nie jest juz rezerwacja",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public DaneWypozyczenia anuluj(@Parameter(example = "1") @PathVariable Long id) {
		return serwis.anuluj(id);
	}

}
