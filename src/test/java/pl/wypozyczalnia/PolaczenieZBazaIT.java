package pl.wypozyczalnia;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest
@Import(KonfiguracjaBazyTestowej.class)
class PolaczenieZBazaIT {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Test
	void aplikacjaLaczySieZBazaDanych() {
		Integer wynik = jdbcTemplate.queryForObject("SELECT 1", Integer.class);

		assertThat(wynik).isEqualTo(1);
	}

}
