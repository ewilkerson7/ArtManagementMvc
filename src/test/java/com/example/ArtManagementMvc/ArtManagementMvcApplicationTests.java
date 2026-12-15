package com.example.ArtManagementMvc;

import com.example.ArtManagementMvc.model.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
@DisplayName("ArtManagementMvcApplication Tests")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ArtManagementMvcApplicationTests {
	private static final String letterEqual8 = "=".repeat(8);
	private static final String letterEqual80 = "=".repeat(80);

	@PersistenceContext
	private EntityManager entityManager;

	@Autowired
	private Validator validator;

	// -------------------------------------------------------------------------
	// Helper Builders
	// -------------------------------------------------------------------------

	private Drawing buildValidDrawing(String artId) {
		Drawing drawing = new Drawing();
		drawing.setArtId(artId);
		drawing.setPrice(450.00);
		drawing.setYearCreated(2022);
		drawing.setTitle("Autumn Charcoal Study");
		drawing.setDescription("Expressive charcoal landscape on cotton paper.");
		drawing.setAuthorName("Elena Vance");
		drawing.setStyle("Impressionism");
		drawing.setTechnique("Charcoal");
		drawing.setCategory("Landscape");
		return drawing;
	}

	private Painting buildValidPainting(String artId) {
		Painting painting = new Painting();
		painting.setArtId(artId);
		painting.setPrice(2800.00);
		painting.setYearCreated(2021);
		painting.setTitle("Harbor at Dusk");
		painting.setDescription("Oil on stretched linen depicting evening harbor reflections.");
		painting.setAuthorName("Marcus Thorne");
		painting.setHeightInches(24.0);
		painting.setWidthInches(36.0);
		painting.setStyle("Realism");
		painting.setTechnique("Oil");
		painting.setCategory("Landscape");
		return painting;
	}

	private Sculpture buildValidSculpture(String artId) {
		Sculpture sculpture = new Sculpture();
		sculpture.setArtId(artId);
		sculpture.setPrice(5200.00);
		sculpture.setYearCreated(2020);
		sculpture.setTitle("Ascending Form");
		sculpture.setDescription("Hand-cast bronze abstract figure mounted on basalt.");
		sculpture.setAuthorName("Sora Takahashi");
		sculpture.setMaterial("Metal");
		sculpture.setWeightOunces(340.5);
		return sculpture;
	}

	private Customer buildValidCustomer() {
		Customer customer = new Customer();
		customer.setFirstName("Claire");
		customer.setLastName("Bennett");
		customer.setMailingAddress("742 Evergreen Terrace, Richmond, VA 23220");
		customer.setPhoneNumber("(804) 555-0194");
		customer.setEmail("claire.bennett@example.com");
		return customer;
	}

	@BeforeAll
	static void start() {
		System.out.println();
		System.out.println(letterEqual80);
		System.out.println(String.format("%s Starting ArtManagementMvcApplication Tests %s", letterEqual8, letterEqual8));
		System.out.println();
	}

	@BeforeEach
	void setUp() {
	}

	@AfterEach
	void tearDown() {
	}

	@AfterAll
	static void end() {
		System.out.println();
		System.out.println(String.format("%s ArtManagementMvcApplication Tests Ended %s", letterEqual8, letterEqual8));
		System.out.println(letterEqual80);
		System.out.println();
	}
	// -------------------------------------------------------------------------
	// 1. Art Subclass Persistence & Single-Table Inheritance Tests
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("Persist And Retrieve Drawing")
	@Order(1)
	void testPersistAndRetrieveDrawing(TestInfo testInfo) {
		testPrintlnPass(testInfo);
		Drawing drawing = buildValidDrawing("ART1000001");
		entityManager.persist(drawing);
		entityManager.flush();
		entityManager.clear();

		Art found = entityManager.find(Art.class, drawing.getId());
		assertNotNull(found);
		assertInstanceOf(Drawing.class, found);
		assertEquals("DRAWING", found.getArtType());
		assertTrue(found.isAvailable());

		Drawing foundDrawing = (Drawing) found;
		assertEquals("Impressionism", foundDrawing.getStyle());
		assertEquals("Charcoal", foundDrawing.getTechnique());
		assertEquals("Landscape", foundDrawing.getCategory());
	}

	@Test
	@DisplayName("Persist And Retrieve Painting")
	@Order(2)
	void testPersistAndRetrievePainting(TestInfo testInfo) {
		testPrintlnPass(testInfo);
		Painting painting = buildValidPainting("ART1000002");
		entityManager.persist(painting);
		entityManager.flush();
		entityManager.clear();

		Art found = entityManager.find(Art.class, painting.getId());
		assertNotNull(found);
		assertInstanceOf(Painting.class, found);
		assertEquals("PAINTING", found.getArtType());

		Painting foundPainting = (Painting) found;
		assertEquals(24.0, foundPainting.getHeightInches());
		assertEquals(36.0, foundPainting.getWidthInches());
		assertEquals("Oil", foundPainting.getTechnique());
	}

	@Test
	@DisplayName("Persist And Retrieve Sculpture")
	@Order(3)
	void testPersistAndRetrieveSculpture(TestInfo testInfo) {
		testPrintlnPass(testInfo);
		Sculpture sculpture = buildValidSculpture("ART1000003");
		entityManager.persist(sculpture);
		entityManager.flush();
		entityManager.clear();

		Art found = entityManager.find(Art.class, sculpture.getId());
		assertNotNull(found);
		assertInstanceOf(Sculpture.class, found);
		assertEquals("SCULPTURE", found.getArtType());

		Sculpture foundSculpture = (Sculpture) found;
		assertEquals("Metal", foundSculpture.getMaterial());
		assertEquals(340.5, foundSculpture.getWeightOunces());
	}

	@Test
	@DisplayName("Unique Art Id Constraint")
	@Order(4)
	void testUniqueArtIdConstraint(TestInfo testInfo) {
		testPrintlnPass(testInfo);
		Drawing first = buildValidDrawing("ART9999999");
		Painting duplicate = buildValidPainting("ART9999999");

		entityManager.persist(first);
		entityManager.flush();

		assertThrows(PersistenceException.class, () -> {
			entityManager.persist(duplicate);
			entityManager.flush();
		});
	}

	// -------------------------------------------------------------------------
	// 2. Art Bean Validation Tests
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("Art Validation Constraints")
	@Order(5)
	void testArtValidationConstraints(TestInfo testInfo) {
		testPrintlnPass(testInfo);
		Drawing invalid = new Drawing();
		invalid.setArtId("BAD123");        // Violates ^ART\d{7}$
		invalid.setPrice(0.0);             // Violates @Positive
		invalid.setYearCreated(0);         // Violates @Min(1)
		invalid.setTitle("");              // Violates @NotBlank
		invalid.setDescription("   ");     // Violates @NotBlank
		invalid.setAuthorName(null);       // Violates @NotBlank

		Set<ConstraintViolation<Drawing>> violations = validator.validate(invalid);
		assertEquals(6, violations.size());
	}

	// -------------------------------------------------------------------------
	// 3. Customer Embeddable Tests (Setter Guards & Validation)
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("Customer Setter Blank Guards ThrowIllegalArgumentException")
	@Order(6)
	void testCustomerSetterBlankGuardsThrowIllegalArgumentException(TestInfo testInfo) {
		testPrintlnPass(testInfo);
		Customer customer = new Customer();

		assertThrows(IllegalArgumentException.class, () -> customer.setFirstName("   "));
		assertThrows(IllegalArgumentException.class, () -> customer.setLastName(""));
		assertThrows(IllegalArgumentException.class, () -> customer.setMailingAddress(null));
		assertThrows(IllegalArgumentException.class, () -> customer.setPhoneNumber("  "));
		assertThrows(IllegalArgumentException.class, () -> customer.setEmail(""));
	}

	@Test
	@DisplayName("Customer Pattern And Email Validation")
	@Order(7)
	void testCustomerPatternAndEmailValidation(TestInfo testInfo) {
		testPrintlnPass(testInfo);
		Customer customer = buildValidCustomer();
		assertTrue(validator.validate(customer).isEmpty());

		// Valid alternative phone formats
		customer.setPhoneNumber("804-555-0194");
		assertTrue(validator.validate(customer).isEmpty());
		customer.setPhoneNumber("804.555.0194");
		assertTrue(validator.validate(customer).isEmpty());
		customer.setPhoneNumber("8045550194");
		assertTrue(validator.validate(customer).isEmpty());

		// Invalid phone & email
		customer.setPhoneNumber("12-345-6789");
		customer.setEmail("not-an-email");
		Set<ConstraintViolation<Customer>> violations = validator.validate(customer);
		assertEquals(2, violations.size());
	}

	// -------------------------------------------------------------------------
	// 4. Transaction Persistence, Relationships & Validation Tests
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("Persist And Retrieve Transaction With Embedded Customer And Art Pieces")
	@Order(8)
	void testPersistAndRetrieveTransactionWithEmbeddedCustomerAndArtPieces(TestInfo testInfo) {
		testPrintlnPass(testInfo);
		Drawing drawing = buildValidDrawing("ART2000001");
		Painting painting = buildValidPainting("ART2000002");
		Sculpture sculpture = buildValidSculpture("ART2000003");

		entityManager.persist(drawing);
		entityManager.persist(painting);
		entityManager.persist(sculpture);

		Transaction transaction = new Transaction();
		transaction.setTransactionId("TXN-1001");
		transaction.setCustomer(buildValidCustomer());
		transaction.setArtPieces(List.of(drawing, painting, sculpture));
		transaction.setTransactionDate(LocalDate.of(2026, 12, 15));
		transaction.setTransactionPrice(8450.00);

		entityManager.persist(transaction);
		entityManager.flush();
		entityManager.clear();

		Transaction found = entityManager.find(Transaction.class, transaction.getId());
		assertNotNull(found);
		assertEquals("TXN-1001", found.getTransactionId());
		assertEquals(LocalDate.of(2026, 12, 15), found.getTransactionDate());
		assertEquals(8450.00, found.getTransactionPrice());

		// Verify @Embedded Customer
		assertNotNull(found.getCustomer());
		assertEquals("Claire", found.getCustomer().getFirstName());
		assertEquals("claire.bennett@example.com", found.getCustomer().getEmail());

		// Verify @ManyToMany polymorphic Art collection
		assertEquals(3, found.getArtPieces().size());
		assertTrue(found.getArtPieces().stream().anyMatch(a -> a instanceof Drawing));
		assertTrue(found.getArtPieces().stream().anyMatch(a -> a instanceof Painting));
		assertTrue(found.getArtPieces().stream().anyMatch(a -> a instanceof Sculpture));
	}

	@Test
	@DisplayName("Incomplete Transaction Allows Null Date")
	@Order(9)
	void testIncompleteTransactionAllowsNullDate(TestInfo testInfo) {
		testPrintlnPass(testInfo);
		Drawing drawing = buildValidDrawing("ART3000001");
		entityManager.persist(drawing);

		Transaction incomplete = new Transaction();
		incomplete.setTransactionId("TXN-2002");
		incomplete.setCustomer(buildValidCustomer());
		incomplete.setArtPieces(List.of(drawing));
		incomplete.setTransactionDate(null); // Null means incomplete
		incomplete.setTransactionPrice(450.00);

		entityManager.persist(incomplete);
		entityManager.flush();
		entityManager.clear();

		Transaction found = entityManager.find(Transaction.class, incomplete.getId());
		assertNotNull(found);
		assertNull(found.getTransactionDate());
	}

	@Test
	@DisplayName("Transaction ID Validation Tests")
	@Order(10)
	void testTransactionIdValidation(TestInfo testInfo) {
		testPrintlnPass(testInfo);
		Transaction invalidTxn = new Transaction();
		invalidTxn.setTransactionId("TXN12345"); // Violates ^TXN-\d{4}$

		Set<ConstraintViolation<Transaction>> violations = validator.validate(invalidTxn);
		assertEquals(1, violations.size());
		assertEquals(
				"transactionId must be 8 chars, starts with 'TXN-'.",
				violations.iterator().next().getMessage()
		);


	}

	void testPrintlnPass(TestInfo testInfo) {

		String letterEqual110 = "=".repeat(110);
		int orderNumber = testInfo.getTestMethod()
				.map(method -> method.getAnnotation(Order.class))
				.map(Order::value)
				.orElse(0);

		String displayName = testInfo.getDisplayName();

		System.out.println();
		System.out.println(letterEqual110);
		System.out.println();
		System.out.println("Test Case " + orderNumber);
		System.out.println();
		System.out.println(displayName);
		System.out.println();
		System.out.println(letterEqual110);
		System.out.println();
	}
}
