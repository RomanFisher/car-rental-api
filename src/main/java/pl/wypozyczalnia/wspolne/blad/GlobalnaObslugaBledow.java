package pl.wypozyczalnia.wspolne.blad;

import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Jedno miejsce, ktore zamienia wyjatki na odpowiedzi w formacie ProblemDetail.
 * Standardowe bledy Spring MVC obsluguje klasa bazowa.
 */
@RestControllerAdvice
public class GlobalnaObslugaBledow extends ResponseEntityExceptionHandler {

	@ExceptionHandler(NiepoprawneDaneException.class)
	ProblemDetail niepoprawneDane(NiepoprawneDaneException wyjatek) {
		return opis(HttpStatus.BAD_REQUEST, wyjatek);
	}

	@ExceptionHandler(BrakZasobuException.class)
	ProblemDetail brakZasobu(BrakZasobuException wyjatek) {
		return opis(HttpStatus.NOT_FOUND, wyjatek);
	}

	@ExceptionHandler(KonfliktException.class)
	ProblemDetail konflikt(KonfliktException wyjatek) {
		return opis(HttpStatus.CONFLICT, wyjatek);
	}

	@ExceptionHandler(NaruszenieRegulException.class)
	ProblemDetail naruszenieRegul(NaruszenieRegulException wyjatek) {
		ProblemDetail problem = opis(HttpStatus.UNPROCESSABLE_CONTENT, wyjatek);
		problem.setProperty("powody", wyjatek.getPowody());
		return problem;
	}

	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException wyjatek,
			HttpHeaders naglowki, HttpStatusCode status, WebRequest zadanie) {
		List<String> bledy = wyjatek.getBindingResult().getFieldErrors().stream()
				.map(blad -> blad.getField() + ": " + blad.getDefaultMessage())
				.sorted()
				.toList();
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, "Niepoprawne dane wejsciowe");
		problem.setProperty("bledy", bledy);
		return handleExceptionInternal(wyjatek, problem, naglowki, status, zadanie);
	}

	private ProblemDetail opis(HttpStatus status, RuntimeException wyjatek) {
		return ProblemDetail.forStatusAndDetail(status, wyjatek.getMessage());
	}

}
