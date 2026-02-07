package ieti.bookingSystem;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class BookingSystemApplicationTests {

	@Test
	void applicationClassExists() {
		assertDoesNotThrow(() -> {
			Class.forName("ieti.bookingSystem.BookingSystemApplication");
		});
	}

}
